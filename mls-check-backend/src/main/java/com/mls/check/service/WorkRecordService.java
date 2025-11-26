package com.mls.check.service;

import com.mls.check.dto.WorkRecordDTO;
import com.mls.check.dto.WorkRecordVO;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

/**
 * 工作记录服务接口
 * 提供工作记录的增删改查功能
 * 
 * @author MLS
 * @since 2025-11-26
 */
public interface WorkRecordService {

    /**
     * 根据员工ID和日期查询工作记录列表
     * 
     * @param employeeId 员工ID
     * @param workDate   工作日期
     * @return 工作记录列表
     */
    List<WorkRecordVO> getByEmployeeIdAndDate(Integer employeeId, LocalDate workDate);

    /**
     * 获取当天的工作记录
     * 
     * @param employeeId 员工ID
     * @return 当天的工作记录列表
     */
    List<WorkRecordVO> getTodayRecords(Integer employeeId);

    /**
     * 根据记录ID查询详情
     * 
     * @param recordId 记录ID
     * @return 工作记录详情
     */
    WorkRecordVO getById(Integer recordId);

    /**
     * 新增工作记录（带图片上传）
     * 
     * @param employeeId 员工ID
     * @param dto        工作记录数据
     * @param imageFile  图片文件（可为空，如果是其他任务）
     * @return 新增的记录ID
     */
    Integer create(Integer employeeId, WorkRecordDTO dto, MultipartFile imageFile);

    /**
     * 修改工作记录
     * 
     * @param recordId  记录ID
     * @param dto       工作记录数据
     * @param imageFile 新的图片文件（可为空表示不修改图片）
     * @return 是否修改成功
     */
    boolean update(Integer recordId, WorkRecordDTO dto, MultipartFile imageFile);

    /**
     * 删除工作记录
     * 
     * @param recordId 记录ID
     * @return 是否删除成功
     */
    boolean delete(Integer recordId);
}

