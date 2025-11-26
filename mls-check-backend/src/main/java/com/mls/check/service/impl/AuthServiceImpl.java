package com.mls.check.service.impl;

import com.mls.check.common.BusinessException;
import com.mls.check.common.ResultCode;
import com.mls.check.dto.LoginDTO;
import com.mls.check.dto.LoginVO;
import com.mls.check.entity.Employee;
import com.mls.check.mapper.EmployeeMapper;
import com.mls.check.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * 认证服务实现类
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private EmployeeMapper employeeMapper;

    /**
     * 用户登录
     * 1. 验证账号密码
     * 2. 检查账号是否启用
     * 3. 生成简单token返回
     * 
     * @param loginDTO 登录请求数据
     * @return 登录成功返回用户信息和token
     */
    @Override
    public LoginVO login(LoginDTO loginDTO) {
        log.info("用户登录: {}", loginDTO.getLoginAccount());

        // 根据账号和密码查询员工（明文密码匹配）
        Employee employee = employeeMapper.selectByAccountAndPassword(
                loginDTO.getLoginAccount(),
                loginDTO.getPassword()
        );

        // 验证用户是否存在
        if (employee == null) {
            log.warn("登录失败，用户名或密码错误: {}", loginDTO.getLoginAccount());
            throw new BusinessException(ResultCode.LOGIN_FAILED);
        }

        // 验证账号是否启用
        if (employee.getIsActive() != 1) {
            log.warn("登录失败，账号已禁用: {}", loginDTO.getLoginAccount());
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }

        // 构建登录响应
        LoginVO loginVO = new LoginVO();
        loginVO.setEmployeeId(employee.getEmployeeId());
        loginVO.setName(employee.getName());
        loginVO.setLoginAccount(employee.getLoginAccount());
        loginVO.setRole(employee.getRole());
        // 生成简单token（实际项目建议使用JWT）
        loginVO.setToken(generateToken(employee.getEmployeeId()));

        log.info("用户登录成功: {}, 角色: {}", employee.getName(), employee.getRole());
        return loginVO;
    }

    /**
     * 根据员工ID获取登录信息
     * 
     * @param employeeId 员工ID
     * @return 用户登录信息
     */
    @Override
    public LoginVO getLoginInfo(Integer employeeId) {
        Employee employee = employeeMapper.selectById(employeeId);

        if (employee == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "用户不存在");
        }

        LoginVO loginVO = new LoginVO();
        loginVO.setEmployeeId(employee.getEmployeeId());
        loginVO.setName(employee.getName());
        loginVO.setLoginAccount(employee.getLoginAccount());
        loginVO.setRole(employee.getRole());

        return loginVO;
    }

    /**
     * 生成简单的认证令牌
     * 
     * @param employeeId 员工ID
     * @return 认证令牌
     */
    private String generateToken(Integer employeeId) {
        // 简单实现：employeeId + UUID
        return employeeId + "_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }
}

