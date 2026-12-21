package com.example.campusmarket.security;

import com.example.campusmarket.common.BusinessException;
import com.example.campusmarket.entity.User;
import com.example.campusmarket.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 统一鉴权拦截器：校验 JWT、确认账号未禁用，并为 /api/admin/** 做管理员角色校验。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    public AuthInterceptor(JwtUtil jwtUtil, UserRepository userRepository) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new BusinessException(401, "未登录或登录已过期，请先登录");
        }
        JwtUtil.Claims claims = jwtUtil.parse(authorization.substring(7));
        User user = userRepository.findById(claims.userId())
                .orElseThrow(() -> new BusinessException(401, "用户不存在，请重新登录"));
        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw new BusinessException(403, "账号已被管理员禁用，请联系管理员");
        }
        request.setAttribute("uid", user.getId());
        request.setAttribute("role", user.getRole());
        request.setAttribute("username", user.getUsername());
        if (request.getRequestURI().startsWith("/api/admin") && !"ADMIN".equals(user.getRole())) {
            throw new BusinessException(403, "无权限访问，仅管理员可操作");
        }
        return true;
    }
}
