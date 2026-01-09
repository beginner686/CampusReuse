-- 修复 'Unknown column trade_type' 错误
-- 请在数据库中执行以下 SQL 语句以添加缺失的字段

ALTER TABLE market_order ADD COLUMN trade_type CHAR(1) DEFAULT '0' COMMENT '交易方式(0=快递,1=自提/面交)';
ALTER TABLE market_order ADD COLUMN meet_location VARCHAR(200) DEFAULT '' COMMENT '约定见面地点';
ALTER TABLE market_order ADD COLUMN meet_time DATETIME COMMENT '约定见面时间';
ALTER TABLE market_order ADD COLUMN is_commented CHAR(1) DEFAULT '0' COMMENT '是否已评价(0=否,1=是)';
ALTER TABLE market_order ADD COLUMN version INT DEFAULT 1 COMMENT '乐观锁版本号';
ALTER TABLE market_order ADD COLUMN tracking_no VARCHAR(64) DEFAULT '' COMMENT '物流单号';
