-- =============================================
-- 评论模块升级脚本 - 添加子回复支持
-- 执行时间: 2026-01-09
-- =============================================

-- 添加被回复用户ID字段（用于@回复某人场景）
ALTER TABLE market_comment ADD COLUMN IF NOT EXISTS reply_user_id BIGINT DEFAULT NULL COMMENT '被回复用户ID';

-- 添加索引优化查询性能
-- 索引：parent_id 用于快速查询子回复
CREATE INDEX IF NOT EXISTS idx_comment_parent_id ON market_comment(parent_id);

-- 索引：goods_id 用于商品评论查询
CREATE INDEX IF NOT EXISTS idx_comment_goods_id ON market_comment(goods_id);

-- 索引：demand_id 用于求购留言查询
CREATE INDEX IF NOT EXISTS idx_comment_demand_id ON market_comment(demand_id);

-- 索引：user_id 用于用户评论查询
CREATE INDEX IF NOT EXISTS idx_comment_user_id ON market_comment(user_id);

-- =============================================
-- 示例数据（可选执行）
-- =============================================

-- 商品1的主评论
INSERT INTO market_comment (goods_id, demand_id, user_id, parent_id, reply_user_id, content, rating, like_count, status, del_flag, create_time) VALUES
(1, 0, 2, 0, NULL, '这个商品质量很好，推荐购买！', 5, 10, '0', '0', NOW()),
(1, 0, 3, 0, NULL, '价格实惠，性价比很高', 4, 5, '0', '0', NOW());

-- 针对第一条主评论的回复（假设主评论ID为1）
-- INSERT INTO market_comment (goods_id, demand_id, user_id, parent_id, reply_user_id, content, rating, like_count, status, del_flag, create_time) VALUES
-- (1, 0, 4, 1, 2, '同意楼主的观点', NULL, 2, '0', '0', NOW()),
-- (1, 0, 5, 1, 4, '我也觉得很好用', NULL, 1, '0', '0', NOW());

-- 求购1的主评论
INSERT INTO market_comment (goods_id, demand_id, user_id, parent_id, reply_user_id, content, rating, like_count, status, del_flag, create_time) VALUES
(0, 1, 3, 0, NULL, '我有一个可以出，私聊', NULL, 3, '0', '0', NOW());
