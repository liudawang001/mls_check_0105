package com.mls.check.controller;

import com.mls.check.common.Result;
import com.mls.check.dto.ApprovalDTO;
import com.mls.check.dto.WorkRecordVO;
import com.mls.check.service.ApprovalService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 审核控制器
 * 提供日报审核相关接口
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Slf4j
@RestController
@RequestMapping("/api/approval")
public class ApprovalController {

    @Autowired
    private ApprovalService approvalService;

    /**
     * 获取指定日期的日报列表（用于审核）
     * 
     * @param workDate   工作日期
     * @param employeeId 员工ID（可选）
     * @param isApproved 审核状态（可选：0-未审核，1-已审核）
     * @return 日报列表
     */
    @GetMapping("/daily-reports")
    public Result<List<WorkRecordVO>> getDailyReports(
            @RequestParam("workDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate workDate,
            @RequestParam(value = "employeeId", required = false) Integer employeeId,
            @RequestParam(value = "isApproved", required = false) Integer isApproved) {
        log.info("查询日报列表, 日期: {}, 员工ID: {}, 审核状态: {}", workDate, employeeId, isApproved);
        List<WorkRecordVO> list = approvalService.getDailyReports(workDate, employeeId, isApproved);
        return Result.success(list);
    }

    /**
     * 批量审核日报
     * 
     * @param dto 审核数据（包含记录ID数组和审核人ID）
     * @return 审核结果
     */
    @PostMapping("/approve")
    public Result<Map<String, Integer>> approve(@RequestBody ApprovalDTO dto) {
        log.info("批量审核日报, 记录数: {}, 审核人ID: {}", dto.getRecordIds().size(), dto.getApproverId());
        Map<String, Integer> result = approvalService.batchApprove(dto.getRecordIds(), dto.getApproverId());
        return Result.success("审核成功", result);
    }

    /**
     * 取消审核（撤销审核）
     * 
     * @param dto 包含记录ID数组
     * @return 操作结果
     */
    @PostMapping("/cancel")
    public Result<Void> cancelApproval(@RequestBody ApprovalDTO dto) {
        log.info("取消审核, 记录数: {}", dto.getRecordIds().size());
        approvalService.batchCancelApproval(dto.getRecordIds());
        return Result.success("取消审核成功", null);
    }
}

