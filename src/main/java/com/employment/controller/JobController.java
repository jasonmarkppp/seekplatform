package com.employment.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.employment.entity.JobPost;
import com.employment.entity.JobRecommendation;
import com.employment.mapper.JobPostMapper;
import com.employment.mapper.JobRecommendationMapper;
import com.employment.vo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 岗位管理控制器
 */
@Tag(name = "岗位管理")
@RestController
@RequestMapping("/job")
@RequiredArgsConstructor
public class JobController {

    private final JobPostMapper jobPostMapper;
    private final JobRecommendationMapper recommendationMapper;

    /**
     * 分页查询岗位列表
     */
    @Operation(summary = "分页查询岗位列表")
    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) String jobName,
                          @RequestParam(required = false) String companyName,
                          @RequestParam(required = false) String workCity,
                          @RequestParam(required = false) String industry,
                          @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<JobPost> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(jobName), JobPost::getJobName, jobName)
                .like(StringUtils.hasText(companyName), JobPost::getCompanyName, companyName)
                .eq(StringUtils.hasText(workCity), JobPost::getWorkCity, workCity)
                .eq(StringUtils.hasText(industry), JobPost::getIndustry, industry)
                .eq(status != null, JobPost::getStatus, status)
                .orderByDesc(JobPost::getCreateTime);

        Page<JobPost> page = jobPostMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return Result.success(page);
    }

    /**
     * 获取岗位详情
     */
    @Operation(summary = "获取岗位详情")
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        return Result.success(jobPostMapper.selectById(id));
    }

    /**
     * 新增岗位
     */
    @Operation(summary = "新增岗位")
    @PostMapping
    public Result<?> add(@RequestBody JobPost jobPost) {
        jobPostMapper.insert(jobPost);
        return Result.success();
    }

    /**
     * 修改岗位
     */
    @Operation(summary = "修改岗位")
    @PutMapping
    public Result<?> update(@RequestBody JobPost jobPost) {
        jobPostMapper.updateById(jobPost);
        return Result.success();
    }

    /**
     * 删除岗位
     */
    @Operation(summary = "删除岗位")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        jobPostMapper.deleteById(id);
        return Result.success();
    }

    // ============== 岗位推荐 ==============

    /**
     * 获取岗位推荐列表
     */
    @Operation(summary = "获取岗位推荐列表")
    @GetMapping("/recommend/list")
    public Result<?> recommendList(@RequestParam(defaultValue = "1") Integer pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                   @RequestParam(required = false) Long personId) {
        LambdaQueryWrapper<JobRecommendation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(personId != null, JobRecommendation::getPersonId, personId)
                .orderByDesc(JobRecommendation::getCreateTime);
        Page<JobRecommendation> page = recommendationMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return Result.success(page);
    }

    /**
     * 新增岗位推荐
     */
    @Operation(summary = "新增岗位推荐")
    @PostMapping("/recommend")
    public Result<?> addRecommend(@RequestBody JobRecommendation recommendation) {
        recommendationMapper.insert(recommendation);
        return Result.success();
    }

    /**
     * 更新推荐状态
     */
    @Operation(summary = "更新推荐状态")
    @PutMapping("/recommend")
    public Result<?> updateRecommend(@RequestBody JobRecommendation recommendation) {
        recommendationMapper.updateById(recommendation);
        return Result.success();
    }

    /**
     * 删除推荐
     */
    @Operation(summary = "删除推荐")
    @DeleteMapping("/recommend/{id}")
    public Result<?> deleteRecommend(@PathVariable Long id) {
        recommendationMapper.deleteById(id);
        return Result.success();
    }
}
