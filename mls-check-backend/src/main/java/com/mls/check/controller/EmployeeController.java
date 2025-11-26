package com.mls.check.controller;

import com.mls.check.common.Result;
import com.mls.check.dto.EmployeeVO;
import com.mls.check.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 员工控制器
 * 提供员工信息查询接口
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Slf4j
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    /**
     * 获取所有员工列表
     * 
     * @param isActive 是否启用（可选）
     * @return 员工列表
     */
    @GetMapping("/list")
    public Result<List<EmployeeVO>> getList(
            @RequestParam(value = "isActive", required = false) Integer isActive) {
        log.info("查询员工列表, 是否启用: {}", isActive);
        List<EmployeeVO> list = employeeService.getEmployeeList(isActive);
        return Result.success(list);
    }
}

