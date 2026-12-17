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
@Table(
        name = "fitness_test",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_student_semester",
                        columnNames = {"studentId", "semester"}
                )
        }
)
@EntityListeners(AuditingEntityListener.class)
public class FitnessTest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联学生 ID */
    @Column(nullable = false)
    private Long studentId;

    /** 学期  */
    @Column(length = 20)
    private String semester;

    /** 总分 */
    @Column(nullable = false)
    private Double totalScore;

    /** 等级 (优秀、良好、及格、不及格) */
    @Column(length = 10)
    private String level;

    /** 长跑成绩（1000米或800米，单位：秒） */
    private Double runScore;

    /** 立定跳远成绩 (厘米) */
    private Double jumpScore;

    /** 肺活量 (毫升) */
    private Integer lungCapacity;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createTime;
}
