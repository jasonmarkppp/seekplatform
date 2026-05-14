package com.employment.controller.company;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.employment.entity.Company;
import com.employment.entity.CompanyUser;
import com.employment.mapper.CompanyMapper;
import com.employment.mapper.CompanyUserMapper;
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
 * 企业端 - 认证控制器
 */
@Tag(name = "企业端-认证管理")
@RestController
@RequestMapping("/company/auth")
@RequiredArgsConstructor
public class CompanyAuthController {

    private final CompanyUserMapper companyUserMapper;
    private final CompanyMapper companyMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /**
     * 企业用户登录
     */
    @Operation(summary = "企业用户登录")
    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> loginForm) {
        String username = loginForm.get("username");
        String password = loginForm.get("password");

        CompanyUser user = companyUserMapper.selectOne(
                new LambdaQueryWrapper<CompanyUser>()
                        .eq(CompanyUser::getUsername, username)
                        .eq(CompanyUser::getStatus, 1)
        );

        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            return Result.error("用户名或密码错误");
        }

        // 查询企业信息
        Company company = companyMapper.selectById(user.getCompanyId());
        if (company == null || company.getStatus() != 1) {
            return Result.error("企业未通过审核或已被禁用");
        }

        // 生成token
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("companyId", user.getCompanyId());
        claims.put("userType", "company");
        String token = jwtUtil.generateToken(username, claims);

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "realName", user.getRealName() != null ? user.getRealName() : "",
                "companyId", user.getCompanyId(),
                "companyName", company.getCompanyName(),
                "position", user.getPosition() != null ? user.getPosition() : ""
        ));

        return Result.success(result);
    }

    /**
     * 企业注册
     */
    @Operation(summary = "企业注册")
    @PostMapping("/register")
    public Result<?> register(@RequestBody Map<String, String> form) {
        String companyName = form.get("companyName");
        String creditCode = form.get("creditCode");
        String username = form.get("username");
        String password = form.get("password");
        String realName = form.get("realName");
        String phone = form.get("phone");

        // 校验用户名唯一性
        Long count = companyUserMapper.selectCount(
                new LambdaQueryWrapper<CompanyUser>().eq(CompanyUser::getUsername, username)
        );
        if (count > 0) {
            return Result.error("用户名已存在");
        }

        // 创建企业
        Company company = new Company();
        company.setCompanyName(companyName);
        company.setCreditCode(creditCode);
        company.setContactPerson(realName);
        company.setContactPhone(phone);
        company.setStatus(0); // 待审核
        companyMapper.insert(company);

        // 创建企业用户
        CompanyUser user = new CompanyUser();
        user.setCompanyId(company.getId());
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRealName(realName);
        user.setPhone(phone);
        companyUserMapper.insert(user);

        return Result.success("注册成功，请等待管理员审核");
    }

    /**
     * 获取企业信息
     */
    @Operation(summary = "获取当前企业信息")
    @GetMapping("/info")
    public Result<?> getCompanyInfo(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        Long companyId = jwtUtil.getClaimFromToken(token, "companyId", Long.class);

        Company company = companyMapper.selectById(companyId);
        return Result.success(company);
    }
}
