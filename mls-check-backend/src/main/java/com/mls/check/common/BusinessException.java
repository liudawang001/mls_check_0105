package com.mls.check.common;

/**
 * 自定义业务异常类
 * 用于在业务逻辑中抛出明确的错误信息
 * 
 * @author MLS
 * @since 2025-11-26
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * 错误状态码
     */
    private Integer code;

    /**
     * 错误消息
     */
    private String message;

    /**
     * 使用状态码枚举构造异常
     * 
     * @param resultCode 状态码枚举
     */
    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
        this.message = resultCode.getMessage();
    }

    /**
     * 使用状态码枚举和自定义消息构造异常
     * 
     * @param resultCode 状态码枚举
     * @param message    自定义错误消息
     */
    public BusinessException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
        this.message = message;
    }

    /**
     * 完全自定义状态码和消息
     * 
     * @param code    状态码
     * @param message 错误消息
     */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}

