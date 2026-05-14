package com.employment.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.employment.entity.UnemployedPerson;
import com.employment.mapper.UnemployedPersonMapper;
import com.employment.vo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 待就业人员管理控制器
 */
@Tag(name = "人员管理")
@RestController
@RequestMapping("/person")
@RequiredArgsConstructor
public class PersonController {

    private final UnemployedPersonMapper personMapper;

    /**
     * 分页查询人员列表
     */
    @Operation(summary = "分页查询人员列表")
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('person:list') or hasAuthority('*:*:*')")
    public Result<?> list(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) String name,
                          @RequestParam(required = false) String idCard,
                          @RequestParam(required = false) String phone,
                          @RequestParam(required = false) String highestEducation,
                          @RequestParam(required = false) String major,
                          @RequestParam(required = false) Integer employmentStatus) {
        LambdaQueryWrapper<UnemployedPerson> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(name), UnemployedPerson::getName, name)
                .like(StringUtils.hasText(idCard), UnemployedPerson::getIdCard, idCard)
                .like(StringUtils.hasText(phone), UnemployedPerson::getPhone, phone)
                .eq(StringUtils.hasText(highestEducation), UnemployedPerson::getHighestEducation, highestEducation)
                .like(StringUtils.hasText(major), UnemployedPerson::getMajor, major)
                .eq(employmentStatus != null, UnemployedPerson::getEmploymentStatus, employmentStatus)
                .orderByDesc(UnemployedPerson::getCreateTime);

        Page<UnemployedPerson> page = personMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return Result.success(page);
    }

    /**
     * 获取人员详情
     */
    @Operation(summary = "获取人员详情")
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        UnemployedPerson person = personMapper.selectById(id);
        return Result.success(person);
    }

    /**
     * 新增人员
     */
    @Operation(summary = "新增人员")
    @PostMapping
    @PreAuthorize("hasAuthority('person:add') or hasAuthority('*:*:*')")
    public Result<?> add(@RequestBody UnemployedPerson person) {
        personMapper.insert(person);
        return Result.success();
    }

    /**
     * 修改人员信息
     */
    @Operation(summary = "修改人员信息")
    @PutMapping
    @PreAuthorize("hasAuthority('person:edit') or hasAuthority('*:*:*')")
    public Result<?> update(@RequestBody UnemployedPerson person) {
        personMapper.updateById(person);
        return Result.success();
    }

    /**
     * 删除人员
     */
    @Operation(summary = "删除人员")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('person:delete') or hasAuthority('*:*:*')")
    public Result<?> delete(@PathVariable Long id) {
        personMapper.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除人员
     */
    @Operation(summary = "批量删除人员")
    @DeleteMapping("/batch")
    @PreAuthorize("hasAuthority('person:delete') or hasAuthority('*:*:*')")
    public Result<?> batchDelete(@RequestBody List<Long> ids) {
        personMapper.deleteBatchIds(ids);
        return Result.success();
    }

    /**
     * 更新就业状态
     */
    @Operation(summary = "更新就业状态")
    @PutMapping("/status/{id}")
    public Result<?> updateStatus(@PathVariable Long id, @RequestParam Integer employmentStatus) {
        UnemployedPerson person = new UnemployedPerson();
        person.setId(id);
        person.setEmploymentStatus(employmentStatus);
        personMapper.updateById(person);
        return Result.success();
    }
}
