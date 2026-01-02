package com.zdy.zhaocaibao.controller;

import com.zdy.zhaocaibao.common.Result;
import com.zdy.zhaocaibao.dto.LoginDTO;
import com.zdy.zhaocaibao.entity.SysUser;
import com.zdy.zhaocaibao.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private ISysUserService sysUserService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<String> login(@RequestBody LoginDTO loginDTO) {
        String token = sysUserService.login(loginDTO);
        return Result.success(token);
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody SysUser sysUser) {
        sysUserService.register(sysUser);
        return Result.success();
    }
}
