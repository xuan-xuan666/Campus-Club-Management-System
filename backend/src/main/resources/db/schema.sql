-- ===========================================================
-- 校园社团管理系统 —— 建表脚本
-- 执行：mysql -uroot -p < schema.sql
-- ===========================================================

CREATE DATABASE IF NOT EXISTS campus_club DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE campus_club;

DROP TABLE IF EXISTS notification;
DROP TABLE IF EXISTS club_post;
DROP TABLE IF EXISTS club_member;
DROP TABLE IF EXISTS club_apply;
DROP TABLE IF EXISTS club;
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
    id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username   VARCHAR(50)  NOT NULL COMMENT '登录名/学号',
    password   VARCHAR(100) NOT NULL COMMENT 'BCrypt 密文',
    real_name  VARCHAR(50)  NOT NULL COMMENT '姓名',
    role       VARCHAR(20)  NOT NULL DEFAULT 'STUDENT' COMMENT 'STUDENT/CLUB_ADMIN',
    phone      VARCHAR(20)  DEFAULT NULL,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户';

CREATE TABLE club (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    name        VARCHAR(100) NOT NULL COMMENT '社团名称',
    category    VARCHAR(30)  DEFAULT NULL COMMENT '体育/文艺/学术/公益',
    description VARCHAR(500) DEFAULT NULL,
    admin_id    BIGINT       NOT NULL COMMENT '社团管理员 user.id',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1正常 0停用',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_name (name),
    KEY idx_admin (admin_id),
    CONSTRAINT fk_club_admin FOREIGN KEY (admin_id) REFERENCES sys_user (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '社团';

CREATE TABLE club_apply (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    club_id       BIGINT       NOT NULL,
    user_id       BIGINT       NOT NULL,
    reason        VARCHAR(255) DEFAULT NULL COMMENT '申请理由',
    status        VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED/CANCELLED',
    apply_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    handle_time   DATETIME     DEFAULT NULL,
    handler_id    BIGINT       DEFAULT NULL,
    handle_remark VARCHAR(255) DEFAULT NULL COMMENT '审批意见',
    PRIMARY KEY (id),
    -- 一个学生对一个社团只保留一条申请记录，重复申请走 UPDATE，天然防重复
    UNIQUE KEY uk_club_user (club_id, user_id),
    KEY idx_status (status),
    KEY idx_user (user_id),
    CONSTRAINT fk_apply_club FOREIGN KEY (club_id) REFERENCES club (id),
    CONSTRAINT fk_apply_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '加入申请';

CREATE TABLE club_member (
    id        BIGINT      NOT NULL AUTO_INCREMENT,
    club_id   BIGINT      NOT NULL,
    user_id   BIGINT      NOT NULL,
    role      VARCHAR(20) NOT NULL DEFAULT 'MEMBER' COMMENT 'ADMIN/MEMBER',
    join_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_club_user (club_id, user_id),
    KEY idx_user (user_id),
    CONSTRAINT fk_member_club FOREIGN KEY (club_id) REFERENCES club (id),
    CONSTRAINT fk_member_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '社团成员';

CREATE TABLE club_post (
    id         BIGINT        NOT NULL AUTO_INCREMENT,
    club_id    BIGINT        NOT NULL,
    author_id  BIGINT        NOT NULL COMMENT '发布者（该社团管理员）',
    title      VARCHAR(100)  NOT NULL,
    content    VARCHAR(1000) NOT NULL,
    created_at DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_club_time (club_id, created_at),
    CONSTRAINT fk_post_club FOREIGN KEY (club_id) REFERENCES club (id),
    CONSTRAINT fk_post_author FOREIGN KEY (author_id) REFERENCES sys_user (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '社团公告';

CREATE TABLE notification (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    user_id    BIGINT       NOT NULL COMMENT '接收人',
    type       VARCHAR(30)  NOT NULL COMMENT 'APPLY_APPROVED/APPLY_REJECTED/NEW_APPLY/CLUB_NOTICE',
    title      VARCHAR(100) NOT NULL,
    content    VARCHAR(500) DEFAULT NULL,
    ref_id     BIGINT       DEFAULT NULL COMMENT '关联业务 id（申请 id / 公告 id）',
    is_read    TINYINT      NOT NULL DEFAULT 0,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user_read (user_id, is_read),
    KEY idx_user_time (user_id, created_at),
    CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '站内通知';
