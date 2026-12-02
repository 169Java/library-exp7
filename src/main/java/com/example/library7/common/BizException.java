package com.example.library7.common;

/**
 * 业务异常：code 直接作为 HTTP 状态码返回，由全局异常处理器统一转换为 Result 结构。
 *
 * @author 169Java
 * @date 2026-12-02
 */
public class BizException extends RuntimeException {

    private final int code;

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
