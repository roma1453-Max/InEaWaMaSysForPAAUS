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
@Table(name = "warning_disposal")
@EntityListeners(AuditingEntityListener.class)
public class WarningDisposal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联的预警记录 ID */
    @Column(nullable = false)
    private Long recordId;

    /** 处置人 ID (关联 SysUser) */
    @Column(nullable = false)
    private Long handlerId;

    /** 处置人姓名 (冗余字段，用于历史记录展示) */
    @Column(length = 50)
    private String handlerName;

    /** 处置反馈内容 (如: 已联系学生了解情况，该生因感冒请假) */
    @Column(nullable = false, length = 500)
    private String content;

    /** 处置时间 */
    @Column(nullable = false)
    private LocalDateTime disposalTime;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createTime;
}
