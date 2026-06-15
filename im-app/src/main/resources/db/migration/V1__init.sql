-- IM Server Database Initialization
-- TypeORM synchronize will create tables automatically in dev mode.
-- For production, use migrations. This file provides the canonical schema.

SET NAMES utf8mb4;
SET
CHARACTER SET utf8mb4;
-- im_server.app_releases definition

CREATE TABLE `app_releases`
(
  `id`                         int unsigned NOT NULL AUTO_INCREMENT,
  `platform`                   enum('android','ios','windows','macos','linux','web') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '客户端平台',
  `version_name`               varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci   NOT NULL COMMENT '展示版本号如 1.2.0',
  `version_code`               int unsigned NOT NULL COMMENT '构建号，单调递增',
  `min_supported_version_code` int unsigned NOT NULL DEFAULT '0' COMMENT '客户端低于此构建号则必须升级',
  `force_update`               tinyint(1) NOT NULL DEFAULT '0' COMMENT '有更新时强提示',
  `download_url`               varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '直链包',
  `store_url`                  varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '商店页',
  `release_notes`              text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '更新说明（应用层写入，无 DB 默认值）',
  `published`                  tinyint(1) NOT NULL DEFAULT '0' COMMENT '已发布才参与检测',
  `published_at`               datetime(3) DEFAULT NULL COMMENT '发布时间',
  `created_at`                 datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at`                 datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_app_releases_platform_code` (`platform`,`version_code`),
  KEY                          `idx_app_releases_platform_published` (`platform`,`published`,`version_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='应用版本发布';


-- im_server.friend_requests definition

CREATE TABLE `friend_requests`
(
  `id`           bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `from_user_id` bigint unsigned NOT NULL COMMENT '发起方用户 ID',
  `to_user_id`   bigint unsigned NOT NULL COMMENT '接收方用户 ID',
  `message`      varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '好友申请附言',
  `status`       enum('pending','accepted','rejected') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'pending' COMMENT '申请状态：待处理/已同意/已拒绝',
  `created_at`   datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at`   datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY            `idx_to_user` (`to_user_id`,`status`),
  KEY            `idx_from_user` (`from_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='好友申请表';


-- im_server.friends definition

CREATE TABLE `friends`
(
  `id`         bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`    bigint unsigned NOT NULL COMMENT '所属用户 ID（关系持有者）',
  `friend_id`  bigint unsigned NOT NULL COMMENT '好友的用户 ID',
  `remark`     varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '对该好友的备注名',
  `group_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NOT NULL DEFAULT '默认分组' COMMENT '好友分组名称',
  `status`     enum('normal','blocked') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'normal' COMMENT '关系状态：正常/已拉黑',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '成为好友时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_friend` (`user_id`,`friend_id`),
  KEY          `idx_friend_id` (`friend_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='好友关系表';


-- im_server.group_members definition

CREATE TABLE `group_members`
(
  `id`          bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `group_id`    bigint unsigned NOT NULL COMMENT '群组 ID',
  `user_id`     bigint unsigned NOT NULL COMMENT '成员用户 ID',
  `role`        enum('owner','admin','member') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'member' COMMENT '群内角色：群主/管理员/普通成员',
  `nickname`    varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '群内显示昵称',
  `is_muted`    tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否处于禁言状态：0 否 1 是',
  `muted_until` datetime                                                               DEFAULT NULL COMMENT '禁言截止时间，NULL 表示未禁言或未设置到期',
  `joined_at`   datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '入群时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_group_user` (`group_id`,`user_id`),
  KEY           `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='群成员表';


-- im_server.`groups` definition

CREATE TABLE `groups`
(
  `id`           bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name`         varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '群名称',
  `avatar`       varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '群头像 URL',
  `owner_id`     bigint unsigned NOT NULL COMMENT '群主用户 ID',
  `announcement` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '群公告',
  `max_members`  int                                                           NOT NULL DEFAULT '500' COMMENT '最大成员数上限',
  `status`       enum('active','dissolved') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'active' COMMENT '群状态：正常/已解散',
  `created_at`   datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
  `updated_at`   datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY            `idx_owner` (`owner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='群组表';


-- im_server.message_read_status definition

CREATE TABLE `message_read_status`
(
  `id`      bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `msg_id`  varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '消息业务 ID（与 messages.msg_id 对应）',
  `user_id` bigint unsigned NOT NULL COMMENT '已读用户 ID',
  `read_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '已读时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_msg_user` (`msg_id`,`user_id`),
  KEY       `idx_user_read` (`user_id`,`read_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息已读回执表';


-- im_server.messages definition

CREATE TABLE `messages`
(
  `id`            bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `msg_id`        varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '消息业务 ID，全局唯一',
  `from_user_id`  bigint unsigned NOT NULL COMMENT '发送者用户 ID',
  `to_id`         varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '接收方 ID：单聊为对方 userId 字符串，群聊为 groupId 字符串',
  `chat_type`     enum('private','group') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '会话类型：单聊/群聊',
  `msg_type`      enum('text','image','file','voice','video','location','namecard','call','system','recall','emoji') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'text' COMMENT '消息类型',
  `content`       text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '消息正文或结构化载荷（如文件 URL）',
  `client_msg_id` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '客户端生成的去重键，唯一',
  `reply_msg_id`  varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  DEFAULT NULL COMMENT '被回复的消息 msg_id',
  `at_users`      json                                                          DEFAULT NULL COMMENT '@提及的用户 ID 列表（JSON 数组）',
  `status`        enum('sent','delivered','read','recalled') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'sent' COMMENT '投递状态：已发送/已送达/已读/已撤回',
  `created_at`    datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '发送时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_msg_id` (`msg_id`),
  UNIQUE KEY `uk_client_msg_id` (`client_msg_id`),
  KEY             `idx_private_chat` (`chat_type`,`from_user_id`,`to_id`,`created_at`),
  KEY             `idx_group_chat` (`chat_type`,`to_id`,`created_at`),
  KEY             `idx_created_at` (`created_at`),
  FULLTEXT KEY `ft_content` (`content`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息表';


-- im_server.miniapp_service_types definition

CREATE TABLE `miniapp_service_types`
(
  `id`         int unsigned NOT NULL AUTO_INCREMENT,
  `name`       varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '类型名称',
  `sort_order` int                                                          NOT NULL DEFAULT '0' COMMENT '排序，越小越靠前',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY          `idx_sort` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='小程序服务类型';


-- im_server.reports definition

CREATE TABLE `reports`
(
  `id`            bigint unsigned NOT NULL AUTO_INCREMENT,
  `reporter_id`   bigint unsigned NOT NULL COMMENT '举报人 ID',
  `target_id`     bigint unsigned NOT NULL COMMENT '被举报人 ID',
  `reason`        varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '举报原因',
  `description`   text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '举报描述',
  `evidence`      text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '证据',
  `status`        enum('pending','processing','resolved','dismissed') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'pending' COMMENT '处理状态',
  `handled_by`    bigint unsigned DEFAULT NULL COMMENT '处理人 ID',
  `handle_remark` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '处理备注',
  `handled_at`    datetime                                                      DEFAULT NULL COMMENT '处理时间',
  `created_at`    datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at`    datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY             `idx_reporter` (`reporter_id`),
  KEY             `idx_target` (`target_id`),
  KEY             `idx_status` (`status`),
  KEY             `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='举报表';


-- im_server.sensitive_words definition

CREATE TABLE `sensitive_words`
(
  `id`         bigint unsigned NOT NULL AUTO_INCREMENT,
  `word`       varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '敏感词',
  `category`   enum('politics','porn','ads','abuse') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '分类',
  `level`      enum('low','medium','high') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'medium' COMMENT '级别',
  `enabled`    tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否启用',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY          `idx_category` (`category`),
  KEY          `idx_enabled` (`enabled`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='敏感词库';


-- im_server.system_configs definition

CREATE TABLE `system_configs`
(
  `id`           int unsigned NOT NULL AUTO_INCREMENT,
  `config_key`   varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '配置键',
  `config_value` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '配置值（JSON）',
  `config_group` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NOT NULL DEFAULT 'general' COMMENT '配置分组',
  `description`  varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '配置说明',
  `created_at`   datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at`   datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';


-- im_server.users definition

CREATE TABLE `users`
(
  `id`         bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`   varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NOT NULL COMMENT '登录用户名，全局唯一',
  `nickname`   varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '显示昵称',
  `avatar`     varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci          DEFAULT '' COMMENT '头像 URL',
  `password`   varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码（bcrypt 等哈希存储）',
  `email`      varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci          DEFAULT NULL COMMENT '邮箱',
  `phone`      varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci           DEFAULT NULL COMMENT '手机号',
  `signature`  varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '个性签名',
  `status`     enum('active','disabled') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'active' COMMENT '账号状态：正常/禁用',
  `role`       enum('user','admin') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'user' COMMENT '用户角色：普通用户/管理员',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '注册时间',
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '资料更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY          `idx_phone` (`phone`),
  KEY          `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';


-- im_server.violations definition

CREATE TABLE `violations`
(
  `id`         bigint unsigned NOT NULL AUTO_INCREMENT,
  `user_id`    bigint unsigned NOT NULL COMMENT '违规用户 ID',
  `reason`     varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '违规原因',
  `content`    text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT '违规内容',
  `msg_id`     varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  DEFAULT NULL COMMENT '关联消息 msg_id',
  `action`     enum('warned','muted','disabled') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'warned' COMMENT '处理方式',
  `remark`     varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '处理备注',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY          `idx_user_id` (`user_id`),
  KEY          `idx_action` (`action`),
  KEY          `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='违规记录表';


-- im_server.device_tokens definition

CREATE TABLE `device_tokens`
(
  `id`            int unsigned NOT NULL AUTO_INCREMENT,
  `user_id`       bigint unsigned NOT NULL COMMENT '所属用户',
  `token`         varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '推送令牌',
  `push_provider` enum('apns','fcm','jpush') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'fcm' COMMENT '推送渠道',
  `platform`      enum('android','ios','web','windows','macos') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '客户端平台',
  `device_id`     varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '设备唯一标识，用于 upsert',
  `enabled`       tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否启用',
  `created_at`    datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at`    datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_push_provider_token` (`push_provider`,`token`),
  KEY             `idx_user` (`user_id`),
  CONSTRAINT `device_tokens_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='设备推送令牌';


-- im_server.miniapp_services definition

CREATE TABLE `miniapp_services`
(
  `id`           int unsigned NOT NULL AUTO_INCREMENT,
  `type_id`      int unsigned NOT NULL COMMENT '服务类型',
  `name`         varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NOT NULL COMMENT '服务名称',
  `link`         varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '服务链接',
  `introduction` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '小程序介绍',
  `icon`         varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci  NOT NULL DEFAULT '' COMMENT '图标 URL',
  `status`       tinyint(1) NOT NULL DEFAULT '1' COMMENT '1启用 0停用',
  `is_top`       tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否置顶',
  `sort_order`   int                                                            NOT NULL DEFAULT '0' COMMENT '同类型内排序',
  `created_at`   datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at`   datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY            `idx_type` (`type_id`),
  KEY            `idx_list` (`status`,`is_top`,`sort_order`),
  CONSTRAINT `fk_miniapp_services_type` FOREIGN KEY (`type_id`) REFERENCES `miniapp_service_types` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='小程序服务';


-- im_server.point_accounts definition

CREATE TABLE `point_accounts`
(
  `id`         bigint unsigned NOT NULL AUTO_INCREMENT,
  `user_id`    bigint unsigned NOT NULL COMMENT '会员用户 ID（users.id）',
  `balance`    int unsigned NOT NULL DEFAULT '0' COMMENT '当前可用积分',
  `created_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  `updated_at` datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_point_accounts_user_id` (`user_id`),
  CONSTRAINT `fk_point_accounts_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员积分账户';


-- im_server.point_ledger definition

CREATE TABLE `point_ledger`
(
  `id`            bigint unsigned NOT NULL AUTO_INCREMENT,
  `user_id`       bigint unsigned NOT NULL COMMENT '会员用户 ID',
  `entry_type`    enum('credit','debit') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'credit=增加 debit=扣减',
  `amount`        int unsigned NOT NULL COMMENT '变动数量（正数）',
  `balance_after` int unsigned NOT NULL COMMENT '变动后余额',
  `reason`        varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '原因说明',
  `created_at`    datetime(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY             `idx_point_ledger_user_created` (`user_id`,`created_at`),
  CONSTRAINT `fk_point_ledger_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='积分流水';


-- im_server.user_stickers definition

CREATE TABLE `user_stickers`
(
  `id`         int unsigned NOT NULL AUTO_INCREMENT,
  `user_id`    bigint unsigned NOT NULL COMMENT '所属用户',
  `url`        varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '表情图片 URL',
  `thumbnail`  varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '缩略图 URL（可选）',
  `sort_order` int                                     DEFAULT '0' COMMENT '排序权重',
  `created_at` datetime(3) DEFAULT CURRENT_TIMESTAMP(3),
  PRIMARY KEY (`id`),
  KEY          `idx_user` (`user_id`),
  CONSTRAINT `user_stickers_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO im_server.users
(id, username, nickname, avatar, password, email, phone, signature, status, `role`, created_at, updated_at)
VALUES(1, 'admin001', '', '', '$2a$10$i0veX2lOZr8EOG/jwqmi5O1tSZ8l6JqYEQ/QFPc9Yr8d.ujSZ2Pvy', NULL, '', '', 'active', 'admin', '2026-03-25 14:55:36.589', '2026-04-01 11:36:08.364');
