package com.mls.check.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 工作记录请求 DTO
 * 用于接收前端提交的工作记录数据
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Data
public class WorkRecordDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 记录编号（修改时使用）
     */
    private Integer recordId;

    /**
     * 工作日期（格式: yyyy-MM-dd）
     */
    private String workDate;

    /**
     * 是否为其他工作: 0-任务 1-其他工作
     */
    private Integer isOtherWork;

    /**
     * 其他工作内容（仅当 isOtherWork=1 时需要）
     */
    private String otherWorkContent;

    /**
     * 图片原始文件名（由后端自动获取）
     */
    private String imageName;

    /**
     * 图片存储路径（由后端生成）
     */
    private String imagePath;

    /**
     * 难度: 3.0/2.0/1.0
     */
    private BigDecimal difficulty;

    /**
     * 客户名称
     */
    private String customer;

    /**
     * 理单人员
     */
    private String orderType;

    /**
     * 花型类型
     */
    private String patternType;

    /**
     * 工艺: 活性/数码
     */
    private String processType;

    /**
     * 备注
     */
    private String remark;
}

