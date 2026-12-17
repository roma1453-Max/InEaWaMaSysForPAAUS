package com.roma1453.ineawamasysforpaaus.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "warning_rule")
@EntityListeners(AuditingEntityListener.class)
public class WarningRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 规则名称 (如: 连续未锻炼预警) */
    @Column(nullable = false, length = 50)
    private String ruleName;

    /** 规则编码 (对应策略工厂的 Key，如: CONTINUOUS_DAYS) */
    @Column(nullable = false, unique = true, length = 50)
    private String ruleCode;

    /** 预警触发阈值，具体单位和含义由规则编码决定 */
    private Double threshold;

    /** 预警等级 (1-低, 2-中, 3-高) */
    @Column(columnDefinition = "tinyint default 1")
    private Integer warningLevel = 1;

    /** 规则描述 */
    @Column(length = 255)
    private String description;

    /** 是否启用 (true-启用, false-停用) */
    @Column(nullable = false)
    private Boolean enabled = true;

    /* ========== 审计字段 ========== */
    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createTime;

    @LastModifiedDate
    private LocalDateTime updateTime;
}
