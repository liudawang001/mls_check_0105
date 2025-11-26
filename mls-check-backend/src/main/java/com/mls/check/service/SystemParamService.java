package com.mls.check.service;

import com.mls.check.dto.SystemParamVO;

import java.util.List;
import java.util.Map;

/**
 * 系统参数服务接口
 * 提供系统参数（下拉框选项）查询功能
 * 
 * @author MLS
 * @since 2025-11-26
 */
public interface SystemParamService {

    /**
     * 根据参数类型获取参数列表
     * 
     * @param paramType 参数类型 (difficulty/pattern_type/order_type/process_type)
     * @return 参数列表
     */
    List<SystemParamVO> getByType(String paramType);

    /**
     * 获取所有类型的参数（按类型分组）
     * 
     * @return Map结构，key为参数类型，value为该类型的参数列表
     */
    Map<String, List<SystemParamVO>> getAllGroupByType();
}

