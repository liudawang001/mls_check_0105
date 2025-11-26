package com.mls.check.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 员工信息实体类
 * 对应数据库表: employees
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Data
@TableName("employees")
public class Employee implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 员工编号（主键，自增）
     */
    @TableId(value = "employee_id", type = IdType.AUTO)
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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}

