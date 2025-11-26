package com.mls.check.service.impl;

import com.mls.check.dto.WorkRecordVO;
import com.mls.check.entity.Employee;
import com.mls.check.entity.WorkRecord;
import com.mls.check.mapper.EmployeeMapper;
import com.mls.check.mapper.WorkRecordMapper;
import com.mls.check.service.ApprovalService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 审核服务实现类
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Slf4j
@Service
public class ApprovalServiceImpl implements ApprovalService {

    @Autowired
    private WorkRecordMapper workRecordMapper;

    @Autowired
    private EmployeeMapper employeeMapper;

    @Override
    public List<WorkRecordVO> getDailyReports(LocalDate workDate, Integer employeeId, Integer isApproved) {
        // 调用 Mapper 查询
        List<WorkRecord> records = workRecordMapper.selectDailyReports(workDate, employeeId, isApproved);
        
        // 转换为 VO
        List<WorkRecordVO> voList = new ArrayList<WorkRecordVO>();
        for (WorkRecord record : records) {
            voList.add(convertToVO(record));
        }
        return voList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Integer> batchApprove(List<Integer> recordIds, Integer approverId) {
        int successCount = 0;
        int failedCount = 0;

        for (Integer recordId : recordIds) {
            try {
                WorkRecord record = workRecordMapper.selectById(recordId);
                if (record == null) {
                    log.warn("记录不存在, ID: {}", recordId);
                    failedCount++;
                    continue;
                }

                // 如果已审核，跳过
                if (record.getIsApproved() == 1) {
                    log.warn("记录已审核, ID: {}", recordId);
                    failedCount++;
                    continue;
                }

                // 更新审核状态
                record.setIsApproved(1);
                record.setApprovedBy(approverId);
                record.setApprovedAt(LocalDateTime.now());
                
                int rows = workRecordMapper.updateById(record);
                if (rows > 0) {
                    successCount++;
                } else {
                    failedCount++;
                }
            } catch (Exception e) {
                log.error("审核失败, ID: {}, 错误: {}", recordId, e.getMessage());
                failedCount++;
            }
        }

        Map<String, Integer> result = new HashMap<String, Integer>();
        result.put("successCount", successCount);
        result.put("failedCount", failedCount);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchCancelApproval(List<Integer> recordIds) {
        for (Integer recordId : recordIds) {
            WorkRecord record = workRecordMapper.selectById(recordId);
            if (record == null) {
                continue;
            }

            // 取消审核
            record.setIsApproved(0);
            record.setApprovedBy(null);
            record.setApprovedAt(null);
            workRecordMapper.updateById(record);
        }
        return true;
    }

    /**
     * 将实体转换为VO
     *
     * @param record 工作记录实体
     * @return 工作记录VO
     */
    private WorkRecordVO convertToVO(WorkRecord record) {
        WorkRecordVO vo = new WorkRecordVO();
        vo.setRecordId(record.getRecordId());
        vo.setEmployeeId(record.getEmployeeId());
        vo.setWorkDate(record.getWorkDate());
        vo.setIsOtherWork(record.getIsOtherWork());
        vo.setOtherWorkContent(record.getOtherWorkContent());
        vo.setImageName(record.getImageName());
        vo.setImagePath(record.getImagePath());
        vo.setDifficulty(record.getDifficulty());
        vo.setCustomer(record.getCustomer());
        vo.setOrderType(record.getOrderType());
        vo.setPatternType(record.getPatternType());
        vo.setProcessType(record.getProcessType());
        vo.setRemark(record.getRemark());
        vo.setIsApproved(record.getIsApproved());
        vo.setCreatedAt(record.getCreatedAt());
        vo.setUpdatedAt(record.getUpdatedAt());

        // 获取员工姓名
        Employee employee = employeeMapper.selectById(record.getEmployeeId());
        if (employee != null) {
            vo.setEmployeeName(employee.getName());
        }

        // 生成图片访问URL
        if (record.getImagePath() != null && !record.getImagePath().isEmpty()) {
            vo.setImageUrl("/api/files/image/" + record.getImagePath());
        }

        // 设置难度标签
        if (record.getDifficulty() != null) {
            vo.setDifficultyLabel(getDifficultyLabel(record.getDifficulty()));
        }

        return vo;
    }

    /**
     * 获取难度标签
     *
     * @param difficulty 难度值
     * @return 难度标签
     */
    private String getDifficultyLabel(BigDecimal difficulty) {
        if (difficulty == null) {
            return "";
        }
        int value = difficulty.intValue();
        if (value == 3) {
            return "困难";
        } else if (value == 2) {
            return "中等";
        } else {
            return "简单";
        }
    }
}

