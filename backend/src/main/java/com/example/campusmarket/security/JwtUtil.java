package com.example.campusmarket.security;

import com.example.campusmarket.common.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 轻量 JWT 工具：Header/Payload.Base64Url + HMAC-SHA256 签名，不依赖第三方库。
 * 载荷字段：sub(用户ID)、username、role、iat、exp。
 */
@Component
public class JwtUtil {

    public record Claims(Long userId, String username, String role) {
    }

    private final byte[] key;
    private final long expireSeconds;

    public JwtUtil(@Value("${app.jwt.secret}") String secret,
                   @Value("${app.jwt.expire-hours:168}") long expireHours) {
        this.key = secret.getBytes(StandardCharsets.UTF_8);
        this.expireSeconds = expireHours * 3600;
    }

    public String generate(Long userId, String username, String role) {
        long now = System.currentTimeMillis() / 1000;
        String header = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
        String payload = "{\"sub\":\"" + userId + "\",\"username\":\"" + username
                + "\",\"role\":\"" + role + "\",\"iat\":" + now + ",\"exp\":" + (now + expireSeconds) + "}";
        String data = b64(header.getBytes(StandardCharsets.UTF_8)) + "." + b64(payload.getBytes(StandardCharsets.UTF_8));
        return data + "." + b64(hmac(data));
    }

    public Claims parse(String token) {
        if (token == null) {
            throw new BusinessException(401, "未登录或登录已过期，请重新登录");
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new BusinessException(401, "登录凭证格式不正确");
        }
        String data = parts[0] + "." + parts[1];
        byte[] actual;
        try {
            actual = Base64.getUrlDecoder().decode(parts[2]);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(401, "登录凭证格式不正确");
        }
        if (!MessageDigest.isEqual(actual, hmac(data))) {
            throw new BusinessException(401, "登录凭证无效，请重新登录");
        }
        String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
        long exp = extractLong(payload, "\"exp\":(\\d+)", "登录凭证无效");
        if (exp < System.currentTimeMillis() / 1000) {
            throw new BusinessException(401, "登录已过期，请重新登录");
        }
        long uid = extractLong(payload, "\"sub\":\"(\\d+)\"", "登录凭证无效");
        String username = extractString(payload, "\"username\":\"([^\"]*)\"");
        String role = extractString(payload, "\"role\":\"([A-Z]+)\"");
        return new Claims(uid, username, role);
    }

    private long extractLong(String text, String regex, String errorMessage) {
        Matcher m = Pattern.compile(regex).matcher(text);
        if (!m.find()) {
            throw new BusinessException(401, errorMessage);
        }
        return Long.parseLong(m.group(1));
    }

    private String extractString(String text, String regex) {
        Matcher m = Pattern.compile(regex).matcher(text);
        return m.find() ? m.group(1) : "";
    }

    private byte[] hmac(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key, "HmacSHA256"));
            return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalStateException("JWT 签名失败", e);
        }
    }

    private static String b64(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
