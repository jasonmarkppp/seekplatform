package com.employment.controller.seeker;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.employment.entity.*;
import com.employment.mapper.*;
import com.employment.util.JwtUtil;
import com.employment.vo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 求职者端 - 岗位浏览与投递
 */
@Tag(name = "求职者端-岗位与申请")
@RestController
@RequestMapping("/seeker/job")
@RequiredArgsConstructor
public class SeekerJobController {

    private final JobPostMapper jobPostMapper;
    private final JobApplicationMapper applicationMapper;
    private final CompanyMapper companyMapper;
    private final InterviewInviteMapper interviewMapper;
    private final PersonAccountMapper accountMapper;
    private final JwtUtil jwtUtil;

    /**
     * 浏览岗位列表（公开）
     */
    @Operation(summary = "浏览岗位列表")
    @GetMapping("/list")
    public Result<?> listJobs(@RequestParam(defaultValue = "1") Integer pageNum,
                              @RequestParam(defaultValue = "10") Integer pageSize,
                              @RequestParam(required = false) String keyword,
                              @RequestParam(required = false) String city,
                              @RequestParam(required = false) String industry,
                              @RequestParam(required = false) String education) {
        Page<JobPost> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<JobPost> wrapper = new LambdaQueryWrapper<JobPost>()
                .eq(JobPost::getStatus, 1) // 仅显示招聘中
                .like(keyword != null, JobPost::getJobName, keyword)
                .eq(city != null, JobPost::getWorkCity, city)
                .eq(industry != null, JobPost::getIndustry, industry)
                .eq(education != null, JobPost::getEducationReq, education)
                .orderByDesc(JobPost::getPublishDate);

        jobPostMapper.selectPage(page, wrapper);

        // 附带企业信息
        List<JobPost> records = page.getRecords();
        Set<Long> companyIds = records.stream()
                .map(JobPost::getCompanyId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Long, Company> companyMap = new HashMap<>();
        if (!companyIds.isEmpty()) {
            List<Company> companies = companyMapper.selectBatchIds(companyIds);
            companyMap = companies.stream().collect(Collectors.toMap(Company::getId, c -> c));
        }

        List<Map<String, Object>> resultList = new ArrayList<>();
        for (JobPost job : records) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("job", job);
            if (job.getCompanyId() != null) {
                Company company = companyMap.get(job.getCompanyId());
                if (company != null) {
                    item.put("companyName", company.getCompanyName());
                    item.put("companyLogo", company.getLogo());
                    item.put("companyScale", company.getScale());
                    item.put("companyNature", company.getNature());
                }
            } else {
                item.put("companyName", job.getCompanyName());
            }
            resultList.add(item);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("records", resultList);
        result.put("total", page.getTotal());
        return Result.success(result);
    }

    /**
     * 查看岗位详情
     */
    @Operation(summary = "岗位详情")
    @GetMapping("/detail/{id}")
    public Result<?> jobDetail(@PathVariable Long id) {
        JobPost job = jobPostMapper.selectById(id);
        if (job == null) {
            return Result.error("岗位不存在");
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("job", job);

        if (job.getCompanyId() != null) {
            Company company = companyMapper.selectById(job.getCompanyId());
            result.put("company", company);
        }

        return Result.success(result);
    }

    /**
     * 投递岗位
     */
    @Operation(summary = "投递岗位")
    @PostMapping("/apply")
    public Result<?> applyJob(@RequestHeader("Authorization") String authHeader,
                              @RequestBody Map<String, Object> params) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtil.getClaimFromToken(token, "userId", Long.class);

        PersonAccount account = accountMapper.selectById(userId);
        if (account.getPersonId() == null) {
            return Result.error("请先完善个人资料");
        }

        Long jobId = Long.valueOf(params.get("jobId").toString());
        String coverLetter = (String) params.get("coverLetter");

        // 检查是否已投递
        Long count = applicationMapper.selectCount(
                new LambdaQueryWrapper<JobApplication>()
                        .eq(JobApplication::getPersonId, account.getPersonId())
                        .eq(JobApplication::getJobId, jobId)
        );
        if (count > 0) {
            return Result.error("您已投递过该岗位");
        }

        // 获取岗位信息
        JobPost job = jobPostMapper.selectById(jobId);
        if (job == null || job.getStatus() != 1) {
            return Result.error("岗位已关闭");
        }

        JobApplication application = new JobApplication();
        application.setPersonId(account.getPersonId());
        application.setJobId(jobId);
        application.setCompanyId(job.getCompanyId());
        application.setCoverLetter(coverLetter);
        application.setStatus(0); // 待查看
        application.setApplyTime(LocalDateTime.now());
        applicationMapper.insert(application);

        return Result.success("投递成功");
    }

    /**
     * 我的投递记录
     */
    @Operation(summary = "我的投递记录")
    @GetMapping("/my-applications")
    public Result<?> myApplications(@RequestHeader("Authorization") String authHeader,
                                    @RequestParam(defaultValue = "1") Integer pageNum,
                                    @RequestParam(defaultValue = "10") Integer pageSize) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtil.getClaimFromToken(token, "userId", Long.class);

        PersonAccount account = accountMapper.selectById(userId);
        if (account.getPersonId() == null) {
            return Result.success(Map.of("records", new ArrayList<>(), "total", 0));
        }

        Page<JobApplication> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<JobApplication> wrapper = new LambdaQueryWrapper<JobApplication>()
                .eq(JobApplication::getPersonId, account.getPersonId())
                .orderByDesc(JobApplication::getApplyTime);

        applicationMapper.selectPage(page, wrapper);

        // 附带岗位信息
        List<JobApplication> records = page.getRecords();
        Set<Long> jobIds = records.stream().map(JobApplication::getJobId).collect(Collectors.toSet());
        Map<Long, JobPost> jobMap = new HashMap<>();
        if (!jobIds.isEmpty()) {
            List<JobPost> jobs = jobPostMapper.selectBatchIds(jobIds);
            jobMap = jobs.stream().collect(Collectors.toMap(JobPost::getId, j -> j));
        }

        List<Map<String, Object>> resultList = new ArrayList<>();
        for (JobApplication app : records) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("application", app);
            item.put("job", jobMap.get(app.getJobId()));
            resultList.add(item);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("records", resultList);
        result.put("total", page.getTotal());
        return Result.success(result);
    }

    /**
     * 我的面试邀约
     */
    @Operation(summary = "我的面试邀约")
    @GetMapping("/my-interviews")
    public Result<?> myInterviews(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtil.getClaimFromToken(token, "userId", Long.class);

        PersonAccount account = accountMapper.selectById(userId);
        if (account.getPersonId() == null) {
            return Result.success(new ArrayList<>());
        }

        List<InterviewInvite> interviews = interviewMapper.selectList(
                new LambdaQueryWrapper<InterviewInvite>()
                        .eq(InterviewInvite::getPersonId, account.getPersonId())
                        .orderByDesc(InterviewInvite::getInterviewTime)
        );

        return Result.success(interviews);
    }

    /**
     * 接受/拒绝面试邀约
     */
    @Operation(summary = "回应面试邀约")
    @PutMapping("/interview/respond/{id}")
    public Result<?> respondInterview(@RequestHeader("Authorization") String authHeader,
                                      @PathVariable Long id,
                                      @RequestBody Map<String, Integer> params) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtil.getClaimFromToken(token, "userId", Long.class);

        PersonAccount account = accountMapper.selectById(userId);
        InterviewInvite invite = interviewMapper.selectById(id);
        if (invite == null || !invite.getPersonId().equals(account.getPersonId())) {
            return Result.error("无权操作");
        }

        Integer personStatus = params.get("personStatus"); // 1接受 2拒绝
        invite.setPersonStatus(personStatus);
        interviewMapper.updateById(invite);
        return Result.success("操作成功");
    }
}
