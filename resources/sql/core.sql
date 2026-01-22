SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ============================
-- 1. 用户表
-- ============================
DROP TABLE IF EXISTS `t_user`;
CREATE TABLE `t_user`
(
    `id`          bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`    varchar(64)  DEFAULT NULL COMMENT '用户名',
    `nick_name`   varchar(64)  DEFAULT NULL COMMENT '用户昵称',
    `password`    varchar(128) DEFAULT NULL COMMENT '密码',
    `status`      tinyint(1)   DEFAULT NULL COMMENT '状态 0：正常 1：禁用',

    `create_time` datetime     DEFAULT NULL COMMENT '创建时间',
    `update_time` datetime     DEFAULT NULL COMMENT '修改时间',
    `del_flag`    tinyint(1)   DEFAULT NULL COMMENT '删除标识',

    PRIMARY KEY (`id`),
    UNIQUE KEY `idx_unique_username` (`username`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='用户表';

-- ============================
-- 2. 短链接核心表
-- ============================
DROP TABLE IF EXISTS `t_link`;
CREATE TABLE `t_link`
(
    `id`              bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id`         bigint(20)                                     DEFAULT NULL COMMENT '创建用户ID',

    `domain`          varchar(128)                                   DEFAULT NULL COMMENT '域名',
    `short_uri`       varchar(8) CHARACTER SET utf8 COLLATE utf8_bin DEFAULT NULL COMMENT '短码',
    `full_short_url`  varchar(128)                                   DEFAULT NULL COMMENT '完整短链接',
    `origin_url`      varchar(1024)                                  DEFAULT NULL COMMENT '原始链接',

    `click_num`       int(11)                                        DEFAULT '0' COMMENT '点击量',

    `enable_status`   tinyint(1)                                     DEFAULT NULL COMMENT '启用状态 0：启用 1：禁用',

    `valid_date_type` tinyint(1)                                     DEFAULT NULL COMMENT '有效期类型 0：永久 1：自定义',
    `valid_date`      datetime                                       DEFAULT NULL COMMENT '失效时间',
    `describe`        varchar(128)                                   DEFAULT NULL COMMENT '描述',

    `create_time`     datetime                                       DEFAULT NULL COMMENT '访问时间',
    `update_time`     datetime                                       DEFAULT NULL COMMENT '修改时间',
    `del_flag`        tinyint(1)                                     DEFAULT NULL COMMENT '删除标识',

    PRIMARY KEY (`id`),
    UNIQUE KEY `idx_unique_full_short_url` (`full_short_url`),
    KEY `idx_user_id` (`user_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='短链接核心表';

-- ============================
-- 3. 短链接访问 IP 记录表
-- ============================
DROP TABLE IF EXISTS `t_link_access_ip`;
CREATE TABLE `t_link_access_ip`
(
    `id`             bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `full_short_url` varchar(128) DEFAULT NULL COMMENT '完整短链接',
    `ip`             varchar(64)  DEFAULT NULL COMMENT '访问IP',

    `create_time`    datetime     DEFAULT NULL COMMENT '访问时间',
    `update_time`    datetime     DEFAULT NULL COMMENT '修改时间',
    `del_flag`       tinyint(1)   DEFAULT NULL COMMENT '删除标识',

    PRIMARY KEY (`id`),
    KEY `idx_full_short_url` (`full_short_url`),
    KEY `idx_ip` (`ip`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='短链接访问IP记录表';

SET FOREIGN_KEY_CHECKS = 1;
