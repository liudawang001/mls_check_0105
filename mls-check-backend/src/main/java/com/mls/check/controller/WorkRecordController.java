package com.mls.check.controller;

import com.mls.check.common.Result;
import com.mls.check.dto.WorkRecordDTO;
import com.mls.check.dto.WorkRecordVO;
import com.mls.check.service.WorkRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

/**
 * 工作记录控制器
 * 提供工作记录的增删改查接口
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Slf4j
@RestController
@RequestMapping("/api/work-records")
public class WorkRecordController {

    @Autowired
    private WorkRecordService workRecordService;

    /**
     * 获取工作记录列表
     * 
     * @param employeeId 员工ID
     * @param workDate   工作日期（格式: yyyy-MM-dd）
     * @return 工作记录列表
     */
    @GetMapping("/list")
    public Result<List<WorkRecordVO>> getList(
            @RequestParam("employeeId") Integer employeeId,
            @RequestParam("workDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate workDate) {
        log.info("查询工作记录, 员工ID: {}, 日期: {}", employeeId, workDate);
        List<WorkRecordVO> list = workRecordService.getByEmployeeIdAndDate(employeeId, workDate);
        return Result.success(list);
    }

    /**
     * 获取当天的工作记录
     * 
     * @param employeeId 员工ID
     * @return 当天的工作记录列表
     */
    @GetMapping("/today")
    public Result<List<WorkRecordVO>> getTodayRecords(@RequestParam("employeeId") Integer employeeId) {
        log.info("查询当天工作记录, 员工ID: {}", employeeId);
        List<WorkRecordVO> list = workRecordService.getTodayRecords(employeeId);
        return Result.success(list);
    }

    /**
     * 获取工作记录详情
     * 
     * @param id 记录ID
     * @return 工作记录详情
     */
    @GetMapping("/{id}")
    public Result<WorkRecordVO> getById(@PathVariable("id") Integer id) {
        log.info("查询工作记录详情, ID: {}", id);
        WorkRecordVO vo = workRecordService.getById(id);
        return Result.success(vo);
    }

    /**
     * 新增工作记录
     * 支持同时上传图片
     * 
     * @param employeeId 员工ID
     * @param dto        工作记录数据
     * @param imageFile  图片文件（可选）
     * @return 新增的记录ID
     */
    @PostMapping("")
    public Result<Integer> create(
            @RequestParam("employeeId") Integer employeeId,
            @ModelAttribute WorkRecordDTO dto,
            @RequestParam(value = "image", required = false) MultipartFile imageFile) {
        log.info("新增工作记录, 员工ID: {}", employeeId);
        Integer recordId = workRecordService.create(employeeId, dto, imageFile);
        return Result.success("新增成功", recordId);
    }

    /**
     * 修改工作记录
     * 
     * @param id        记录ID
     * @param dto       工作记录数据
     * @param imageFile 新的图片文件（可选）
     * @return 操作结果
     */
    @PutMapping("/{id}")
    public Result<Void> update(
            @PathVariable("id") Integer id,
            @ModelAttribute WorkRecordDTO dto,
            @RequestParam(value = "image", required = false) MultipartFile imageFile) {
        log.info("修改工作记录, ID: {}", id);
        workRecordService.update(id, dto, imageFile);
        return Result.success("修改成功", null);
    }

    /**
     * 删除工作记录
     * 
     * @param id 记录ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable("id") Integer id) {
        log.info("删除工作记录, ID: {}", id);
        workRecordService.delete(id);
        return Result.success("删除成功", null);
    }
}

