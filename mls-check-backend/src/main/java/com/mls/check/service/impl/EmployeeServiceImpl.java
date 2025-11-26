package com.mls.check.service.impl;

import com.mls.check.dto.EmployeeVO;
import com.mls.check.entity.Employee;
import com.mls.check.mapper.EmployeeMapper;
import com.mls.check.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 员工服务实现类
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeMapper employeeMapper;

    /**
     * 根据员工ID查询员工信息
     * 
     * @param employeeId 员工ID
     * @return 员工信息
     */
    @Override
    public Employee getById(Integer employeeId) {
        return employeeMapper.selectById(employeeId);
    }

    /**
     * 根据登录账号查询员工信息
     *
     * @param loginAccount 登录账号
     * @return 员工信息
     */
    @Override
    public Employee getByLoginAccount(String loginAccount) {
        return employeeMapper.selectByLoginAccount(loginAccount);
    }

    /**
     * 获取员工列表
     *
     * @param isActive 是否启用（可选）
     * @return 员工列表
     */
    @Override
    public List<EmployeeVO> getEmployeeList(Integer isActive) {
        List<Employee> employees = employeeMapper.selectEmployeeList(isActive);
        List<EmployeeVO> voList = new ArrayList<EmployeeVO>();

        for (Employee employee : employees) {
            EmployeeVO vo = new EmployeeVO();
            vo.setEmployeeId(employee.getEmployeeId());
            vo.setName(employee.getName());
            vo.setLoginAccount(employee.getLoginAccount());
            vo.setRole(employee.getRole());
            vo.setIsActive(employee.getIsActive());
            voList.add(vo);
        }

        return voList;
    }
}

