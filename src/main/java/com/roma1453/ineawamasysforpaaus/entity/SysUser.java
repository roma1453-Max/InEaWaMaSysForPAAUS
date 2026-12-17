package com.roma1453.ineawamasysforpaaus.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "sys_user")
@EntityListeners(AuditingEntityListener.class)
public class SysUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 登录用户名 */
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /** 密码 (加密存储) */
    @ToString.Exclude
    @Column(nullable = false, length = 100)
    private String password;

    /** 真实姓名 */
    @Column(nullable = false, length = 50)
    private String realName;

    /** 角色 (如: ADMIN-管理员, TEACHER-辅导员, SYSTEM-系统) */
    @Column(nullable = false, length = 20)
    private String role;

    /** 状态 (0-禁用, 1-正常) */
    @Column(columnDefinition = "tinyint default 1")
    private Integer status;

    /** 联系方式 */
    @Column(length = 20)
    private String phone;

    /* ========== 审计字段 ========== */
    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createTime;

    @LastModifiedDate
    private LocalDateTime updateTime;
}
