package com.mls.check.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 审核请求 DTO
 * 用于接收前端提交的审核数据
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Data
public class ApprovalDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 记录ID列表
     */
    private List<Integer> recordIds;

    /**
     * 审核人ID
     */
    private Integer approverId;
}

