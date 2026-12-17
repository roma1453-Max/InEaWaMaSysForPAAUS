package com.roma1453.ineawamasysforpaaus.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "sport_record")
@EntityListeners(AuditingEntityListener.class)
public class SportRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联学生 ID */
    @Column(nullable = false)
    private Long studentId;

    /** 运动日期 */
    @Column(nullable = false)
    private LocalDate sportDate;

    /** 运动类型 (如: 跑步、篮球) */
    @Column(length = 50)
    private String sportType;

    /** 运动时长 (分钟) */
    @Column(nullable = false)
    private Integer duration;

    /** 运动消耗热量（单位：千卡） */
    private Double calorie;

    /** 数据来源  */
    @Column(length = 50)
    private String source;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createTime;
}
