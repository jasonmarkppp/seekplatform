package com.employment.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.employment.dto.ChangePasswordDTO;
import com.employment.entity.SysUser;
import com.employment.service.SysUserService;
import com.employment.vo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

/**
 * 用户管理控制器
 */
@Tag(name = "用户管理")
@RestController
@RequestMapping("/system/user")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService userService;
    private final PasswordEncoder passwordEncoder;

    /**
     * 分页查询用户列表
     */
    @Operation(summary = "分页查询用户")
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:user:list') or hasAuthority('*:*:*')")
    public Result<?> list(@RequestParam(defaultValue = "1") Integer pageNum,
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) String username,
                          @RequestParam(required = false) String phone,
                          @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(username), SysUser::getUsername, username)
                .like(StringUtils.hasText(phone), SysUser::getPhone, phone)
                .eq(status != null, SysUser::getStatus, status)
                .orderByDesc(SysUser::getCreateTime);

        Page<SysUser> page = userService.page(new Page<>(pageNum, pageSize), wrapper);
        // 清除密码信息
        page.getRecords().forEach(u -> u.setPassword(null));
        return Result.success(page);
    }

    /**
     * 获取用户详情
     */
    @Operation(summary = "获取用户详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:user:list') or hasAuthority('*:*:*')")
    public Result<?> getById(@PathVariable Long id) {
        SysUser user = userService.getById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.success(user);
    }

    /**
     * 新增用户
     */
    @Operation(summary = "新增用户")
    @PostMapping
    @PreAuthorize("hasAuthority('system:user:add') or hasAuthority('*:*:*')")
    public Result<?> add(@RequestBody SysUser user) {
        // 检查用户名是否已存在
        if (userService.getByUsername(user.getUsername()) != null) {
            return Result.error("用户名已存在");
        }
        // 默认密码
        user.setPassword(passwordEncoder.encode("123456"));
        userService.save(user);
        return Result.success();
    }

    /**
     * 修改用户
     */
    @Operation(summary = "修改用户")
    @PutMapping
    @PreAuthorize("hasAuthority('system:user:edit') or hasAuthority('*:*:*')")
    public Result<?> update(@RequestBody SysUser user) {
        user.setPassword(null); // 不更新密码
        userService.updateById(user);
        return Result.success();
    }

    /**
     * 删除用户
     */
    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:user:delete') or hasAuthority('*:*:*')")
    public Result<?> delete(@PathVariable Long id) {
        userService.removeById(id);
        return Result.success();
    }

    /**
     * 重置密码
     */
    @Operation(summary = "重置密码")
    @PutMapping("/resetPwd/{id}")
    @PreAuthorize("hasAuthority('system:user:edit') or hasAuthority('*:*:*')")
    public Result<?> resetPassword(@PathVariable Long id) {
        userService.resetPassword(id, "123456");
        return Result.success("密码已重置为123456");
    }

    /**
     * 修改密码
     */
    @Operation(summary = "修改密码")
    @PutMapping("/changePassword")
    public Result<?> changePassword(@RequestBody ChangePasswordDTO dto) {
        // 从SecurityContext获取当前用户
        org.springframework.security.core.Authentication auth =
                org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        com.employment.security.LoginUser loginUser = (com.employment.security.LoginUser) auth.getPrincipal();
        userService.changePassword(loginUser.getUser().getId(), dto.getOldPassword(), dto.getNewPassword());
        return Result.success("密码修改成功");
    }

    /**
     * 修改用户状态
     */
    @Operation(summary = "修改用户状态")
    @PutMapping("/status")
    @PreAuthorize("hasAuthority('system:user:edit') or hasAuthority('*:*:*')")
    public Result<?> changeStatus(@RequestBody SysUser user) {
        SysUser updateUser = new SysUser();
        updateUser.setId(user.getId());
        updateUser.setStatus(user.getStatus());
        userService.updateById(updateUser);
        return Result.success();
    }
}
