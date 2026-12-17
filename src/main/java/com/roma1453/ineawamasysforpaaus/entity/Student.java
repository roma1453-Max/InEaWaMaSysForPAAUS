package com.roma1453.ineawamasysforpaaus.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "student")
@EntityListeners(AuditingEntityListener.class)
public class Student {

    /** 主键 ID */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 学号 */
    @Column(nullable = false, unique = true, length = 20)
    private String studentNo;

    /** 姓名 */
    @Column(nullable = false, length = 50)
    private String name;

    /** 性别 (0-女, 1-男) */
    @Column(columnDefinition = "tinyint default 1")
    private Integer gender;

    /** 年级 (如: 2025级) */
    private Integer grade;

    /** 学院/系 */
    @Column(length = 50)
    private String dept;

    /** 班级 */
    @Column(length = 50)
    private String className;

    /** 联系电话 */
    @Column(length = 20)
    private String phone;

    /** 状态 (0-离校, 1-在校) */
    @Column(columnDefinition = "tinyint default 1")
    private Integer status;

    /* ========== 数据创建与修改审计信息 ========== */
    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createTime;

    @LastModifiedDate
    private LocalDateTime updateTime;

    @CreatedBy
    @Column(updatable = false)
    private String createBy;

    @LastModifiedBy
    private String updateBy;
}