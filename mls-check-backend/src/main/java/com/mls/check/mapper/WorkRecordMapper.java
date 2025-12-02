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

    /**
     * 查询指定日期的日报列表（用于审核）
     *
     * @param workDate   工作日期
     * @param employeeId 员工ID（可选）
     * @param isApproved 审核状态（可选）
     * @return 日报列表
     */
    List<WorkRecord> selectDailyReports(@Param("workDate") LocalDate workDate,
                                        @Param("employeeId") Integer employeeId,
                                        @Param("isApproved") Integer isApproved);

    /**
     * 查询日期区间内的任务记录（不包括其他工作）
     *
     * @param startDate  开始日期
     * @param endDate    结束日期
     * @param employeeId 员工ID（可选）
     * @return 任务记录列表
     */
    List<WorkRecord> selectByDateRange(@Param("startDate") LocalDate startDate,
                                       @Param("endDate") LocalDate endDate,
                                       @Param("employeeId") Integer employeeId);

    /**
     * 查询日期区间内的其他工作记录
     *
     * @param startDate  开始日期
     * @param endDate    结束日期
     * @param employeeId 员工ID（可选）
     * @return 其他工作记录列表
     */
    List<WorkRecord> selectOtherWorkByDateRange(@Param("startDate") LocalDate startDate,
                                                @Param("endDate") LocalDate endDate,
                                                @Param("employeeId") Integer employeeId);
}

