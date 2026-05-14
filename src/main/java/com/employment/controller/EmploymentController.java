package com.employment.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.employment.entity.EmploymentRecord;
import com.employment.entity.FollowUpRecord;
import com.employment.mapper.EmploymentRecordMapper;
import com.employment.mapper.FollowUpRecordMapper;
import com.employment.vo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 就业跟踪控制器
 */
@Tag(name = "就业跟踪")
@RestController
@RequestMapping("/employment")
@RequiredArgsConstructor
public class EmploymentController {

    private final EmploymentRecordMapper employmentRecordMapper;
    private final FollowUpRecordMapper followUpRecordMapper;

    // ============== 就业记录 ==============

    /**
     * 分页查询就业记录
     */
    @Operation(summary = "分页查询就业记录")
    @GetMapping("/record/list")
    public Result<?> recordList(@RequestParam(defaultValue = "1") Integer pageNum,
                                @RequestParam(defaultValue = "10") Integer pageSize,
                                @RequestParam(required = false) Long personId) {
        LambdaQueryWrapper<EmploymentRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(personId != null, EmploymentRecord::getPersonId, personId)
                .orderByDesc(EmploymentRecord::getCreateTime);
        Page<EmploymentRecord> page = employmentRecordMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return Result.success(page);
    }

    /**
     * 新增就业记录
     */
    @Operation(summary = "新增就业记录")
    @PostMapping("/record")
    public Result<?> addRecord(@RequestBody EmploymentRecord record) {
        employmentRecordMapper.insert(record);
        return Result.success();
    }

    /**
     * 修改就业记录
     */
    @Operation(summary = "修改就业记录")
    @PutMapping("/record")
    public Result<?> updateRecord(@RequestBody EmploymentRecord record) {
        employmentRecordMapper.updateById(record);
        return Result.success();
    }

    /**
     * 删除就业记录
     */
    @Operation(summary = "删除就业记录")
    @DeleteMapping("/record/{id}")
    public Result<?> deleteRecord(@PathVariable Long id) {
        employmentRecordMapper.deleteById(id);
        return Result.success();
    }

    // ============== 跟踪记录 ==============

    /**
     * 分页查询跟踪记录
     */
    @Operation(summary = "分页查询跟踪记录")
    @GetMapping("/follow/list")
    public Result<?> followList(@RequestParam(defaultValue = "1") Integer pageNum,
                                @RequestParam(defaultValue = "10") Integer pageSize,
                                @RequestParam(required = false) Long personId,
                                @RequestParam(required = false) Integer followType) {
        LambdaQueryWrapper<FollowUpRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(personId != null, FollowUpRecord::getPersonId, personId)
                .eq(followType != null, FollowUpRecord::getFollowType, followType)
                .orderByDesc(FollowUpRecord::getCreateTime);
        Page<FollowUpRecord> page = followUpRecordMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return Result.success(page);
    }

    /**
     * 新增跟踪记录
     */
    @Operation(summary = "新增跟踪记录")
    @PostMapping("/follow")
    public Result<?> addFollow(@RequestBody FollowUpRecord record) {
        followUpRecordMapper.insert(record);
        return Result.success();
    }

    /**
     * 修改跟踪记录
     */
    @Operation(summary = "修改跟踪记录")
    @PutMapping("/follow")
    public Result<?> updateFollow(@RequestBody FollowUpRecord record) {
        followUpRecordMapper.updateById(record);
        return Result.success();
    }

    /**
     * 删除跟踪记录
     */
    @Operation(summary = "删除跟踪记录")
    @DeleteMapping("/follow/{id}")
    public Result<?> deleteFollow(@PathVariable Long id) {
        followUpRecordMapper.deleteById(id);
        return Result.success();
    }
}
