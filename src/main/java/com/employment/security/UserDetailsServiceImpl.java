package com.employment.security;

import com.employment.entity.SysUser;
import com.employment.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.util.HashSet;
import java.util.Set;

/**
 * 用户认证Service
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final SysUserMapper sysUserMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 查询用户
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, username)
                        .eq(SysUser::getDelFlag, 0)
        );

        if (user == null) {
            throw new UsernameNotFoundException("用户不存在：" + username);
        }

        if (user.getStatus() == 0) {
            throw new UsernameNotFoundException("用户已被禁用：" + username);
        }

        // 查询权限
        Set<String> permissions = new HashSet<>();
        Set<String> roleKeys = sysUserMapper.selectRoleKeysByUserId(user.getId());

        // 管理员拥有所有权限
        if (roleKeys.contains("admin")) {
            permissions.add("*:*:*");
        } else {
            permissions = sysUserMapper.selectPermsByUserId(user.getId());
        }

        return new LoginUser(user, permissions);
    }
}
