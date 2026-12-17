package com.roma1453.ineawamasysforpaaus.common.exception;

import com.roma1453.ineawamasysforpaaus.common.result.ResultCode;
import lombok.Getter;

/**
 * 自定义业务异常。
 * 业务逻辑处理过程中遇到可预期的业务错误时抛出，
 * 由全局异常处理器统一转换为标准响应。
 */
@Getter
public class CustomException extends RuntimeException {

    /** 业务状态码 */
    private final int code;
    private static final long serialVersionUID = 1L;

    /**
     * 直接使用 ResultCode 构造
     */
    public CustomException(ResultCode resultCode) {
        super(resultCode.getMsg());
        this.code = resultCode.getCode();
    }

    /**
     * 自定义提示信息（使用 ResultCode 的状态码）
     */
    public CustomException(ResultCode resultCode, String msg) {
        super(msg == null ? resultCode.getMsg() : msg);
        this.code = resultCode.getCode();
    }

    /**
     * 完全自定义 code + msg
     */
    public CustomException(int code, String msg) {
        super(msg);
        this.code = code;
    }
}
