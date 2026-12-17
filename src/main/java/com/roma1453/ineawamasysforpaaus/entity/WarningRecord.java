package com.roma1453.ineawamasysforpaaus.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "warning_record")
@EntityListeners(AuditingEntityListener.class)
public class WarningRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联学生 ID */
    @Column(nullable = false)
    private Long studentId;

    /** 关联触发的规则 ID */
    @Column(nullable = false)
    private Long ruleId;

    /** 触发预警时的实际指标值，具体单位由预警规则决定 */
    private Double actualValue;

    /** 预警说明 (如: 该生已连续 8 天未进行任何运动打卡) */
    @Column(nullable = false, length = 255)
    private String warningMessage;

    /** 处置状态 (0-待处置, 1-已处置, 2-已忽略) */
    @Column(columnDefinition = "tinyint default 0")
    private Integer status = 0;

    /** 预警触发时间 */
    @Column(nullable = false)
    private LocalDateTime warningTime;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createTime;
}
