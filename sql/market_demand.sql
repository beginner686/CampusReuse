-- ----------------------------
-- 求购信息表
-- ----------------------------
drop table if exists market_demand;
create table market_demand (
  demand_id         bigint(20)      not null auto_increment    comment '求购ID',
  user_id           bigint(20)      default null               comment '用户ID',
  title             varchar(100)    default ''                 comment '求购标题',
  budget            decimal(10,2)   default null               comment '期望价格',
  description       varchar(500)    default ''                 comment '详细描述',
  contact_way       varchar(50)     default ''                 comment '联系方式',
  status            char(1)         default '0'                comment '状态（0发布中 1已完成 2已下架）',
  del_flag          char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  remark            varchar(500)    default null               comment '备注',
  primary key (demand_id)
) engine=innodb auto_increment=1 comment = '求购信息表';

-- ----------------------------
-- 修改评论表，支持求购评论
-- ----------------------------
alter table market_comment add column demand_id bigint(20) default null comment '求购ID' after goods_id;
