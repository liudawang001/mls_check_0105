package com.mls.check.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 工作记录响应 VO
 * 用于返回给前端的工作记录信息
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Data
public class WorkRecordVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 记录编号
     */
    private Integer recordId;

    /**
     * 员工编号
     */
    private Integer employeeId;

    /**
     * 员工姓名
     */
    private String employeeName;

    /**
     * 工作日期
     */
    private LocalDate workDate;

    /**
     * 是否为其他工作: 0-任务 1-其他工作
     */
    private Integer isOtherWork;

    /**
     * 其他工作内容
     */
    private String otherWorkContent;

    /**
     * 图片原始文件名
     */
    private String imageName;

    /**
     * 图片存储路径
     */
    private String imagePath;

    /**
     * 图片访问URL（完整URL，前端可直接使用）
     */
    private String imageUrl;

    /**
     * 难度: 3.0/2.0/1.0
     */
    private BigDecimal difficulty;

    /**
     * 难度显示标签（困难/中等/简单）
     */
    private String difficultyLabel;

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

    /**
     * 是否已审核: 0-未审核 1-已审核
     */
    private Integer isApproved;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}

