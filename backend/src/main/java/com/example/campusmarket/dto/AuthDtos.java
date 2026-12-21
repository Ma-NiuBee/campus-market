package com.example.campusmarket.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/** 认证相关的请求 / 响应对象 */
public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank(message = "用户名不能为空")
            @Pattern(regexp = "^[a-zA-Z0-9_]{3,20}$", message = "用户名须为 3-20 位字母、数字或下划线")
            String username,
            @NotBlank(message = "密码不能为空")
            @Size(min = 6, max = 32, message = "密码长度须为 6-32 位")
            String password,
            @Size(max = 20, message = "昵称不能超过 20 个字符")
            String nickname,
            @Size(max = 20, message = "手机号不能超过 20 个字符")
            String phone) {
    }

    public record LoginRequest(
            @NotBlank(message = "用户名不能为空") String username,
            @NotBlank(message = "密码不能为空") String password) {
    }

    public record UserVO(Long id, String username, String nickname, String phone,
                         String role, Boolean enabled, LocalDateTime createdAt) {
    }

    public record LoginResponse(String token, UserVO user) {
    }
}
