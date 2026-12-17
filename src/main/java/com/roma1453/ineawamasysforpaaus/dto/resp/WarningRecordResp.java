package com.roma1453.ineawamasysforpaaus.dto.resp;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 预警记录响应 DTO
 * 相比于 Entity，这里额外包含了学生姓名、规则名称等关联信息，方便前端直接展示
 */
@Data
public class WarningRecordResp {

    /** 预警记录 ID */
    private Long id;

    /** 学生 ID */
    private Long studentId;

    /** 学生姓名 (关联查询 Student 获取) */
    private String studentName;

    /** 学号 (关联查询 Student 获取) */
    private String studentNo;

    /** 学院 (关联查询 Student 获取) */
    private String dept;

    /** 规则 ID */
    private Long ruleId;

    /** 规则名称 (关联查询 WarningRule 获取) */
    private String ruleName;

    /** 预警等级 (1-低, 2-中, 3-高) */
    private Integer warningLevel;

    /** 触发时的实际值 */
    private Double actualValue;

    /** 预警说明 */
    private String warningMessage;

    /** 处置状态 (0-待处置, 1-已处置, 2-已忽略) */
    private Integer status;

    /** 预警触发时间 */
    private LocalDateTime warningTime;
}
