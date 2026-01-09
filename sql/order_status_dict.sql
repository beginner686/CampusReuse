-- =============================================
-- 新增订单状态字典（market_order_status）
-- 执行前请确保数据库中没有重复数据
-- =============================================

-- 1. 先添加字典类型
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
VALUES ('订单状态', 'market_order_status', '0', 'admin', NOW(), '二手市场订单状态');

-- 2. 添加字典数据
INSERT INTO sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
VALUES 
(1, '待付款', '0', 'market_order_status', '', 'warning', 'N', '0', 'admin', NOW(), '待付款'),
(2, '待发货', '1', 'market_order_status', '', 'primary', 'N', '0', 'admin', NOW(), '待发货'),
(3, '待收货', '2', 'market_order_status', '', 'info', 'N', '0', 'admin', NOW(), '待收货'),
(4, '已完成', '3', 'market_order_status', '', 'success', 'N', '0', 'admin', NOW(), '已完成'),
(5, '已取消', '4', 'market_order_status', '', 'info', 'N', '0', 'admin', NOW(), '已取消'),
(6, '退款中', '5', 'market_order_status', '', 'warning', 'N', '0', 'admin', NOW(), '退款中'),
(7, '已退款', '6', 'market_order_status', '', 'danger', 'N', '0', 'admin', NOW(), '已退款');
