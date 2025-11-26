package com.mls.check.controller;

import com.mls.check.common.Result;
import com.mls.check.dto.SystemParamVO;
import com.mls.check.service.SystemParamService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 系统参数控制器
 * 提供下拉框选项数据查询接口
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
     * 根据参数类型获取参数列表
     * 用于获取下拉框选项
     * 
     * @param paramType 参数类型（difficulty/pattern_type/order_type/process_type）
     * @return 参数列表
     */
    @GetMapping("/list")
    public Result<List<SystemParamVO>> getByType(@RequestParam("paramType") String paramType) {
        log.debug("获取系统参数, 类型: {}", paramType);
        List<SystemParamVO> list = systemParamService.getByType(paramType);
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
}

