package com.mls.check.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mls.check.entity.WorkRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

/**
 * 工作记录 Mapper 接口
 * 继承 MyBatis Plus 的 BaseMapper，自动获得基础 CRUD 方法
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Mapper
public interface WorkRecordMapper extends BaseMapper<WorkRecord> {

    /**
     * 根据员工ID和工作日期查询工作记录列表
     * 
     * @param employeeId 员工ID
     * @param workDate   工作日期
     * @return 工作记录列表
     */
    @Select("SELECT * FROM work_records WHERE employee_id = #{employeeId} AND work_date = #{workDate} ORDER BY created_at DESC")
    List<WorkRecord> selectByEmployeeIdAndDate(@Param("employeeId") Integer employeeId, 
                                                @Param("workDate") LocalDate workDate);

    /**
     * 根据工作日期查询所有工作记录
     * 
     * @param workDate 工作日期
     * @return 工作记录列表
     */
    @Select("SELECT * FROM work_records WHERE work_date = #{workDate} ORDER BY created_at DESC")
    List<WorkRecord> selectByDate(@Param("workDate") LocalDate workDate);

    /**
     * 根据员工ID查询工作记录列表
     * 
     * @param employeeId 员工ID
     * @return 工作记录列表
     */
    @Select("SELECT * FROM work_records WHERE employee_id = #{employeeId} ORDER BY work_date DESC, created_at DESC")
    List<WorkRecord> selectByEmployeeId(@Param("employeeId") Integer employeeId);
}

