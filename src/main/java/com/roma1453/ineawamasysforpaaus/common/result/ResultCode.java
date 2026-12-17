package com.roma1453.ineawamasysforpaaus.common.result;

import lombok.Getter;

/**
 * 统一业务响应状态码枚举。
 * 按照通用错误、业务通用及具体业务模块分类管理。
 */
@Getter
public enum ResultCode {

    /* ========== 通用 ========== */
    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),
    INTERNAL_ERROR(500, "系统内部错误"),

    /* ========== 业务通用 ========== */
    PARAM_VALIDATE_FAILED(1001, "参数校验失败"),
    DATA_NOT_FOUND(1002, "数据不存在"),
    DATA_ALREADY_EXISTS(1003, "数据已存在"),
    OPERATION_FAILED(1004, "操作失败"),

    /* ========== 用户/鉴权 ========== */
    USER_NOT_FOUND(2001, "用户不存在"),
    USER_PASSWORD_ERROR(2002, "用户名或密码错误"),
    USER_DISABLED(2003, "账号已被禁用"),
    TOKEN_INVALID(2004, "Token 无效"),
    TOKEN_EXPIRED(2005, "Token 已过期"),

    /* ========== 学生 ========== */
    STUDENT_NOT_FOUND(3001, "学生不存在"),
    STUDENT_NO_DUPLICATE(3002, "学号已存在"),

    /* ========== 运动数据 ========== */
    SPORT_RECORD_NOT_FOUND(4001, "运动记录不存在"),
    FITNESS_TEST_NOT_FOUND(4002, "体测成绩不存在"),

    /* ========== 预警规则 ========== */
    WARNING_RULE_NOT_FOUND(5001, "预警规则不存在"),
    WARNING_RULE_DISABLED(5002, "预警规则已停用"),
    WARNING_RULE_CODE_DUPLICATE(5003, "规则编码已存在"),

    /* ========== 预警记录/处置 ========== */
    WARNING_RECORD_NOT_FOUND(6001, "预警记录不存在"),
    WARNING_RECORD_ALREADY_DISPOSED(6002, "该预警已处置，请勿重复提交"),
    WARNING_DISPOSAL_NOT_FOUND(6003, "预警处置记录不存在");

    private final int code;
    private final String msg;

    ResultCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}
