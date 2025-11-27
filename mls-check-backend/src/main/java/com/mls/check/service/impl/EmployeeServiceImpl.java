package com.mls.check.service.impl;

import com.mls.check.dto.EmployeeDTO;
import com.mls.check.dto.EmployeeVO;
import com.mls.check.entity.Employee;
import com.mls.check.mapper.EmployeeMapper;
import com.mls.check.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 员工服务实现类
 *
 * @author MLS
 * @since 2025-11-26
 */
@Slf4j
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
            vo.setRemark(employee.getRemark());
            voList.add(vo);
        }

        return voList;
    }

    /**
     * 新增员工
     *
     * @param dto 员工信息
     * @return 员工ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer createEmployee(EmployeeDTO dto) {
        log.info("新增员工, 账号: {}, 姓名: {}", dto.getLoginAccount(), dto.getName());

        // 检查账号是否已存在
        Employee existing = employeeMapper.selectByLoginAccount(dto.getLoginAccount());
        if (existing != null) {
            throw new RuntimeException("登录账号已存在");
        }

        // 创建员工实体
        Employee employee = new Employee();
        employee.setName(dto.getName());
        employee.setLoginAccount(dto.getLoginAccount());
        employee.setPassword(dto.getPassword());
        employee.setRole(dto.getRole());
        employee.setRemark(dto.getRemark());
        employee.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : 1);

        // 插入数据库
        employeeMapper.insert(employee);

        log.info("新增员工成功, ID: {}", employee.getEmployeeId());
        return employee.getEmployeeId();
    }

    /**
     * 修改员工信息
     *
     * @param dto 员工信息
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateEmployee(EmployeeDTO dto) {
        log.info("修改员工信息, ID: {}, 姓名: {}", dto.getEmployeeId(), dto.getName());

        // 检查员工是否存在
        Employee employee = employeeMapper.selectById(dto.getEmployeeId());
        if (employee == null) {
            throw new RuntimeException("员工不存在");
        }

        // 如果修改了账号，检查新账号是否已被其他人使用
        if (!employee.getLoginAccount().equals(dto.getLoginAccount())) {
            Employee existing = employeeMapper.selectByLoginAccount(dto.getLoginAccount());
            if (existing != null && !existing.getEmployeeId().equals(dto.getEmployeeId())) {
                throw new RuntimeException("登录账号已被其他用户使用");
            }
        }

        // 更新员工信息
        employee.setName(dto.getName());
        employee.setLoginAccount(dto.getLoginAccount());
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            employee.setPassword(dto.getPassword());
        }
        employee.setRole(dto.getRole());
        employee.setRemark(dto.getRemark());
        employee.setIsActive(dto.getIsActive());

        // 更新数据库
        int rows = employeeMapper.updateById(employee);

        log.info("修改员工信息成功, 影响行数: {}", rows);
        return rows > 0;
    }

    /**
     * 删除员工（逻辑删除，设置为禁用）
     *
     * @param employeeId 员工ID
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteEmployee(Integer employeeId) {
        log.info("删除员工, ID: {}", employeeId);

        // 检查员工是否存在
        Employee employee = employeeMapper.selectById(employeeId);
        if (employee == null) {
            throw new RuntimeException("员工不存在");
        }

        // 逻辑删除：设置为禁用
        employee.setIsActive(0);
        int rows = employeeMapper.updateById(employee);

        log.info("删除员工成功, 影响行数: {}", rows);
        return rows > 0;
    }
}

