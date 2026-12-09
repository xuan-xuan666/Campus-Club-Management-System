CREATE TABLE IF NOT EXISTS club_post (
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
