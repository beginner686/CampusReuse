-- =============================================
-- 订单表添加收货地址字段
-- =============================================

-- 添加收货人姓名字段
ALTER TABLE market_order ADD COLUMN IF NOT EXISTS receiver_name VARCHAR(64) DEFAULT '' COMMENT '收货人姓名';

-- 添加收货人电话字段
ALTER TABLE market_order ADD COLUMN IF NOT EXISTS receiver_phone VARCHAR(20) DEFAULT '' COMMENT '收货人电话';

-- 添加收货地址字段
ALTER TABLE market_order ADD COLUMN IF NOT EXISTS receiver_address VARCHAR(500) DEFAULT '' COMMENT '收货地址';

-- MySQL 5.x 兼容版本（如果上面的语句报错，执行下面的）
-- ALTER TABLE market_order ADD COLUMN receiver_name VARCHAR(64) DEFAULT '' COMMENT '收货人姓名';
-- ALTER TABLE market_order ADD COLUMN receiver_phone VARCHAR(20) DEFAULT '' COMMENT '收货人电话';
-- ALTER TABLE market_order ADD COLUMN receiver_address VARCHAR(500) DEFAULT '' COMMENT '收货地址';
