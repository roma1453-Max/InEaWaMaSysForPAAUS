package com.roma1453.ineawamasysforpaaus.common.exception;

import com.roma1453.ineawamasysforpaaus.common.result.Result;
import com.roma1453.ineawamasysforpaaus.common.result.ResultCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * 统一处理各类异常，正确设置 HTTP 状态码，记录可追踪日志
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /* ============================================================
     * 1. 自定义业务异常（根据业务码映射 HTTP 状态码）
     * ============================================================ */
    @ExceptionHandler(CustomException.class)
    public ResponseEntity<Result<Void>> handleCustomException(CustomException e,
                                                              HttpServletRequest request) {
        HttpStatus httpStatus = resolveHttpStatus(e.getCode());
        log.warn("业务异常 | 路径: {} | code: {} | msg: {}",
                request.getRequestURI(), e.getCode(), e.getMessage());
        return ResponseEntity.status(httpStatus)
                .body(Result.fail(e.getCode(), e.getMessage()));
    }

    /**
     * 业务状态码 -> HTTP 状态码 映射
     */
    private HttpStatus resolveHttpStatus(int code) {
        return switch (code) {
            case 400 -> HttpStatus.BAD_REQUEST;
            case 401, 2004, 2005 -> HttpStatus.UNAUTHORIZED;     // 未登录 / Token 无效 / 过期
            case 403 -> HttpStatus.FORBIDDEN;                    // 无权限
            case 404, 1002, 3001, 4001, 4002, 5001, 6001, 6003 -> HttpStatus.NOT_FOUND; // 数据不存在
            case 409, 1003, 3002, 5003 -> HttpStatus.CONFLICT;   // 数据冲突/重复
            case 405 -> HttpStatus.METHOD_NOT_ALLOWED;
            case 500 -> HttpStatus.INTERNAL_SERVER_ERROR;
            default -> {
                // 业务码按规则兜底：1000-1999 参数/通用，2000 鉴权，3000-6000 资源相关
                if (code >= 1000 && code < 2000) yield HttpStatus.BAD_REQUEST;
                if (code >= 2000 && code < 3000) yield HttpStatus.UNAUTHORIZED;
                if (code >= 3000 && code < 4000) yield HttpStatus.NOT_FOUND;
                yield HttpStatus.BAD_REQUEST;
            }
        };
    }

    /* ============================================================
     * 2. 请求体格式错误 / JSON 解析失败
     * ============================================================ */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Result<Void>> handleMessageNotReadable(HttpMessageNotReadableException e,
                                                                 HttpServletRequest request) {
        log.warn("请求体格式错误 | 路径: {} | msg: {}", request.getRequestURI(), e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Result.fail(ResultCode.BAD_REQUEST, "请求体格式错误，请检查 JSON 内容"));
    }

    /* ============================================================
     * 3. 参数校验失败（@RequestBody @Valid）
     * ============================================================ */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Void>> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
                                                                     HttpServletRequest request) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(this::buildFieldErrorMsg)
                .collect(Collectors.joining("; "));
        msg = fallbackMsg(msg);
        log.warn("参数校验失败 | 路径: {} | msg: {}", request.getRequestURI(), msg);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Result.fail(ResultCode.PARAM_VALIDATE_FAILED, msg));
    }

    /* ============================================================
     * 4. 表单/Query 参数绑定校验失败
     * ============================================================ */
    @ExceptionHandler(BindException.class)
    public ResponseEntity<Result<Void>> handleBindException(BindException e,
                                                            HttpServletRequest request) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(this::buildFieldErrorMsg)
                .collect(Collectors.joining("; "));
        msg = fallbackMsg(msg);
        log.warn("参数绑定失败 | 路径: {} | msg: {}", request.getRequestURI(), msg);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Result.fail(ResultCode.PARAM_VALIDATE_FAILED, msg));
    }

    /* ============================================================
     * 5. 单参数校验失败（@Validated + 方法参数约束）
     * ============================================================ */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Result<Void>> handleConstraintViolation(ConstraintViolationException e,
                                                                  HttpServletRequest request) {
        String msg = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .filter(m -> m != null && !m.isBlank())
                .collect(Collectors.joining("; "));
        msg = fallbackMsg(msg);
        log.warn("单参数校验失败 | 路径: {} | msg: {}", request.getRequestURI(), msg);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Result.fail(ResultCode.PARAM_VALIDATE_FAILED, msg));
    }

    /** 字段错误信息构造（带字段名，防止默认提示为空） */
    private String buildFieldErrorMsg(FieldError error) {
        String defaultMsg = error.getDefaultMessage();
        if (defaultMsg == null || defaultMsg.isBlank()) {
            return error.getField() + " 参数不符合要求";
        }
        return defaultMsg;
    }

    /** 兜底提示 */
    private String fallbackMsg(String msg) {
        return (msg == null || msg.isBlank()) ? "请求参数不符合要求" : msg;
    }

    /* ============================================================
     * 6. 缺少请求参数 / 类型不匹配
     * ============================================================ */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Result<Void>> handleMissingParam(MissingServletRequestParameterException e) {
        String msg = "缺少必填请求参数: " + e.getParameterName();
        log.warn(msg);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Result.fail(ResultCode.BAD_REQUEST, msg));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Result<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        String msg = "参数类型错误: " + e.getName();
        log.warn(msg);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Result.fail(ResultCode.BAD_REQUEST, msg));
    }

    /* ============================================================
     * 7. 请求方法不支持 / 404
     * ============================================================ */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Result<Void>> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        log.warn("请求方法不支持: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(Result.fail(ResultCode.METHOD_NOT_ALLOWED));
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<Result<Void>> handleNoHandlerFound(NoHandlerFoundException e) {
        log.warn("接口不存在: {}", e.getRequestURL());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Result.fail(ResultCode.NOT_FOUND));
    }

    /* ============================================================
     * 8. 数据库异常：数据完整性 / 唯一键 / 外键等
     * ============================================================ */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Result<Void>> handleDataIntegrityViolation(DataIntegrityViolationException e,
                                                                     HttpServletRequest request) {
        log.warn("数据完整性约束异常 | 路径: {}", request.getRequestURI(), e);
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Result.fail(ResultCode.OPERATION_FAILED,
                        "数据保存失败，请检查数据是否重复或关联关系是否正确"));
    }

    /**
     * 其他数据库访问异常（连接超时、SQL 执行失败等）
     * 注意：不把底层 SQL 错误直接返回前端
     */
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Result<Void>> handleDataAccessException(DataAccessException e,
                                                                  HttpServletRequest request) {
        log.error("数据库访问异常 | 路径: {}", request.getRequestURI(), e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.fail(ResultCode.INTERNAL_ERROR, "数据库操作失败，请稍后重试"));
    }

    /* ============================================================
     * 9. 兜底：未捕获异常
     * ============================================================ */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleException(Exception e, HttpServletRequest request) {
        log.error("系统未捕获异常 | 路径: {}", request.getRequestURI(), e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.fail(ResultCode.INTERNAL_ERROR));
    }
}