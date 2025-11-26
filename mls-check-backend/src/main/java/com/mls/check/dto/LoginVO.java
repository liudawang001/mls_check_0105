package com.mls.check.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 登录响应 VO
 * 用于返回给前端的用户登录信息
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Data
public class LoginVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 员工编号
     */
    private Integer employeeId;

    /**
     * 姓名
     */
    private String name;

    /**
     * 登录账号
     */
    private String loginAccount;

    /**
     * 角色: employee/manager/admin
     */
    private String role;

    /**
     * 认证令牌（简单实现，使用 employeeId 作为 token）
     */
    private String token;
}

