package com.mls.check.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 系统参数请求 DTO
 * 用于接收前端提交的参数数据（新增/修改）
 * 
 * @author MLS
 * @since 2025-11-27
 */
@Data
public class SystemParamDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 参数编号（修改时需要）
     */
    private Integer paramId;

    /**
     * 参数类型
     * difficulty - 难度
     * pattern_type - 花型类型
     * order_type - 理单人员
     * process_type - 工艺类型
     */
    private String paramType;

    /**
     * 参数值
     */
    private String paramValue;

    /**
     * 参数显示名称
     */
    private String paramLabel;

    /**
     * 排序顺序
     */
    private Integer sortOrder;

    /**
     * 是否启用: 0-禁用 1-启用
     */
    private Integer isActive;
}

