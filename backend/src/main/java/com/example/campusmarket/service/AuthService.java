package com.example.campusmarket.service;

import com.example.campusmarket.common.BusinessException;
import com.example.campusmarket.dto.AuthDtos.LoginRequest;
import com.example.campusmarket.dto.AuthDtos.LoginResponse;
import com.example.campusmarket.dto.AuthDtos.RegisterRequest;
import com.example.campusmarket.dto.AuthDtos.UserVO;
import com.example.campusmarket.entity.User;
import com.example.campusmarket.repository.UserRepository;
import com.example.campusmarket.security.JwtUtil;
import com.example.campusmarket.security.PasswordUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public UserVO register(RegisterRequest req) {
        String username = req.username().trim();
        if (userRepository.existsByUsername(username)) {
            throw new BusinessException(409, "用户名已被注册，请更换一个");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(PasswordUtil.encode(req.password()));
        String nickname = req.nickname() == null ? "" : req.nickname().trim();
        user.setNickname(nickname.isEmpty() ? username : nickname);
        user.setPhone(req.phone() == null ? null : req.phone().trim());
        user.setRole("USER");
        user.setEnabled(true);
        return toVO(userRepository.save(user));
    }

    public LoginResponse login(LoginRequest req) {
        User user = userRepository.findByUsername(req.username().trim())
                .orElseThrow(() -> new BusinessException(401, "用户名或密码错误"));
        if (!PasswordUtil.matches(req.password(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw new BusinessException(403, "账号已被管理员禁用，请联系管理员");
        }
        String token = jwtUtil.generate(user.getId(), user.getUsername(), user.getRole());
        return new LoginResponse(token, toVO(user));
    }

    public UserVO me(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));
        return toVO(user);
    }

    public static UserVO toVO(User user) {
        return new UserVO(user.getId(), user.getUsername(), user.getNickname(), user.getPhone(),
                user.getRole(), user.getEnabled(), user.getCreatedAt());
    }
}
