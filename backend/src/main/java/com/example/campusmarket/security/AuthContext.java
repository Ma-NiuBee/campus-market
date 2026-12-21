package com.example.campusmarket.security;

import jakarta.servlet.http.HttpServletRequest;

/** 从拦截器写入的请求属性中读取当前登录用户信息。 */
public final class AuthContext {

    private AuthContext() {
    }

    public static Long userId(HttpServletRequest request) {
        return (Long) request.getAttribute("uid");
    }

    public static String role(HttpServletRequest request) {
        return (String) request.getAttribute("role");
    }
}
