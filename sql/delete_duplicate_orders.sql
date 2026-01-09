-- =============================================
-- 删除重复订单SQL
-- 保留每个商品+买家组合中最早创建的订单，删除其他重复的未支付订单
-- =============================================

-- 查看重复订单（执行删除前先查看）
SELECT goods_id, buyer_id, COUNT(*) as order_count, GROUP_CONCAT(order_id) as order_ids
FROM market_order 
WHERE del_flag = '0' AND order_status = '0'  -- 只处理待付款订单
GROUP BY goods_id, buyer_id
HAVING COUNT(*) > 1;

-- 删除重复订单（保留每组中order_id最小的那条）
DELETE FROM market_order 
WHERE del_flag = '0' 
AND order_status = '0'  -- 只删除待付款状态的重复订单
AND order_id NOT IN (
    SELECT min_id FROM (
        SELECT MIN(order_id) as min_id 
        FROM market_order 
        WHERE del_flag = '0' AND order_status = '0'
        GROUP BY goods_id, buyer_id
    ) AS keep_orders
);

-- 或者使用软删除（更安全）
-- UPDATE market_order SET del_flag = '2', remark = '重复订单清理' 
-- WHERE del_flag = '0' 
-- AND order_status = '0'
-- AND order_id NOT IN (
--     SELECT min_id FROM (
--         SELECT MIN(order_id) as min_id 
--         FROM market_order 
--         WHERE del_flag = '0' AND order_status = '0'
--         GROUP BY goods_id, buyer_id
--     ) AS keep_orders
-- );
