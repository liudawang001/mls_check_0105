package com.mls.check.service;

import com.mls.check.dto.LoginDTO;
import com.mls.check.dto.LoginVO;

/**
 * 认证服务接口
 * 提供用户登录、登出等认证相关功能
 * 
 * @author MLS
 * @since 2025-11-26
 */
public interface AuthService {

    /**
     * 用户登录
     * 验证用户名和密码，返回登录信息
     * 
     * @param loginDTO 登录请求数据
     * @return 登录成功返回用户信息和token
     */
    LoginVO login(LoginDTO loginDTO);

    /**
     * 根据员工ID获取登录信息
     * 用于获取当前登录用户信息
     * 
     * @param employeeId 员工ID
     * @return 用户登录信息
     */
    LoginVO getLoginInfo(Integer employeeId);
}

