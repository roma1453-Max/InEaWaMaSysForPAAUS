-- ============================================================
-- 数据库结构设计 - MySQL 8.0 建表脚本
-- 字符集：utf8mb4  排序规则：utf8mb4_0900_ai_ci
-- ============================================================

CREATE DATABASE IF NOT EXISTS sports_health
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE sports_health;

-- ============================================================
-- 1. 用户与权限相关
-- ============================================================

-- 系统用户表
CREATE TABLE sys_user (
                          id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
                          username     VARCHAR(50)  NOT NULL COMMENT '登录名',
                          password     VARCHAR(100) NOT NULL COMMENT '加密密码',
                          real_name    VARCHAR(50)  NOT NULL COMMENT '真实姓名',
                          role_id      BIGINT       NULL COMMENT '角色ID（主角色，兼容旧设计）',
                          phone        VARCHAR(20)  NULL COMMENT '手机号',
                          status       TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
                          create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                          PRIMARY KEY (id),
                          UNIQUE KEY uk_sys_user_username (username),
                          KEY idx_sys_user_role_id (role_id),
                          KEY idx_sys_user_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统用户表';

-- 角色表
CREATE TABLE sys_role (
                          id         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
                          role_name  VARCHAR(50) NOT NULL COMMENT '角色名称（管理员/辅导员/体育教师/学生）',
                          role_code  VARCHAR(50) NOT NULL COMMENT '角色编码',
                          PRIMARY KEY (id),
                          UNIQUE KEY uk_sys_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色表';

-- 用户角色关联表
CREATE TABLE sys_user_role (
                               user_id  BIGINT NOT NULL COMMENT '用户ID',
                               role_id  BIGINT NOT NULL COMMENT '角色ID',
                               PRIMARY KEY (user_id, role_id),
                               KEY idx_sur_role_id (role_id),
                               CONSTRAINT fk_sur_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE CASCADE ON UPDATE CASCADE,
                               CONSTRAINT fk_sur_role FOREIGN KEY (role_id) REFERENCES sys_role (id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户角色关联表';

-- ============================================================
-- 2. 学生信息相关
-- ============================================================

-- 班级表（先于 student 创建，供外键引用）
CREATE TABLE class_info (
                            id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
                            class_name    VARCHAR(100) NOT NULL COMMENT '班级名称',
                            college       VARCHAR(100) NULL COMMENT '学院',
                            major         VARCHAR(100) NULL COMMENT '专业',
                            counselor_id  BIGINT       NULL COMMENT '辅导员（sys_user.id）',
                            PRIMARY KEY (id),
                            KEY idx_class_counselor (counselor_id),
                            CONSTRAINT fk_class_counselor FOREIGN KEY (counselor_id) REFERENCES sys_user (id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='班级表';

-- 学生表
CREATE TABLE student (
                         id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
                         student_no     VARCHAR(20)  NOT NULL COMMENT '学号（唯一）',
                         name           VARCHAR(50)  NOT NULL COMMENT '姓名',
                         gender         TINYINT      NULL COMMENT '性别：0-女 1-男 2-未知',
                         class_id       BIGINT       NULL COMMENT '班级ID',
                         major          VARCHAR(100) NULL COMMENT '专业',
                         grade          VARCHAR(20)  NULL COMMENT '年级',
                         counselor_id   BIGINT       NULL COMMENT '绑定辅导员（sys_user.id）',
                         height         DECIMAL(5,2) NULL COMMENT '身高（cm）',
                         weight         DECIMAL(5,2) NULL COMMENT '体重（kg）',
                         health_status  VARCHAR(50)  NULL COMMENT '健康备注',
                         create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                         PRIMARY KEY (id),
                         UNIQUE KEY uk_student_no (student_no),
                         KEY idx_student_class_id (class_id),
                         KEY idx_student_counselor_id (counselor_id),
                         CONSTRAINT fk_student_class FOREIGN KEY (class_id) REFERENCES class_info (id) ON DELETE SET NULL ON UPDATE CASCADE,
                         CONSTRAINT fk_student_counselor FOREIGN KEY (counselor_id) REFERENCES sys_user (id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='学生表';

-- ============================================================
-- 3. 运动数据相关
-- ============================================================

-- 运动记录表
CREATE TABLE sport_record (
                              id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
                              student_id   BIGINT       NOT NULL COMMENT '学生ID',
                              sport_type   VARCHAR(50)  NOT NULL COMMENT '运动类型（跑步/体测/其他）',
                              duration     INT          NULL COMMENT '运动时长（分钟）',
                              distance     DECIMAL(8,2) NULL COMMENT '距离（km，可空）',
                              load_level   DECIMAL(8,2) NULL COMMENT '运动负荷/强度',
                              record_date  DATE         NOT NULL COMMENT '运动日期',
                              source       VARCHAR(20)  NOT NULL DEFAULT '手动' COMMENT '数据来源（手动/导入/设备）',
                              create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                              PRIMARY KEY (id),
                              KEY idx_sr_student_date (student_id, record_date),
                              KEY idx_sr_record_date (record_date),
                              CONSTRAINT fk_sr_student FOREIGN KEY (student_id) REFERENCES student (id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='运动记录表';

-- 体测成绩表
CREATE TABLE fitness_test (
                              id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
                              student_id   BIGINT       NOT NULL COMMENT '学生ID',
                              test_date    DATE         NOT NULL COMMENT '体测日期',
                              total_score  DECIMAL(5,2) NULL COMMENT '总分',
                              item_scores  JSON         NULL COMMENT '各项目成绩（JSON）',
                              create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                              PRIMARY KEY (id),
                              KEY idx_ft_student_date (student_id, test_date),
                              CONSTRAINT fk_ft_student FOREIGN KEY (student_id) REFERENCES student (id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='体测成绩表';

-- ============================================================
-- 4. 预警规则相关（核心）
-- ============================================================

-- 预警规则表
CREATE TABLE warning_rule (
                              id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
                              rule_name      VARCHAR(100) NOT NULL COMMENT '规则名称',
                              rule_desc      VARCHAR(255) NULL COMMENT '规则描述',
                              indicator_code VARCHAR(50)  NOT NULL COMMENT '指标编码（frequency/continuous_days/score_fluctuation/load_abnormal）',
                              operator       VARCHAR(10)  NOT NULL COMMENT '运算符（>/</>=/<=/=/between）',
                              threshold_value VARCHAR(100) NOT NULL COMMENT '阈值（可存单值或区间）',
                              weight         DECIMAL(5,2) NOT NULL DEFAULT 1.00 COMMENT '权重',
                              warning_level  VARCHAR(10)  NOT NULL COMMENT '预警等级（RED/ORANGE/YELLOW）',
                              enabled        TINYINT      NOT NULL DEFAULT 1 COMMENT '是否启用：0-否 1-是',
                              create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                              update_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                              PRIMARY KEY (id),
                              KEY idx_wr_indicator (indicator_code),
                              KEY idx_wr_enabled (enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='预警规则表';

-- 规则条件明细表
CREATE TABLE rule_condition (
                                id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
                                rule_id         BIGINT       NOT NULL COMMENT '规则ID',
                                indicator_code  VARCHAR(50)  NOT NULL COMMENT '指标编码',
                                operator        VARCHAR(10)  NOT NULL COMMENT '运算符',
                                threshold_value VARCHAR(100) NOT NULL COMMENT '阈值',
                                logic_type      VARCHAR(10)  NOT NULL DEFAULT 'AND' COMMENT '逻辑关系：AND/OR',
                                sort_order      INT          NOT NULL DEFAULT 0 COMMENT '排序',
                                PRIMARY KEY (id),
                                KEY idx_rc_rule_id (rule_id),
                                CONSTRAINT fk_rc_rule FOREIGN KEY (rule_id) REFERENCES warning_rule (id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='规则条件明细表';

-- ============================================================
-- 5. 预警记录与处置相关
-- ============================================================

-- 预警记录表
CREATE TABLE warning_record (
                                id                  BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
                                student_id          BIGINT       NOT NULL COMMENT '学生ID',
                                rule_id             BIGINT       NULL COMMENT '触发的规则ID',
                                warning_level       VARCHAR(10)  NOT NULL COMMENT '预警等级：RED/ORANGE/YELLOW',
                                warning_content     VARCHAR(255) NOT NULL COMMENT '预警内容描述',
                                indicator_snapshot  JSON         NULL COMMENT '触发时的指标快照',
                                warning_time        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '预警时间',
                                status              VARCHAR(20)  NOT NULL DEFAULT '待处置' COMMENT '状态：待处置/处置中/已处置/已忽略',
                                handler_id          BIGINT       NULL COMMENT '处置人（sys_user.id）',
                                create_time         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                PRIMARY KEY (id),
                                KEY idx_wrec_student (student_id),
                                KEY idx_wrec_rule (rule_id),
                                KEY idx_wrec_status (status),
                                KEY idx_wrec_time (warning_time),
                                KEY idx_wrec_level (warning_level),
                                CONSTRAINT fk_wrec_student FOREIGN KEY (student_id) REFERENCES student (id) ON DELETE CASCADE ON UPDATE CASCADE,
                                CONSTRAINT fk_wrec_rule FOREIGN KEY (rule_id) REFERENCES warning_rule (id) ON DELETE SET NULL ON UPDATE CASCADE,
                                CONSTRAINT fk_wrec_handler FOREIGN KEY (handler_id) REFERENCES sys_user (id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='预警记录表';

-- 预警处置反馈表
CREATE TABLE warning_disposal (
                                  id                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
                                  warning_id        BIGINT       NOT NULL COMMENT '预警记录ID',
                                  handler_id        BIGINT       NOT NULL COMMENT '处置人',
                                  disposal_type     VARCHAR(50)  NOT NULL COMMENT '处置方式（约谈/提醒/复查/转介）',
                                  disposal_content  TEXT         NULL COMMENT '处置内容',
                                  disposal_result   VARCHAR(255) NULL COMMENT '处置结果',
                                  disposal_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '处置时间',
                                  next_follow_time  DATETIME     NULL COMMENT '下次跟进时间',
                                  PRIMARY KEY (id),
                                  KEY idx_wd_warning_id (warning_id),
                                  KEY idx_wd_handler_id (handler_id),
                                  CONSTRAINT fk_wd_warning FOREIGN KEY (warning_id) REFERENCES warning_record (id) ON DELETE CASCADE ON UPDATE CASCADE,
                                  CONSTRAINT fk_wd_handler FOREIGN KEY (handler_id) REFERENCES sys_user (id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='预警处置反馈表';

-- 预警推送记录表（可选）
CREATE TABLE warning_push (
                              id           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
                              warning_id   BIGINT      NOT NULL COMMENT '预警ID',
                              receiver_id  BIGINT      NOT NULL COMMENT '接收人',
                              push_channel VARCHAR(20) NOT NULL COMMENT '推送渠道：站内信/邮件/短信',
                              push_status  VARCHAR(20) NOT NULL DEFAULT '成功' COMMENT '推送状态：成功/失败',
                              push_time    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '推送时间',
                              PRIMARY KEY (id),
                              KEY idx_wp_warning_id (warning_id),
                              KEY idx_wp_receiver_id (receiver_id),
                              CONSTRAINT fk_wp_warning FOREIGN KEY (warning_id) REFERENCES warning_record (id) ON DELETE CASCADE ON UPDATE CASCADE,
                              CONSTRAINT fk_wp_receiver FOREIGN KEY (receiver_id) REFERENCES sys_user (id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='预警推送记录表';

-- ============================================================
-- 6. 统计与日志相关
-- ============================================================

-- 统计日报表（可选，用于加速报表）
CREATE TABLE stat_daily (
                            stat_date      DATE         NOT NULL COMMENT '统计日期',
                            warning_count  INT          NOT NULL DEFAULT 0 COMMENT '预警总数',
                            red_count      INT          NOT NULL DEFAULT 0 COMMENT '红色预警数',
                            orange_count   INT          NOT NULL DEFAULT 0 COMMENT '橙色预警数',
                            yellow_count   INT          NOT NULL DEFAULT 0 COMMENT '黄色预警数',
                            disposal_rate  DECIMAL(5,2) NOT NULL DEFAULT 0.00 COMMENT '处置率（%）',
                            PRIMARY KEY (stat_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='统计日报表';

-- 操作日志表
CREATE TABLE sys_log (
                         id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
                         user_id      BIGINT       NULL COMMENT '操作用户ID',
                         operation    VARCHAR(100) NOT NULL COMMENT '操作描述',
                         method       VARCHAR(200) NULL COMMENT '请求方法',
                         params       TEXT         NULL COMMENT '请求参数',
                         ip           VARCHAR(50)  NULL COMMENT 'IP地址',
                         create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                         PRIMARY KEY (id),
                         KEY idx_sl_user_id (user_id),
                         KEY idx_sl_create_time (create_time),
                         CONSTRAINT fk_sl_user FOREIGN KEY (user_id) REFERENCES sys_user (id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='操作日志表';