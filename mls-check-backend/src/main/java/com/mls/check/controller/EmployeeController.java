package com.mls.check.controller;

import com.mls.check.common.Result;
import com.mls.check.dto.EmployeeDTO;
import com.mls.check.dto.EmployeeVO;
import com.mls.check.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 员工控制器
 * 提供员工信息查询和管理接口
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

    /**
     * 新增员工
     *
     * @param dto 员工信息
     * @return 员工ID
     */
    @PostMapping
    public Result<Integer> create(@RequestBody EmployeeDTO dto) {
        log.info("新增员工, 账号: {}", dto.getLoginAccount());
        try {
            Integer employeeId = employeeService.createEmployee(dto);
            return Result.success("新增成功", employeeId);
        } catch (Exception e) {
            log.error("新增员工失败", e);
            return Result.error(500, e.getMessage());
        }
    }

    /**
     * 修改员工信息
     *
     * @param dto 员工信息
     * @return 是否成功
     */
    @PutMapping
    public Result<Boolean> update(@RequestBody EmployeeDTO dto) {
        log.info("修改员工信息, ID: {}", dto.getEmployeeId());
        try {
            Boolean success = employeeService.updateEmployee(dto);
            return Result.success("修改成功", success);
        } catch (Exception e) {
            log.error("修改员工信息失败", e);
            return Result.error(500, e.getMessage());
        }
    }

    /**
     * 删除员工（逻辑删除）
     *
     * @param employeeId 员工ID
     * @return 是否成功
     */
    @DeleteMapping("/{employeeId}")
    public Result<Boolean> delete(@PathVariable Integer employeeId) {
        log.info("删除员工, ID: {}", employeeId);
        try {
            Boolean success = employeeService.deleteEmployee(employeeId);
            return Result.success("删除成功", success);
        } catch (Exception e) {
            log.error("删除员工失败", e);
            return Result.error(500, e.getMessage());
        }
    }
}

