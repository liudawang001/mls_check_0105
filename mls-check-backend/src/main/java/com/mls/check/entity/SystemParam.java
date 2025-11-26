package com.mls.check.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 系统参数实体类
 * 对应数据库表: system_params
 * 用于存储下拉框等配置项
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Data
@TableName("system_params")
public class SystemParam implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 参数编号（主键，自增）
     */
    @TableId(value = "param_id", type = IdType.AUTO)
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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}

