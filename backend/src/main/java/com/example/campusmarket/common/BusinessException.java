package com.example.campusmarket.common;

/** 业务异常：携带 HTTP 状态码与中文提示，由全局异常处理器转换为统一响应。 */
public class BusinessException extends RuntimeException {

    private final int status;

    public BusinessException(int status, String message) {
        super(message);
        this.status = status;
    }

    public BusinessException(String message) {
        this(400, message);
    }

    public int getStatus() {
        return status;
    }
}
