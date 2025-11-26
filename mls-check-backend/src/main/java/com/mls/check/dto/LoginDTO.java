package com.mls.check.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 登录请求 DTO
 * 用于接收前端登录表单提交的数据
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Data
public class LoginDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 登录账号
     */
    @NotBlank(message = "登录账号不能为空")
    private String loginAccount;

    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    private String password;
}

