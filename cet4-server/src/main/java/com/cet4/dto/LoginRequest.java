package com.cet4.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 登录/注册请求(注册逻辑与登录共用该表单)
 */
public record LoginRequest(
        @NotBlank(message = "用户名不能为空")
        @Size(min = 2, max = 20, message = "用户名长度需在 2-20 之间")
        String username,

        @NotBlank(message = "密码不能为空")
        @Size(min = 4, max = 32, message = "密码长度需在 4-32 之间")
        String password
) {
}
