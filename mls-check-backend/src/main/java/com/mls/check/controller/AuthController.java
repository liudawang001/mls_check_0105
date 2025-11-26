package com.mls.check.controller;

import com.mls.check.common.Result;
import com.mls.check.dto.LoginDTO;
import com.mls.check.dto.LoginVO;
import com.mls.check.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 认证控制器
 * 提供用户登录、登出、获取当前用户信息等接口
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * 用户登录
     * 
     * @param loginDTO 登录请求数据
     * @return 登录成功返回用户信息和token
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        log.info("登录请求: {}", loginDTO.getLoginAccount());
        LoginVO loginVO = authService.login(loginDTO);
        return Result.success("登录成功", loginVO);
    }

    /**
     * 退出登录
     * 
     * @return 操作结果
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        log.info("用户退出登录");
        // 简单实现，前端清除本地存储的token即可
        return Result.success("退出成功", null);
    }

    /**
     * 获取当前登录用户信息
     * 
     * @param employeeId 员工ID（从请求头或参数获取）
     * @return 当前用户信息
     */
    @GetMapping("/current-user")
    public Result<LoginVO> getCurrentUser(@RequestParam("employeeId") Integer employeeId) {
        LoginVO loginVO = authService.getLoginInfo(employeeId);
        return Result.success(loginVO);
    }
}

