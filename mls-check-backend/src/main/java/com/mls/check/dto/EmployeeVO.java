package com.mls.check.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 员工信息 VO
 * 用于返回给前端的员工信息
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Data
public class EmployeeVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 员工ID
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
     * 角色
     */
    private String role;

    /**
     * 是否启用
     */
    private Integer isActive;

    /**
     * 备注
     */
    private String remark;
}

