package com.mls.check.service;

import com.mls.check.entity.Employee;

/**
 * 员工服务接口
 * 提供员工信息查询相关功能
 * 
 * @author MLS
 * @since 2025-11-26
 */
public interface EmployeeService {

    /**
     * 根据员工ID查询员工信息
     * 
     * @param employeeId 员工ID
     * @return 员工信息
     */
    Employee getById(Integer employeeId);

    /**
     * 根据登录账号查询员工信息
     * 
     * @param loginAccount 登录账号
     * @return 员工信息
     */
    Employee getByLoginAccount(String loginAccount);
}

