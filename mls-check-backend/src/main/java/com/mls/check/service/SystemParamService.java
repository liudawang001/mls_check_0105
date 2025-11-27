package com.mls.check.service;

import com.mls.check.dto.SystemParamDTO;
import com.mls.check.dto.SystemParamVO;
import com.mls.check.entity.SystemParam;

import java.util.List;
import java.util.Map;

/**
 * 系统参数服务接口
 * 提供系统参数（下拉框选项）查询和管理功能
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

    /**
     * 根据参数类型获取完整参数列表（包含所有字段，用于管理界面）
     *
     * @param paramType 参数类型
     * @return 完整参数列表
     */
    List<SystemParam> getFullListByType(String paramType);

    /**
     * 新增系统参数
     *
     * @param dto 参数数据
     * @return 参数ID
     */
    Integer createParam(SystemParamDTO dto);

    /**
     * 修改系统参数
     *
     * @param dto 参数数据
     * @return 是否成功
     */
    Boolean updateParam(SystemParamDTO dto);

    /**
     * 删除系统参数
     *
     * @param paramId 参数ID
     * @return 是否成功
     */
    Boolean deleteParam(Integer paramId);
}

