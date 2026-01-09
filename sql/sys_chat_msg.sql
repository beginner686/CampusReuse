-- ----------------------------
-- 1. 私信消息表
-- ----------------------------
DROP TABLE IF EXISTS `sys_chat_msg`;
CREATE TABLE `sys_chat_msg` (
  `msg_id`        bigint(20)      NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `sender_id`     bigint(20)      NOT NULL COMMENT '发送者ID',
  `receiver_id`   bigint(20)      NOT NULL COMMENT '接收者ID',
  `content`       varchar(2000)   DEFAULT '' COMMENT '消息内容',
  `msg_type`      varchar(20)     DEFAULT 'text' COMMENT '消息类型(text/image)',
  `is_read`       char(1)         DEFAULT '0' COMMENT '是否已读(0未读 1已读)',
  `del_flag`      char(1)         DEFAULT '0' COMMENT '删除标志(0代表存在 2代表删除)',
  `create_time`   datetime        DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`msg_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='私信消息表';

-- 索引，加速查询
CREATE INDEX idx_sender_receiver ON sys_chat_msg (sender_id, receiver_id);
CREATE INDEX idx_receiver_read ON sys_chat_msg (receiver_id, is_read);
