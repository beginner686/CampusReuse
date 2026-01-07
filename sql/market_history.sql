-- ----------------------------
-- 浏览记录表
-- ----------------------------
drop table if exists market_history;
create table market_history (
  history_id         bigint(20)      not null auto_increment    comment '历史ID',
  user_id            bigint(20)      not null                   comment '用户ID',
  goods_id           bigint(20)      not null                   comment '商品ID',
  view_time          datetime                                   comment '浏览时间',
  primary key (history_id),
  unique key uk_user_goods (user_id, goods_id),
  key idx_user_id (user_id),
  key idx_view_time (view_time)
) engine=innodb auto_increment=1 comment = '浏览记录表';
