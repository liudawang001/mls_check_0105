package com.mls.check.controller;

import com.mls.check.common.Result;
import com.mls.check.dto.SystemParamDTO;
import com.mls.check.dto.SystemParamVO;
import com.mls.check.entity.SystemParam;
import com.mls.check.service.SystemParamService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 系统参数控制器
 * 提供下拉框选项数据查询和参数管理接口
 *
 * @author MLS
 * @since 2025-11-26
 */
@Slf4j
@RestController
@RequestMapping("/api/system-params")
public class SystemParamController {

    @Autowired
    private SystemParamService systemParamService;

    /**
     * 根据参数类型获取参数列表（简化版，用于下拉框）
     * 用于获取下拉框选项
     *
     * @param paramType 参数类型（difficulty/pattern_type/order_type/process_type）
     * @return 参数列表
     */
    @GetMapping("/list")
    public Result<List<SystemParam>> getByType(@RequestParam("paramType") String paramType) {
        log.debug("获取系统参数, 类型: {}", paramType);
        List<SystemParam> list = systemParamService.getFullListByType(paramType);
        return Result.success(list);
    }

    /**
     * 获取所有类型的参数（按类型分组）
     * 一次性获取所有下拉框选项数据
     *
     * @return Map结构，key为参数类型，value为该类型的参数列表
     */
    @GetMapping("/all")
    public Result<Map<String, List<SystemParamVO>>> getAll() {
        log.debug("获取所有系统参数");
        Map<String, List<SystemParamVO>> map = systemParamService.getAllGroupByType();
        return Result.success(map);
    }

    /**
     * 新增系统参数
     *
     * @param dto 参数数据
     * @return 参数ID
     */
    @PostMapping
    public Result<Integer> create(@RequestBody SystemParamDTO dto) {
        log.info("新增系统参数, 类型: {}, 名称: {}", dto.getParamType(), dto.getParamLabel());
        try {
            Integer paramId = systemParamService.createParam(dto);
            return Result.success("新增成功", paramId);
        } catch (Exception e) {
            log.error("新增系统参数失败", e);
            return Result.error(500, e.getMessage());
        }
    }

    /**
     * 修改系统参数
     *
     * @param dto 参数数据
     * @return 是否成功
     */
    @PutMapping
    public Result<Boolean> update(@RequestBody SystemParamDTO dto) {
        log.info("修改系统参数, ID: {}, 名称: {}", dto.getParamId(), dto.getParamLabel());
        try {
            Boolean success = systemParamService.updateParam(dto);
            return Result.success("修改成功", success);
        } catch (Exception e) {
            log.error("修改系统参数失败", e);
            return Result.error(500, e.getMessage());
        }
    }

    /**
     * 删除系统参数
     *
     * @param paramId 参数ID
     * @return 是否成功
     */
    @DeleteMapping("/{paramId}")
    public Result<Boolean> delete(@PathVariable Integer paramId) {
        log.info("删除系统参数, ID: {}", paramId);
        try {
            Boolean success = systemParamService.deleteParam(paramId);
            return Result.success("删除成功", success);
        } catch (Exception e) {
            log.error("删除系统参数失败", e);
            return Result.error(500, e.getMessage());
        }
    }
}

