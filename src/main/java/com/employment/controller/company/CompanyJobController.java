package com.employment.controller.company;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.employment.entity.JobApplication;
import com.employment.entity.JobPost;
import com.employment.entity.UnemployedPerson;
import com.employment.mapper.JobApplicationMapper;
import com.employment.mapper.JobPostMapper;
import com.employment.mapper.UnemployedPersonMapper;
import com.employment.util.JwtUtil;
import com.employment.vo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 企业端 - 岗位与简历管理
 */
@Tag(name = "企业端-岗位管理")
@RestController
@RequestMapping("/company/job")
@RequiredArgsConstructor
public class CompanyJobController {

    private final JobPostMapper jobPostMapper;
    private final JobApplicationMapper applicationMapper;
    private final UnemployedPersonMapper personMapper;
    private final JwtUtil jwtUtil;

    /**
     * 获取当前企业发布的岗位列表
     */
    @Operation(summary = "我发布的岗位列表")
    @GetMapping("/list")
    public Result<?> listJobs(@RequestHeader("Authorization") String authHeader,
                              @RequestParam(defaultValue = "1") Integer pageNum,
                              @RequestParam(defaultValue = "10") Integer pageSize,
                              @RequestParam(required = false) String jobName) {
        String token = authHeader.replace("Bearer ", "");
        Long companyId = jwtUtil.getClaimFromToken(token, "companyId", Long.class);

        Page<JobPost> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<JobPost> wrapper = new LambdaQueryWrapper<JobPost>()
                .eq(JobPost::getCompanyId, companyId)
                .like(jobName != null, JobPost::getJobName, jobName)
                .orderByDesc(JobPost::getCreateTime);

        jobPostMapper.selectPage(page, wrapper);
        return Result.success(page);
    }

    /**
     * 发布新岗位
     */
    @Operation(summary = "发布岗位")
    @PostMapping("/publish")
    public Result<?> publishJob(@RequestHeader("Authorization") String authHeader,
                                @RequestBody JobPost jobPost) {
        String token = authHeader.replace("Bearer ", "");
        Long companyId = jwtUtil.getClaimFromToken(token, "companyId", Long.class);

        jobPost.setCompanyId(companyId);
        jobPost.setStatus(1); // 招聘中
        jobPost.setPublishDate(LocalDate.now());
        jobPostMapper.insert(jobPost);
        return Result.success("发布成功");
    }

    /**
     * 编辑岗位
     */
    @Operation(summary = "编辑岗位")
    @PutMapping("/update")
    public Result<?> updateJob(@RequestHeader("Authorization") String authHeader,
                               @RequestBody JobPost jobPost) {
        String token = authHeader.replace("Bearer ", "");
        Long companyId = jwtUtil.getClaimFromToken(token, "companyId", Long.class);

        // 校验是否属于当前企业
        JobPost existing = jobPostMapper.selectById(jobPost.getId());
        if (existing == null || !existing.getCompanyId().equals(companyId)) {
            return Result.error("无权操作该岗位");
        }

        jobPostMapper.updateById(jobPost);
        return Result.success("更新成功");
    }

    /**
     * 关闭岗位
     */
    @Operation(summary = "关闭岗位")
    @PutMapping("/close/{id}")
    public Result<?> closeJob(@RequestHeader("Authorization") String authHeader,
                              @PathVariable Long id) {
        String token = authHeader.replace("Bearer ", "");
        Long companyId = jwtUtil.getClaimFromToken(token, "companyId", Long.class);

        JobPost existing = jobPostMapper.selectById(id);
        if (existing == null || !existing.getCompanyId().equals(companyId)) {
            return Result.error("无权操作该岗位");
        }

        existing.setStatus(2); // 已截止
        jobPostMapper.updateById(existing);
        return Result.success("岗位已关闭");
    }

    /**
     * 查看该岗位收到的申请
     */
    @Operation(summary = "查看岗位申请列表")
    @GetMapping("/applications/{jobId}")
    public Result<?> listApplications(@RequestHeader("Authorization") String authHeader,
                                      @PathVariable Long jobId,
                                      @RequestParam(defaultValue = "1") Integer pageNum,
                                      @RequestParam(defaultValue = "10") Integer pageSize) {
        String token = authHeader.replace("Bearer ", "");
        Long companyId = jwtUtil.getClaimFromToken(token, "companyId", Long.class);

        Page<JobApplication> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<JobApplication> wrapper = new LambdaQueryWrapper<JobApplication>()
                .eq(JobApplication::getJobId, jobId)
                .eq(JobApplication::getCompanyId, companyId)
                .orderByDesc(JobApplication::getApplyTime);

        applicationMapper.selectPage(page, wrapper);

        // 附带求职者基本信息
        List<JobApplication> records = page.getRecords();
        List<Long> personIds = records.stream().map(JobApplication::getPersonId).collect(Collectors.toList());
        Map<Long, UnemployedPerson> personMap = new HashMap<>();
        if (!personIds.isEmpty()) {
            List<UnemployedPerson> persons = personMapper.selectBatchIds(personIds);
            personMap = persons.stream().collect(Collectors.toMap(UnemployedPerson::getId, p -> p));
        }

        List<Map<String, Object>> resultList = new ArrayList<>();
        for (JobApplication app : records) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("application", app);
            item.put("person", personMap.get(app.getPersonId()));
            resultList.add(item);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("records", resultList);
        result.put("total", page.getTotal());
        return Result.success(result);
    }

    /**
     * 处理申请（查看/邀请面试/不合适/录用）
     */
    @Operation(summary = "处理申请")
    @PutMapping("/applications/handle/{id}")
    public Result<?> handleApplication(@RequestHeader("Authorization") String authHeader,
                                       @PathVariable Long id,
                                       @RequestBody Map<String, Object> params) {
        String token = authHeader.replace("Bearer ", "");
        Long companyId = jwtUtil.getClaimFromToken(token, "companyId", Long.class);

        JobApplication application = applicationMapper.selectById(id);
        if (application == null || !application.getCompanyId().equals(companyId)) {
            return Result.error("无权操作");
        }

        Integer status = (Integer) params.get("status");
        String remark = (String) params.get("remark");

        application.setStatus(status);
        application.setCompanyRemark(remark);
        if (status == 1 && application.getViewTime() == null) {
            application.setViewTime(LocalDateTime.now());
        }
        applicationMapper.updateById(application);
        return Result.success("操作成功");
    }

    /**
     * 查看求职者详细简历
     */
    @Operation(summary = "查看求职者简历")
    @GetMapping("/resume/{personId}")
    public Result<?> viewResume(@PathVariable Long personId) {
        UnemployedPerson person = personMapper.selectById(personId);
        if (person == null) {
            return Result.error("人员不存在");
        }
        return Result.success(person);
    }
}
