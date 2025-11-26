package com.mls.check.controller;

import com.mls.check.common.Result;
import com.mls.check.dto.WorkloadStatisticsVO;
import com.mls.check.service.StatisticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 统计控制器
 * 提供工作量统计相关接口
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Slf4j
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    /**
     * 获取工作量统计（按日期区间）
     * 
     * @param startDate  开始日期
     * @param endDate    结束日期
     * @param employeeId 员工ID（可选）
     * @return 统计数据列表
     */
    @GetMapping("/workload")
    public Result<List<WorkloadStatisticsVO>> getWorkloadStatistics(
            @RequestParam("startDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(value = "employeeId", required = false) Integer employeeId) {
        log.info("查询工作量统计, 开始日期: {}, 结束日期: {}, 员工ID: {}", startDate, endDate, employeeId);
        List<WorkloadStatisticsVO> list = statisticsService.getWorkloadStatistics(startDate, endDate, employeeId);
        return Result.success(list);
    }

    /**
     * 获取当日工作量统计
     * 
     * @return 当日统计数据列表
     */
    @GetMapping("/today")
    public Result<List<WorkloadStatisticsVO>> getTodayStatistics() {
        log.info("查询当日工作量统计");
        LocalDate today = LocalDate.now();
        List<WorkloadStatisticsVO> list = statisticsService.getWorkloadStatistics(today, today, null);
        return Result.success(list);
    }
}

