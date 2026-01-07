-- ----------------------------
-- 消息通知表
-- ----------------------------
drop table if exists market_message;
create table market_message (
  message_id         bigint(20)      not null auto_increment    comment '消息ID',
  user_id            bigint(20)      not null                   comment '接收用户ID',
  sender_id          bigint(20)      default 0                  comment '发送用户ID（0代表系统）',
  message_type       char(1)         not null                   comment '消息类型（1系统通知 2订单通知 3评论通知）',
  title              varchar(100)    default ''                 comment '消息标题',
  content            varchar(500)    default ''                 comment '消息内容',
  target_id          bigint(20)      default null               comment '关联目标ID（如订单ID、商品ID）',
  is_read            char(1)         default '0'                comment '是否已读（0未读 1已读）',
  del_flag           char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_time        datetime                                   comment '创建时间',
  primary key (message_id),
  key idx_user_id (user_id),
  key idx_is_read (is_read),
  key idx_create_time (create_time)
) engine=innodb auto_increment=1 comment = '消息通知表';
