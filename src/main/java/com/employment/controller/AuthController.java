package com.employment.controller;

import com.employment.dto.LoginDTO;
import com.employment.entity.SysMenu;
import com.employment.entity.SysUser;
import com.employment.mapper.SysMenuMapper;
import com.employment.mapper.SysUserMapper;
import com.employment.security.LoginUser;
import com.employment.util.JwtUtil;
import com.employment.vo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 认证控制器
 */
@Tag(name = "认证管理")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final SysMenuMapper menuMapper;
    private final SysUserMapper userMapper;

    /**
     * 用户登录
     */
    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<?> login(@Valid @RequestBody LoginDTO loginDTO) {
        // 认证
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword())
        );

        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        SysUser user = loginUser.getUser();

        // 生成token
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("username", user.getUsername());
        String token = jwtUtil.generateToken(user.getUsername(), claims);

        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "nickname", user.getNickname() != null ? user.getNickname() : user.getUsername(),
                "avatar", user.getAvatar() != null ? user.getAvatar() : ""
        ));

        return Result.success(result);
    }

    /**
     * 获取当前用户信息
     */
    @Operation(summary = "获取当前用户信息")
    @GetMapping("/info")
    public Result<?> getUserInfo() {
        LoginUser loginUser = (LoginUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        SysUser user = loginUser.getUser();

        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("nickname", user.getNickname());
        result.put("email", user.getEmail());
        result.put("phone", user.getPhone());
        result.put("avatar", user.getAvatar());
        result.put("sex", user.getSex());
        result.put("permissions", loginUser.getPermissions());
        result.put("roles", userMapper.selectRoleKeysByUserId(user.getId()));

        return Result.success(result);
    }

    /**
     * 获取当前用户菜单
     */
    @Operation(summary = "获取路由菜单")
    @GetMapping("/menus")
    public Result<?> getMenus() {
        LoginUser loginUser = (LoginUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = loginUser.getUser().getId();

        Set<String> roleKeys = userMapper.selectRoleKeysByUserId(userId);
        List<SysMenu> menus;

        if (roleKeys.contains("admin")) {
            // 管理员获取所有菜单
            menus = menuMapper.selectList(null);
        } else {
            menus = menuMapper.selectMenusByUserId(userId);
        }

        // 构建树形结构
        List<Map<String, Object>> menuTree = buildMenuTree(menus, 0L);
        return Result.success(menuTree);
    }

    /**
     * 构建菜单树
     */
    private List<Map<String, Object>> buildMenuTree(List<SysMenu> menus, Long parentId) {
        return menus.stream()
                .filter(m -> m.getParentId().equals(parentId))
                .sorted(Comparator.comparingInt(m -> m.getSort() != null ? m.getSort() : 0))
                .map(menu -> {
                    Map<String, Object> node = new LinkedHashMap<>();
                    node.put("id", menu.getId());
                    node.put("menuName", menu.getMenuName());
                    node.put("path", menu.getPath());
                    node.put("component", menu.getComponent());
                    node.put("menuType", menu.getMenuType());
                    node.put("icon", menu.getIcon());
                    node.put("perms", menu.getPerms());
                    node.put("sort", menu.getSort());
                    List<Map<String, Object>> children = buildMenuTree(menus, menu.getId());
                    if (!children.isEmpty()) {
                        node.put("children", children);
                    }
                    return node;
                })
                .collect(Collectors.toList());
    }

    /**
     * 退出登录
     */
    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public Result<?> logout() {
        return Result.success("退出成功");
    }
}
