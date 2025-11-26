package com.mls.check.service;

import com.mls.check.dto.EmployeeVO;
import com.mls.check.entity.Employee;

import java.util.List;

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

    /**
     * 获取员工列表
     *
     * @param isActive 是否启用（可选）
     * @return 员工列表
     */
    List<EmployeeVO> getEmployeeList(Integer isActive);
}

