package com.employment.controller.seeker;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.employment.entity.PersonAccount;
import com.employment.entity.UnemployedPerson;
import com.employment.mapper.PersonAccountMapper;
import com.employment.mapper.UnemployedPersonMapper;
import com.employment.util.JwtUtil;
import com.employment.vo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 求职者端 - 认证控制器
 */
@Tag(name = "求职者端-认证管理")
@RestController
@RequestMapping("/seeker/auth")
@RequiredArgsConstructor
public class SeekerAuthController {

    private final PersonAccountMapper accountMapper;
    private final UnemployedPersonMapper personMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /**
     * 求职者登录
     */
    @Operation(summary = "求职者登录")
    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> loginForm) {
        String username = loginForm.get("username");
        String password = loginForm.get("password");

        PersonAccount account = accountMapper.selectOne(
                new LambdaQueryWrapper<PersonAccount>()
                        .eq(PersonAccount::getUsername, username)
                        .eq(PersonAccount::getStatus, 1)
        );

        if (account == null || !passwordEncoder.matches(password, account.getPassword())) {
            return Result.error("用户名或密码错误");
        }

        // 生成token
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", account.getId());
        claims.put("personId", account.getPersonId());
        claims.put("userType", "seeker");
        String token = jwtUtil.generateToken(username, claims);

        // 获取人员信息
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", account.getId());
        userInfo.put("username", account.getUsername());
        userInfo.put("phone", account.getPhone());
        userInfo.put("avatar", account.getAvatar() != null ? account.getAvatar() : "");
        userInfo.put("personId", account.getPersonId());

        if (account.getPersonId() != null) {
            UnemployedPerson person = personMapper.selectById(account.getPersonId());
            if (person != null) {
                userInfo.put("name", person.getName());
                userInfo.put("profileComplete", true);
            }
        } else {
            userInfo.put("name", account.getUsername());
            userInfo.put("profileComplete", false);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", userInfo);
        return Result.success(result);
    }

    /**
     * 求职者注册
     */
    @Operation(summary = "求职者注册")
    @PostMapping("/register")
    public Result<?> register(@RequestBody Map<String, String> form) {
        String username = form.get("username");
        String password = form.get("password");
        String phone = form.get("phone");
        String email = form.get("email");

        // 校验用户名唯一性
        Long count = accountMapper.selectCount(
                new LambdaQueryWrapper<PersonAccount>().eq(PersonAccount::getUsername, username)
        );
        if (count > 0) {
            return Result.error("用户名已存在");
        }

        PersonAccount account = new PersonAccount();
        account.setUsername(username);
        account.setPassword(passwordEncoder.encode(password));
        account.setPhone(phone);
        account.setEmail(email);
        accountMapper.insert(account);

        return Result.success("注册成功");
    }

    /**
     * 获取当前用户信息
     */
    @Operation(summary = "获取当前用户信息")
    @GetMapping("/info")
    public Result<?> getUserInfo(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtil.getClaimFromToken(token, "userId", Long.class);

        PersonAccount account = accountMapper.selectById(userId);
        Map<String, Object> info = new HashMap<>();
        info.put("id", account.getId());
        info.put("username", account.getUsername());
        info.put("phone", account.getPhone());
        info.put("email", account.getEmail());
        info.put("avatar", account.getAvatar());
        info.put("personId", account.getPersonId());

        if (account.getPersonId() != null) {
            UnemployedPerson person = personMapper.selectById(account.getPersonId());
            info.put("person", person);
        }

        return Result.success(info);
    }

    /**
     * 完善个人资料（关联或创建人员信息）
     */
    @Operation(summary = "完善个人资料")
    @PostMapping("/profile")
    public Result<?> completeProfile(@RequestHeader("Authorization") String authHeader,
                                     @RequestBody UnemployedPerson person) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtil.getClaimFromToken(token, "userId", Long.class);

        PersonAccount account = accountMapper.selectById(userId);

        if (account.getPersonId() != null) {
            // 更新已有人员信息
            person.setId(account.getPersonId());
            personMapper.updateById(person);
        } else {
            // 创建新的人员记录并关联
            person.setEmploymentStatus(0); // 待就业
            personMapper.insert(person);
            account.setPersonId(person.getId());
            accountMapper.updateById(account);
        }

        return Result.success("资料保存成功");
    }
}
