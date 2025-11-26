package com.mls.check.common;

/**
 * 统一响应状态码枚举
 * 定义系统中使用的所有响应状态码和对应的消息
 * 
 * @author MLS
 * @since 2025-11-26
 */
public enum ResultCode {

    // ============================================
    // 成功状态码
    // ============================================
    SUCCESS(200, "操作成功"),

    // ============================================
    // 客户端错误状态码 (4xx)
    // ============================================
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),

    // ============================================
    // 业务错误状态码 (5xx)
    // ============================================
    INTERNAL_ERROR(500, "服务器内部错误"),
    
    // 认证相关
    LOGIN_FAILED(1001, "用户名或密码错误"),
    ACCOUNT_DISABLED(1002, "账号已被禁用"),
    
    // 文件上传相关
    FILE_UPLOAD_ERROR(2001, "文件上传失败"),
    FILE_TYPE_ERROR(2002, "文件类型不支持"),
    FILE_SIZE_ERROR(2003, "文件大小超出限制"),
    FILE_NOT_FOUND(2004, "文件不存在"),
    
    // 数据相关
    DATA_NOT_FOUND(3001, "数据不存在"),
    DATA_ALREADY_EXISTS(3002, "数据已存在"),
    DATA_SAVE_ERROR(3003, "数据保存失败"),

    // 操作相关
    OPERATION_FAILED(4001, "操作失败");

    /**
     * 状态码
     */
    private final Integer code;

    /**
     * 状态消息
     */
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}

