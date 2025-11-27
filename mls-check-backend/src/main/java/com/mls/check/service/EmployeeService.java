package com.mls.check.service;

import com.mls.check.dto.EmployeeDTO;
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

    /**
     * 新增员工
     *
     * @param dto 员工信息
     * @return 员工ID
     */
    Integer createEmployee(EmployeeDTO dto);

    /**
     * 修改员工信息
     *
     * @param dto 员工信息
     * @return 是否成功
     */
    Boolean updateEmployee(EmployeeDTO dto);

    /**
     * 删除员工（逻辑删除，设置为禁用）
     *
     * @param employeeId 员工ID
     * @return 是否成功
     */
    Boolean deleteEmployee(Integer employeeId);
}

