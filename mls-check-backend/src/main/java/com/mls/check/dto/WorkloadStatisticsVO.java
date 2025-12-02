package com.mls.check.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 工作量统计 VO
 * 用于返回给前端的统计数据
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Data
public class WorkloadStatisticsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 员工ID
     */
    private Integer employeeId;

    /**
     * 员工姓名
     */
    private String employeeName;

    /**
     * 员工角色
     */
    private String employeeRole;

    /**
     * 总任务数
     */
    private Integer totalTasks;

    /**
     * 难度1.0的任务数
     */
    private Integer diff1Count;

    /**
     * 难度2.0的任务数
     */
    private Integer diff2Count;

    /**
     * 难度3.0的任务数
     */
    private Integer diff3Count;

    /**
     * 总工作量
     */
    private Double totalWorkload;

    /**
     * 日均工作量
     */
    private Double avgWorkloadPerDay;

    /**
     * 其他工作内容列表（多条用换行分隔）
     */
    private String otherWorkContents;

    /**
     * 详细记录列表
     */
    private List<WorkRecordVO> details;
}

