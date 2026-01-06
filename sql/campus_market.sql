-- ----------------------------
-- 校园二手交易系统数据库表结构
-- ----------------------------

-- ----------------------------
-- 1、商品分类表
-- ----------------------------
drop table if exists market_category;
create table market_category (
  category_id        bigint(20)      not null auto_increment    comment '分类ID',
  category_name      varchar(50)     not null                   comment '分类名称',
  parent_id          bigint(20)      default 0                  comment '父分类ID',
  order_num          int(4)          default 0                  comment '显示顺序',
  icon              varchar(100)     default ''                 comment '分类图标',
  status            char(1)         default '0'                comment '状态（0正常 1停用）',
  del_flag          char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  remark            varchar(500)     default null               comment '备注',
  primary key (category_id)
) engine=innodb auto_increment=1 comment = '商品分类表';

-- 初始化分类数据
insert into market_category(category_id, category_name, parent_id, order_num, icon, status, del_flag, create_by, create_time, update_by, update_time, remark) 
values(1, '书籍教材', 0, 1, '', '0', '0', 'admin', sysdate(), '', null, '各类教材、参考书');
insert into market_category(category_id, category_name, parent_id, order_num, icon, status, del_flag, create_by, create_time, update_by, update_time, remark) 
values(2, '电子产品', 0, 2, '', '0', '0', 'admin', sysdate(), '', null, '手机、电脑、数码产品');
insert into market_category(category_id, category_name, parent_id, order_num, icon, status, del_flag, create_by, create_time, update_by, update_time, remark) 
values(3, '生活用品', 0, 3, '', '0', '0', 'admin', sysdate(), '', null, '日用品、收纳、装饰');
insert into market_category(category_id, category_name, parent_id, order_num, icon, status, del_flag, create_by, create_time, update_by, update_time, remark) 
values(4, '服饰鞋帽', 0, 4, '', '0', '0', 'admin', sysdate(), '', null, '服装、鞋子、配饰');
insert into market_category(category_id, category_name, parent_id, order_num, icon, status, del_flag, create_by, create_time, update_by, update_time, remark) 
values(5, '体育用品', 0, 5, '', '0', '0', 'admin', sysdate(), '', null, '运动器材、健身用品');
insert into market_category(category_id, category_name, parent_id, order_num, icon, status, del_flag, create_by, create_time, update_by, update_time, remark) 
values(6, '其他', 0, 6, '', '0', '0', 'admin', sysdate(), '', null, '其他物品');

-- ----------------------------
-- 2、商品表
-- ----------------------------
drop table if exists market_goods;
create table market_goods (
  goods_id           bigint(20)      not null auto_increment    comment '商品ID',
  goods_title        varchar(200)    not null                   comment '商品标题',
  goods_desc         text                                       comment '商品描述',
  category_id        bigint(20)      not null                   comment '分类ID',
  price              decimal(10,2)   not null                   comment '商品价格',
  original_price     decimal(10,2)   default null               comment '原价',
  images             text                                       comment '商品图片(多张,逗号分隔)',
  seller_id          bigint(20)      not null                   comment '卖家ID',
  goods_status       char(1)         default '0'                comment '商品状态（0在售 1已售 2下架）',
  view_count         int(11)         default 0                 comment '浏览次数',
  favorite_count     int(11)         default 0                 comment '收藏次数',
  contact_way        varchar(100)    default ''                 comment '联系方式',
  location           varchar(200)    default ''                 comment '交易地点',
  is_new             char(1)         default '1'                comment '是否新品（0否 1是）',
  del_flag           char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  audit_status       char(1)         default '0'                comment '审核状态（0待审核 1已通过 2已拒绝）',
  audit_remark       varchar(500)    default null               comment '审核备注',
  create_by          varchar(64)     default ''                 comment '创建者',
  create_time        datetime                                   comment '创建时间',
  update_by          varchar(64)     default ''                 comment '更新者',
  update_time        datetime                                   comment '更新时间',
  remark             varchar(500)    default null               comment '备注',
  primary key (goods_id),
  key idx_category_id (category_id),
  key idx_seller_id (seller_id),
  key idx_goods_status (goods_status),
  key idx_audit_status (audit_status),
  key idx_create_time (create_time)
) engine=innodb auto_increment=1 comment = '商品表';

-- ----------------------------
-- 3、购物车表
-- ----------------------------
drop table if exists market_cart;
create table market_cart (
  cart_id            bigint(20)      not null auto_increment    comment '购物车ID',
  user_id            bigint(20)      not null                   comment '用户ID',
  goods_id           bigint(20)      not null                   comment '商品ID',
  quantity           int(11)         default 1                  comment '数量',
  del_flag           char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by          varchar(64)     default ''                 comment '创建者',
  create_time        datetime                                   comment '创建时间',
  update_by          varchar(64)     default ''                 comment '更新者',
  update_time        datetime                                   comment '更新时间',
  primary key (cart_id),
  unique key uk_user_goods (user_id, goods_id, del_flag),
  key idx_user_id (user_id),
  key idx_goods_id (goods_id)
) engine=innodb auto_increment=1 comment = '购物车表';

-- ----------------------------
-- 4、订单表
-- ----------------------------
drop table if exists market_order;
create table market_order (
  order_id           bigint(20)      not null auto_increment    comment '订单ID',
  order_no           varchar(64)     not null                   comment '订单编号',
  buyer_id           bigint(20)      not null                   comment '买家ID',
  seller_id          bigint(20)      not null                   comment '卖家ID',
  goods_id           bigint(20)      not null                   comment '商品ID',
  goods_title        varchar(200)    default ''                 comment '商品标题(快照)',
  goods_image        varchar(200)    default ''                 comment '商品图片(快照)',
  price              decimal(10,2)   not null                   comment '订单价格',
  quantity           int(11)         default 1                  comment '数量',
  total_amount       decimal(10,2)   not null                   comment '订单总金额',
  order_status       char(1)         default '0'                comment '订单状态（0待付款 1待发货 2待收货 3已完成 4已取消 5退款中 6已退款）',
  pay_status         char(1)         default '0'                comment '支付状态（0未支付 1已支付）',
  pay_time           datetime        default null               comment '支付时间',
  pay_way            varchar(20)     default ''                 comment '支付方式',
  receiver_name      varchar(50)     default ''                 comment '收货人姓名',
  receiver_phone     varchar(20)     default ''                 comment '收货人电话',
  receiver_address   varchar(200)    default ''                 comment '收货地址',
  ship_time          datetime        default null               comment '发货时间',
  receive_time       datetime        default null               comment '收货时间',
  cancel_reason      varchar(500)    default null               comment '取消原因',
  refund_reason      varchar(500)    default null               comment '退款原因',
  del_flag           char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by          varchar(64)     default ''                 comment '创建者',
  create_time        datetime                                   comment '创建时间',
  update_by          varchar(64)     default ''                 comment '更新者',
  update_time        datetime                                   comment '更新时间',
  remark             varchar(500)    default null               comment '备注',
  primary key (order_id),
  unique key uk_order_no (order_no),
  key idx_buyer_id (buyer_id),
  key idx_seller_id (seller_id),
  key idx_goods_id (goods_id),
  key idx_order_status (order_status),
  key idx_create_time (create_time)
) engine=innodb auto_increment=1 comment = '订单表';

-- ----------------------------
-- 5、评论表
-- ----------------------------
drop table if exists market_comment;
create table market_comment (
  comment_id         bigint(20)      not null auto_increment    comment '评论ID',
  goods_id           bigint(20)      not null                   comment '商品ID',
  user_id            bigint(20)      not null                   comment '用户ID',
  parent_id          bigint(20)      default 0                  comment '父评论ID（0为顶级评论）',
  content            text            not null                   comment '评论内容',
  rating             int(1)          default 5                 comment '评分（1-5星）',
  images             varchar(500)    default null               comment '评论图片',
  like_count         int(11)         default 0                 comment '点赞数',
  status             char(1)         default '0'                comment '状态（0正常 1删除）',
  del_flag           char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by          varchar(64)     default ''                 comment '创建者',
  create_time        datetime                                   comment '创建时间',
  update_by          varchar(64)     default ''                 comment '更新者',
  update_time        datetime                                   comment '更新时间',
  primary key (comment_id),
  key idx_goods_id (goods_id),
  key idx_user_id (user_id),
  key idx_parent_id (parent_id),
  key idx_create_time (create_time)
) engine=innodb auto_increment=1 comment = '评论表';

-- ----------------------------
-- 6、公告表
-- ----------------------------
drop table if exists market_notice;
create table market_notice (
  notice_id          bigint(20)      not null auto_increment    comment '公告ID',
  notice_title       varchar(200)    not null                   comment '公告标题',
  notice_content     text            not null                   comment '公告内容',
  notice_type        char(1)         default '1'                comment '公告类型（1通知 2公告）',
  status             char(1)         default '0'                comment '状态（0正常 1关闭）',
  view_count         int(11)         default 0                 comment '浏览次数',
  is_top             char(1)         default '0'                comment '是否置顶（0否 1是）',
  del_flag           char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by          varchar(64)     default ''                 comment '创建者',
  create_time        datetime                                   comment '创建时间',
  update_by          varchar(64)     default ''                 comment '更新者',
  update_time        datetime                                   comment '更新时间',
  remark             varchar(500)    default null               comment '备注',
  primary key (notice_id),
  key idx_notice_type (notice_type),
  key idx_status (status),
  key idx_is_top (is_top),
  key idx_create_time (create_time)
) engine=innodb auto_increment=1 comment = '公告表';

-- ----------------------------
-- 7、收藏表
-- ----------------------------
drop table if exists market_favorite;
create table market_favorite (
  favorite_id        bigint(20)      not null auto_increment    comment '收藏ID',
  user_id            bigint(20)      not null                   comment '用户ID',
  goods_id           bigint(20)      not null                   comment '商品ID',
  del_flag           char(1)         default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by          varchar(64)     default ''                 comment '创建者',
  create_time        datetime                                   comment '创建时间',
  update_by          varchar(64)     default ''                 comment '更新者',
  update_time        datetime                                   comment '更新时间',
  primary key (favorite_id),
  unique key uk_user_goods (user_id, goods_id, del_flag),
  key idx_user_id (user_id),
  key idx_goods_id (goods_id)
) engine=innodb auto_increment=1 comment = '收藏表';

-- ----------------------------
-- 8、订单评价表（订单和评论关联，用于标记订单是否已评价）
-- ----------------------------
drop table if exists market_order_comment;
create table market_order_comment (
  id                 bigint(20)      not null auto_increment    comment 'ID',
  order_id           bigint(20)      not null                   comment '订单ID',
  comment_id         bigint(20)      not null                   comment '评论ID',
  comment_type       char(1)         default '1'                comment '评价类型（1买家评价 2卖家评价）',
  create_time        datetime                                   comment '创建时间',
  primary key (id),
  unique key uk_order_comment (order_id, comment_type),
  key idx_order_id (order_id),
  key idx_comment_id (comment_id)
) engine=innodb auto_increment=1 comment = '订单评价关联表';

