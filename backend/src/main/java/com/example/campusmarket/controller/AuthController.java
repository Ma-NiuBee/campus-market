package com.example.campusmarket.controller;

import com.example.campusmarket.common.ApiResponse;
import com.example.campusmarket.dto.AuthDtos.LoginRequest;
import com.example.campusmarket.dto.AuthDtos.LoginResponse;
import com.example.campusmarket.dto.AuthDtos.RegisterRequest;
import com.example.campusmarket.dto.AuthDtos.UserVO;
import com.example.campusmarket.security.AuthContext;
import com.example.campusmarket.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ApiResponse<UserVO> register(@Valid @RequestBody RegisterRequest req) {
        return ApiResponse.ok("注册成功", authService.register(req));
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        return ApiResponse.ok("登录成功", authService.login(req));
    }

    @GetMapping("/me")
    public ApiResponse<UserVO> me(HttpServletRequest request) {
        return ApiResponse.ok(authService.me(AuthContext.userId(request)));
    }
}
