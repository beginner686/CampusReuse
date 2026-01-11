-- ==============================================================
-- 校园二手交易系统 - 数据库性能优化脚本 (DBA 审计建议)
-- ==============================================================

-- 1. [优化] 为订单表添加联合索引
-- 场景：用户中心查询“我的订单”或“售出记录”时，通常伴随 order_status 过滤。
-- 单列索引在过滤性不强时（如待付款订单多）效率较低，联合索引可实现 Index Condition Pushdown。
ALTER TABLE market_order ADD INDEX idx_order_buyer_status (buyer_id, order_status);
ALTER TABLE market_order ADD INDEX idx_order_seller_status (seller_id, order_status);

-- 2. [优化] 为商品大厅查询添加高覆盖率联合索引
-- 场景：selectGoodsMallList 接口同时过滤 del_flag, goods_status, audit_status 并按 create_time 排序。
-- 现有的分列索引无法在排序时复用。次索引可直接命中热区数据。
ALTER TABLE market_goods ADD INDEX idx_goods_mall_query (goods_status, audit_status, category_id, create_time DESC);

-- 3. [加固] 提高订单号检索效率
-- 虽然 order_no 有唯一索引，但在涉及状态过滤时，组合索引更稳。
ALTER TABLE market_order ADD INDEX idx_order_no_status (order_no, order_status);

-- 4. [维护] 字段类型一致性检查
-- 确认 market_goods 中的 price 和 total_amount 已统一为 decimal(10,2)，防止浮点数计算精度丢失。
-- (已检查 campus_market.sql，基本定义正确，建议增加非空约束以避免 NPE)
ALTER TABLE market_goods MODIFY price decimal(10,2) NOT NULL DEFAULT 0.00;
ALTER TABLE market_order MODIFY total_amount decimal(10,2) NOT NULL DEFAULT 0.00;

-- ==============================================================
-- ⚠️ 慢查询预警与优化建议：
-- 1. 标题搜索模糊查询：g.goods_title like concat('%', #{goodsTitle}, '%')
--    - 风险：左模糊查询导致 idx_goods_title (如果存在) 失效。
--    - 建议：如果商品量级突破 10w，建议开启 MySQL FULLTEXT 全文索引或接入 Elasticsearch。
-- 2. 软删除过滤：g.del_flag = '0'
--    - 风险：del_flag 区分度极低。建议在所有联合索引中尽量不强制包含 del_flag，
--      除非它是查询条件的第一位。目前将其置于索引后部或通过单列索引过滤。
-- ==============================================================
