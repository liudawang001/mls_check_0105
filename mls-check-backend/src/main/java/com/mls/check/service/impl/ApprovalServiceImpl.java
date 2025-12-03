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

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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

        // 收集所有员工ID，一次性批量查询（性能优化：避免N+1查询）
        Set<Integer> employeeIds = new HashSet<Integer>();
        for (WorkRecord record : records) {
            employeeIds.add(record.getEmployeeId());
        }

        // 批量查询员工信息，存入缓存Map
        Map<Integer, Employee> employeeCache = new HashMap<Integer, Employee>();
        if (!employeeIds.isEmpty()) {
            List<Employee> employees = employeeMapper.selectBatchIds(employeeIds);
            for (Employee emp : employees) {
                employeeCache.put(emp.getEmployeeId(), emp);
            }
            log.debug("批量查询员工信息，共 {} 人", employeeCache.size());
        }

        // 转换为 VO，传入员工缓存避免重复查询
        List<WorkRecordVO> voList = new ArrayList<WorkRecordVO>();
        for (WorkRecord record : records) {
            voList.add(convertToVO(record, employeeCache));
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
     * 将实体转换为VO（优化版：使用员工缓存避免重复查询）
     *
     * @param record 工作记录实体
     * @param employeeCache 员工信息缓存Map
     * @return 工作记录VO
     */
    private WorkRecordVO convertToVO(WorkRecord record, Map<Integer, Employee> employeeCache) {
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

        // 从缓存获取员工姓名（避免重复查询数据库）
        Employee employee = employeeCache.get(record.getEmployeeId());
        if (employee != null) {
            vo.setEmployeeName(employee.getName());
        }

        // 生成图片访问URL（对文件名进行URL编码，处理#等特殊字符）
        if (record.getImagePath() != null && !record.getImagePath().isEmpty()) {
            vo.setImageUrl("/api/files/image/" + encodeUrlPath(record.getImagePath()));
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

    /**
     * 对URL路径进行编码
     * 处理文件名中的特殊字符（如 #、%、空格等）
     *
     * @param path 原始路径
     * @return 编码后的路径
     */
    private String encodeUrlPath(String path) {
        if (path == null || path.isEmpty()) {
            return path;
        }
        try {
            // URL编码，然后将 + 替换回空格的编码 %20（URLEncoder会将空格编码为+）
            String encoded = URLEncoder.encode(path, StandardCharsets.UTF_8.name());
            // 将 + 替换为 %20（更标准的空格编码）
            return encoded.replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            log.warn("URL编码失败，使用原始路径: {}", path);
            return path;
        }
    }
}

