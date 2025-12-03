package com.mls.check.service.impl;

import com.mls.check.common.BusinessException;
import com.mls.check.common.ResultCode;
import com.mls.check.dto.WorkRecordDTO;
import com.mls.check.dto.WorkRecordVO;
import com.mls.check.entity.Employee;
import com.mls.check.entity.WorkRecord;
import com.mls.check.mapper.EmployeeMapper;
import com.mls.check.mapper.WorkRecordMapper;
import com.mls.check.service.FeatureExtractionService;
import com.mls.check.service.FileService;
import com.mls.check.service.WorkRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 工作记录服务实现类
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Slf4j
@Service
public class WorkRecordServiceImpl implements WorkRecordService {

    @Autowired
    private WorkRecordMapper workRecordMapper;

    @Autowired
    private EmployeeMapper employeeMapper;

    @Autowired
    private FileService fileService;

    @Autowired
    private FeatureExtractionService featureExtractionService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    public List<WorkRecordVO> getByEmployeeIdAndDate(Integer employeeId, LocalDate workDate) {
        List<WorkRecord> records = workRecordMapper.selectByEmployeeIdAndDate(employeeId, workDate);
        return convertToVOList(records);
    }

    @Override
    public List<WorkRecordVO> getTodayRecords(Integer employeeId) {
        return getByEmployeeIdAndDate(employeeId, LocalDate.now());
    }

    @Override
    public WorkRecordVO getById(Integer recordId) {
        WorkRecord record = workRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "工作记录不存在");
        }
        return convertToVO(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer create(Integer employeeId, WorkRecordDTO dto, MultipartFile imageFile) {
        log.info("新增工作记录, 员工ID: {}, 是否其他任务: {}", employeeId, dto.getIsOtherWork());

        WorkRecord record = new WorkRecord();
        record.setEmployeeId(employeeId);
        
        // 解析工作日期
        if (dto.getWorkDate() != null && !dto.getWorkDate().isEmpty()) {
            record.setWorkDate(LocalDate.parse(dto.getWorkDate(), DATE_FORMATTER));
        } else {
            record.setWorkDate(LocalDate.now());
        }

        // 判断是否为其他任务
        Integer isOtherWork = dto.getIsOtherWork();
        if (isOtherWork == null) {
            // 如果有其他任务内容，则标记为其他任务
            isOtherWork = (dto.getOtherWorkContent() != null && !dto.getOtherWorkContent().isEmpty()) ? 1 : 0;
        }
        record.setIsOtherWork(isOtherWork);

        if (isOtherWork == 1) {
            // 其他任务：只需要保存内容
            record.setOtherWorkContent(dto.getOtherWorkContent());
        } else {
            // 普通任务：需要上传图片和填写详细信息
            if (imageFile != null && !imageFile.isEmpty()) {
                String imagePath = fileService.uploadImage(imageFile);
                String imageName = fileService.getOriginalFilename(imageFile);
                record.setImagePath(imagePath);
                record.setImageName(imageName);
            }
            record.setDifficulty(dto.getDifficulty());
            record.setCustomer(dto.getCustomer());
            record.setOrderType(dto.getOrderType());
            record.setPatternType(dto.getPatternType());
            record.setProcessType(dto.getProcessType());
        }

        record.setRemark(dto.getRemark());
        record.setIsApproved(0);

        workRecordMapper.insert(record);
        log.info("工作记录创建成功, ID: {}", record.getRecordId());

        // 异步提取图片特征（仅普通任务且有图片时）
        if (isOtherWork == 0 && record.getImagePath() != null) {
            try {
                log.info("触发异步图片特征提取: {}", record.getImageName());
                featureExtractionService.extractAndSaveFeaturesAsync(
                        record.getImagePath(),
                        record.getImageName()
                );
            } catch (Exception e) {
                // 特征提取失败不影响任务创建
                log.error("触发特征提取失败（不影响任务创建）: {}", e.getMessage());
            }
        }

        return record.getRecordId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean update(Integer recordId, WorkRecordDTO dto, MultipartFile imageFile) {
        log.info("修改工作记录, ID: {}", recordId);

        WorkRecord existingRecord = workRecordMapper.selectById(recordId);
        if (existingRecord == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "工作记录不存在");
        }

        // 检查审核状态：已审核的记录不允许修改
        if (existingRecord.getIsApproved() != null && existingRecord.getIsApproved() == 1) {
            throw new BusinessException(ResultCode.OPERATION_FAILED, "已审核的记录不允许修改");
        }

        // 保存旧图片名称，用于后续删除特征数据
        String oldImageName = existingRecord.getImageName();
        String newImageName = null;
        String newImagePath = null;

        // 如果上传了新图片，先删除旧图片
        if (imageFile != null && !imageFile.isEmpty()) {
            if (existingRecord.getImagePath() != null) {
                fileService.deleteImage(existingRecord.getImagePath());
            }
            newImagePath = fileService.uploadImage(imageFile);
            newImageName = fileService.getOriginalFilename(imageFile);
            existingRecord.setImagePath(newImagePath);
            existingRecord.setImageName(newImageName);
        }

        // 更新工作日期
        if (dto.getWorkDate() != null && !dto.getWorkDate().isEmpty()) {
            existingRecord.setWorkDate(LocalDate.parse(dto.getWorkDate(), DATE_FORMATTER));
        }

        // 更新其他字段
        if (dto.getDifficulty() != null) {
            existingRecord.setDifficulty(dto.getDifficulty());
        }
        if (dto.getCustomer() != null) {
            existingRecord.setCustomer(dto.getCustomer());
        }
        if (dto.getOrderType() != null) {
            existingRecord.setOrderType(dto.getOrderType());
        }
        if (dto.getPatternType() != null) {
            existingRecord.setPatternType(dto.getPatternType());
        }
        if (dto.getProcessType() != null) {
            existingRecord.setProcessType(dto.getProcessType());
        }
        if (dto.getRemark() != null) {
            existingRecord.setRemark(dto.getRemark());
        }
        if (dto.getOtherWorkContent() != null) {
            existingRecord.setOtherWorkContent(dto.getOtherWorkContent());
        }

        int rows = workRecordMapper.updateById(existingRecord);

        // 如果更换了图片且是普通任务，处理特征数据
        if (newImageName != null && existingRecord.getIsOtherWork() == 0) {
            try {
                // 删除旧图片的特征数据
                if (oldImageName != null) {
                    log.info("删除旧图片特征数据: {}", oldImageName);
                    featureExtractionService.deleteFeatures(oldImageName);
                }
                // 异步提取新图片的特征
                log.info("触发新图片特征提取: {}", newImageName);
                featureExtractionService.extractAndSaveFeaturesAsync(newImagePath, newImageName);
            } catch (Exception e) {
                // 特征处理失败不影响任务修改
                log.error("特征数据处理失败（不影响任务修改）: {}", e.getMessage());
            }
        }

        return rows > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean delete(Integer recordId) {
        log.info("删除工作记录, ID: {}", recordId);

        WorkRecord record = workRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND, "工作记录不存在");
        }

        // 已审核的记录也允许删除（主管有权限删除已审核的任务）

        // 保存图片名称，用于后续删除特征数据
        String imageName = record.getImageName();
        Integer isOtherWork = record.getIsOtherWork();

        // 删除关联的图片文件
        if (record.getImagePath() != null) {
            fileService.deleteImage(record.getImagePath());
        }

        int rows = workRecordMapper.deleteById(recordId);

        // 删除图片的特征数据（仅普通任务且有图片）
        if (rows > 0 && isOtherWork == 0 && imageName != null) {
            try {
                log.info("删除图片特征数据: {}", imageName);
                featureExtractionService.deleteFeatures(imageName);
            } catch (Exception e) {
                // 特征删除失败不影响任务删除
                log.error("删除特征数据失败（不影响任务删除）: {}", e.getMessage());
            }
        }

        return rows > 0;
    }

    /**
     * 将实体列表转换为VO列表
     * 性能优化：批量查询员工信息，避免 N+1 查询问题
     *
     * @param records 实体列表
     * @return VO列表
     */
    private List<WorkRecordVO> convertToVOList(List<WorkRecord> records) {
        if (records == null || records.isEmpty()) {
            return new ArrayList<>();
        }

        // 1. 收集所有员工ID（去重）
        Set<Integer> employeeIds = new HashSet<>();
        for (WorkRecord record : records) {
            if (record.getEmployeeId() != null) {
                employeeIds.add(record.getEmployeeId());
            }
        }

        // 2. 一次性批量查询所有员工信息（性能优化：避免 N+1 查询）
        Map<Integer, Employee> employeeCache = new HashMap<>();
        if (!employeeIds.isEmpty()) {
            List<Employee> employees = employeeMapper.selectBatchIds(employeeIds);
            for (Employee emp : employees) {
                employeeCache.put(emp.getEmployeeId(), emp);
            }
            log.debug("批量查询员工信息，共 {} 人", employeeCache.size());
        }

        // 3. 转换为 VO 列表，使用缓存的员工信息
        List<WorkRecordVO> voList = new ArrayList<>();
        for (WorkRecord record : records) {
            voList.add(convertToVO(record, employeeCache));
        }
        return voList;
    }

    /**
     * 将实体转换为VO（带员工缓存，用于批量转换）
     *
     * @param record 工作记录实体
     * @param employeeCache 员工信息缓存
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

        // 从缓存获取员工姓名（性能优化：无需再次查询数据库）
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
     * 将实体转换为VO（单条记录查询，用于 getById 等场景）
     *
     * @param record 工作记录实体
     * @return 工作记录VO
     */
    private WorkRecordVO convertToVO(WorkRecord record) {
        // 单条记录时，直接查询员工信息
        Map<Integer, Employee> cache = new HashMap<>();
        if (record.getEmployeeId() != null) {
            Employee employee = employeeMapper.selectById(record.getEmployeeId());
            if (employee != null) {
                cache.put(employee.getEmployeeId(), employee);
            }
        }
        return convertToVO(record, cache);
    }

    /**
     * 根据难度值获取显示标签
     *
     * @param difficulty 难度值
     * @return 难度标签
     */
    private String getDifficultyLabel(BigDecimal difficulty) {
        if (difficulty == null) {
            return "";
        }
        double value = difficulty.doubleValue();
        if (value >= 3.0) {
            return "困难";
        } else if (value >= 2.0) {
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

