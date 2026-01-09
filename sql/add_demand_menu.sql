-- =============================================
-- 添加求购管理菜单到校园二手交易菜单下
-- =============================================

-- 查询校园二手交易的菜单ID（假设为 2000，请根据实际情况调整）
-- 如果不知道ID，可以先执行：SELECT menu_id FROM sys_menu WHERE menu_name = '校园二手交易';

-- 添加求购管理菜单（parent_id需要改为校园二手交易的menu_id）
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES ('求购管理', 2000, 4, 'demand', 'market/demand/index', NULL, 'MarketDemand', 1, 0, 'C', '0', '0', 'market:demand:list', 'documentation', 'admin', NOW(), '求购信息管理菜单');

-- 获取刚插入菜单的ID
SET @demand_menu_id = LAST_INSERT_ID();

-- 添加求购管理的按钮权限
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, query, route_name, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark)
VALUES 
('求购查询', @demand_menu_id, 1, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'market:demand:query', '#', 'admin', NOW(), ''),
('求购新增', @demand_menu_id, 2, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'market:demand:add', '#', 'admin', NOW(), ''),
('求购修改', @demand_menu_id, 3, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'market:demand:edit', '#', 'admin', NOW(), ''),
('求购删除', @demand_menu_id, 4, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'market:demand:remove', '#', 'admin', NOW(), ''),
('求购导出', @demand_menu_id, 5, '', NULL, NULL, '', 1, 0, 'F', '0', '0', 'market:demand:export', '#', 'admin', NOW(), '');
