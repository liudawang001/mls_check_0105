package com.mls.check.service;

import com.mls.check.dto.WorkloadStatisticsVO;

import java.time.LocalDate;
import java.util.List;

/**
 * 统计服务接口
 * 提供工作量统计相关功能
 * 
 * @author MLS
 * @since 2025-11-26
 */
public interface StatisticsService {

    /**
     * 获取工作量统计
     * 
     * @param startDate  开始日期
     * @param endDate    结束日期
     * @param employeeId 员工ID（可选）
     * @return 统计数据列表
     */
    List<WorkloadStatisticsVO> getWorkloadStatistics(LocalDate startDate, LocalDate endDate, Integer employeeId);
}

