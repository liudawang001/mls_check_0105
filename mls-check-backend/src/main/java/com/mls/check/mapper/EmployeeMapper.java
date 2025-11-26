package com.mls.check.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mls.check.entity.Employee;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 员工信息 Mapper 接口
 * 继承 MyBatis Plus 的 BaseMapper，自动获得基础 CRUD 方法
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Mapper
public interface EmployeeMapper extends BaseMapper<Employee> {

    /**
     * 根据登录账号查询员工信息
     * 
     * @param loginAccount 登录账号
     * @return 员工信息
     */
    @Select("SELECT * FROM employees WHERE login_account = #{loginAccount}")
    Employee selectByLoginAccount(@Param("loginAccount") String loginAccount);

    /**
     * 根据登录账号和密码查询员工信息（用于登录验证）
     *
     * @param loginAccount 登录账号
     * @param password     密码
     * @return 员工信息
     */
    @Select("SELECT * FROM employees WHERE login_account = #{loginAccount} AND password = #{password} AND is_active = 1")
    Employee selectByAccountAndPassword(@Param("loginAccount") String loginAccount,
                                         @Param("password") String password);

    /**
     * 查询员工列表
     *
     * @param isActive 是否启用（可选）
     * @return 员工列表
     */
    List<Employee> selectEmployeeList(@Param("isActive") Integer isActive);
}

