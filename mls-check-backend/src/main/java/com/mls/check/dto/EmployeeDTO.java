package com.mls.check.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 员工信息请求 DTO
 * 用于接收前端提交的员工数据（新增/修改）
 * 
 * @author MLS
 * @since 2025-11-27
 */
@Data
public class EmployeeDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 员工编号（修改时使用）
     */
    private Integer employeeId;

    /**
     * 姓名
     */
    private String name;

    /**
     * 登录账号（唯一）
     */
    private String loginAccount;

    /**
     * 密码（明文存储）
     */
    private String password;

    /**
     * 角色: employee/manager/admin
     */
    private String role;

    /**
     * 备注
     */
    private String remark;

    /**
     * 是否启用: 0-禁用 1-启用
     */
    private Integer isActive;
}

