package com.mls.check.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 系统参数响应 VO
 * 用于返回给前端的下拉框选项数据
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Data
public class SystemParamVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 参数值（作为下拉框的 value）
     */
    private String paramValue;

    /**
     * 参数显示名称（作为下拉框的 label）
     */
    private String paramLabel;
}

