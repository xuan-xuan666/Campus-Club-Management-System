-- ===========================================================
-- 增量升级：站内通知表
-- 用法：mysql -uroot -p campus_club < upgrade-notification.sql
-- 可重复执行，不影响已有数据
-- ===========================================================

CREATE TABLE IF NOT EXISTS notification (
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
