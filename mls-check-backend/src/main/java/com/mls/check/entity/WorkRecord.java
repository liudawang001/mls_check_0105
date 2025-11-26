package com.mls.check.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 工作记录实体类
 * 对应数据库表: work_records
 * 包含任务和其他工作两种类型
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Data
@TableName("work_records")
public class WorkRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 记录编号（主键，自增）
     */
    @TableId(value = "record_id", type = IdType.AUTO)
    private Integer recordId;

    /**
     * 员工编号（外键）
     */
    private Integer employeeId;

    /**
     * 工作日期
     */
    private LocalDate workDate;

    /**
     * 是否为其他工作: 0-任务 1-其他工作
     */
    private Integer isOtherWork;

    /**
     * 其他工作内容（仅当 isOtherWork=1 时有值）
     */
    private String otherWorkContent;

    /**
     * 图片原始文件名（仅当 isOtherWork=0 时有值）
     */
    private String imageName;

    /**
     * 图片存储路径（仅当 isOtherWork=0 时有值）
     */
    private String imagePath;

    /**
     * 难度: 3.0/2.0/1.0（仅当 isOtherWork=0 时有值）
     */
    private BigDecimal difficulty;

    /**
     * 客户名称（仅当 isOtherWork=0 时有值）
     */
    private String customer;

    /**
     * 理单人员（仅当 isOtherWork=0 时有值）
     */
    private String orderType;

    /**
     * 花型类型（仅当 isOtherWork=0 时有值）
     */
    private String patternType;

    /**
     * 工艺: 活性/数码（仅当 isOtherWork=0 时有值）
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
     * 审核人员工编号（外键）
     */
    private Integer approvedBy;

    /**
     * 审核时间
     */
    private LocalDateTime approvedAt;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}

