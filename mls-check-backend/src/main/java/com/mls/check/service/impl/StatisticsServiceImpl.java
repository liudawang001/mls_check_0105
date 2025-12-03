package com.mls.check.service.impl;

import com.mls.check.dto.WorkRecordVO;
import com.mls.check.dto.WorkloadStatisticsVO;
import com.mls.check.entity.Employee;
import com.mls.check.entity.WorkRecord;
import com.mls.check.mapper.EmployeeMapper;
import com.mls.check.mapper.WorkRecordMapper;
import com.mls.check.service.StatisticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 统计服务实现类
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Slf4j
@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private WorkRecordMapper workRecordMapper;

    @Autowired
    private EmployeeMapper employeeMapper;

    @Override
    public List<WorkloadStatisticsVO> getWorkloadStatistics(LocalDate startDate, LocalDate endDate, Integer employeeId) {
        // 1. 查询时间范围内的所有任务记录（不包括其他工作）
        List<WorkRecord> records = workRecordMapper.selectByDateRange(startDate, endDate, employeeId);

        // 1.1 查询时间范围内的其他工作记录
        List<WorkRecord> otherWorkRecords = workRecordMapper.selectOtherWorkByDateRange(startDate, endDate, employeeId);

        // 2. 按员工分组，同时收集所有员工ID
        Map<Integer, List<WorkRecord>> groupedByEmployee = new HashMap<Integer, List<WorkRecord>>();
        Set<Integer> employeeIds = new HashSet<Integer>();
        for (WorkRecord record : records) {
            Integer empId = record.getEmployeeId();
            employeeIds.add(empId);
            if (!groupedByEmployee.containsKey(empId)) {
                groupedByEmployee.put(empId, new ArrayList<WorkRecord>());
            }
            groupedByEmployee.get(empId).add(record);
        }

        // 2.1 按员工分组其他工作记录
        Map<Integer, List<WorkRecord>> otherWorkByEmployee = new HashMap<Integer, List<WorkRecord>>();
        for (WorkRecord record : otherWorkRecords) {
            Integer empId = record.getEmployeeId();
            employeeIds.add(empId); // 确保只有其他工作的员工也被统计
            if (!otherWorkByEmployee.containsKey(empId)) {
                otherWorkByEmployee.put(empId, new ArrayList<WorkRecord>());
            }
            otherWorkByEmployee.get(empId).add(record);
        }

        // 3. 一次性查询所有员工信息，存入缓存Map（性能优化：避免N+1查询）
        Map<Integer, Employee> employeeCache = new HashMap<Integer, Employee>();
        if (!employeeIds.isEmpty()) {
            List<Employee> employees = employeeMapper.selectBatchIds(employeeIds);
            for (Employee emp : employees) {
                employeeCache.put(emp.getEmployeeId(), emp);
            }
            log.debug("批量查询员工信息，共 {} 人", employeeCache.size());
        }

        // 4. 计算每个员工的统计数据
        List<WorkloadStatisticsVO> result = new ArrayList<WorkloadStatisticsVO>();

        for (Integer empId : employeeIds) {
            List<WorkRecord> empRecords = groupedByEmployee.get(empId);
            if (empRecords == null) {
                empRecords = new ArrayList<WorkRecord>();
            }

            // 从缓存获取员工信息（避免重复查询）
            Employee employee = employeeCache.get(empId);
            if (employee == null) {
                log.warn("未找到员工信息，employeeId: {}", empId);
                continue;
            }

            // 计算统计指标
            WorkloadStatisticsVO vo = new WorkloadStatisticsVO();
            vo.setEmployeeId(empId);
            vo.setEmployeeName(employee.getName());
            vo.setEmployeeRole(employee.getRole());

            // 总任务数
            vo.setTotalTasks(empRecords.size());

            // 按难度分类统计
            int diff1Count = 0;
            int diff2Count = 0;
            int diff3Count = 0;
            double totalWorkload = 0.0;
            Set<LocalDate> workDates = new HashSet<LocalDate>();

            for (WorkRecord record : empRecords) {
                // 收集实际工作日期
                if (record.getWorkDate() != null) {
                    workDates.add(record.getWorkDate());
                }

                BigDecimal difficulty = record.getDifficulty();
                if (difficulty != null) {
                    totalWorkload += difficulty.doubleValue();

                    if (difficulty.compareTo(new BigDecimal("1.0")) == 0) {
                        diff1Count++;
                    } else if (difficulty.compareTo(new BigDecimal("2.0")) == 0) {
                        diff2Count++;
                    } else if (difficulty.compareTo(new BigDecimal("3.0")) == 0) {
                        diff3Count++;
                    }
                }
            }

            vo.setDiff1Count(diff1Count);
            vo.setDiff2Count(diff2Count);
            vo.setDiff3Count(diff3Count);
            vo.setTotalWorkload(totalWorkload);

            // 日均工作量：总工作量 ÷ 实际工作天数
            int actualWorkDays = workDates.size();
            if (actualWorkDays > 0) {
                vo.setAvgWorkloadPerDay(totalWorkload / actualWorkDays);
            } else {
                vo.setAvgWorkloadPerDay(0.0);
            }

            // 拼接其他工作内容
            List<WorkRecord> empOtherWorks = otherWorkByEmployee.get(empId);
            if (empOtherWorks != null && !empOtherWorks.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < empOtherWorks.size(); i++) {
                    WorkRecord otherWork = empOtherWorks.get(i);
                    if (otherWork.getOtherWorkContent() != null && !otherWork.getOtherWorkContent().isEmpty()) {
                        if (sb.length() > 0) {
                            sb.append("\n");
                        }
                        // 格式：日期 + 内容
                        sb.append(otherWork.getWorkDate()).append(": ").append(otherWork.getOtherWorkContent());
                    }
                }
                vo.setOtherWorkContents(sb.toString());
            }

            // 详细记录列表（转换为 VO，传入员工缓存避免重复查询）
            List<WorkRecordVO> detailVOs = new ArrayList<WorkRecordVO>();
            for (WorkRecord record : empRecords) {
                detailVOs.add(convertToVO(record, employeeCache));
            }
            vo.setDetails(detailVOs);

            result.add(vo);
        }

        return result;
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

