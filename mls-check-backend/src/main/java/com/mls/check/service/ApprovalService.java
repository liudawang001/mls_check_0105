package com.mls.check.service;

import com.mls.check.dto.WorkRecordVO;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 审核服务接口
 * 提供日报审核相关功能
 * 
 * @author MLS
 * @since 2025-11-26
 */
public interface ApprovalService {

    /**
     * 获取指定日期的日报列表
     * 
     * @param workDate   工作日期
     * @param employeeId 员工ID（可选）
     * @param isApproved 审核状态（可选）
     * @return 日报列表
     */
    List<WorkRecordVO> getDailyReports(LocalDate workDate, Integer employeeId, Integer isApproved);

    /**
     * 批量审核日报
     * 
     * @param recordIds  记录ID列表
     * @param approverId 审核人ID
     * @return 审核结果（成功数、失败数）
     */
    Map<String, Integer> batchApprove(List<Integer> recordIds, Integer approverId);

    /**
     * 批量取消审核
     * 
     * @param recordIds 记录ID列表
     * @return 是否成功
     */
    boolean batchCancelApproval(List<Integer> recordIds);
}

