-- 插入商品大厅相关菜单（前台用户菜单）
-- 请先查询您的 "校园二手交易" 菜单ID，假设为 2000

-- 首先查一下现有的校园二手交易菜单ID
-- SELECT menu_id FROM sys_menu WHERE menu_name = '校园二手交易';

-- 假设校园二手交易的menu_id是2000，以下是子菜单插入语句

-- 商品浏览菜单（目录）
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) 
VALUES ('商品浏览', 0, 1, 'mall', NULL, 1, 0, 'M', '0', '0', '', 'shopping', 'admin', NOW(), '商品大厅目录');

-- 获取刚插入的menu_id（商品浏览目录）
SET @mall_menu_id = LAST_INSERT_ID();

-- 商品列表子菜单
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) 
VALUES ('商品列表', @mall_menu_id, 1, 'list', 'market/goods/list', 1, 0, 'C', '0', '0', 'mall:goods:list', 'list', 'admin', NOW(), '商品浏览列表');

-- 求购大厅菜单（目录）
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) 
VALUES ('求购大厅', 0, 2, 'demand', NULL, 1, 0, 'M', '0', '0', '', 'documentation', 'admin', NOW(), '求购大厅目录');

-- 获取刚插入的menu_id（求购大厅目录）
SET @demand_menu_id = LAST_INSERT_ID();

-- 求购列表子菜单
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) 
VALUES ('求购列表', @demand_menu_id, 1, 'list', 'market/demand/list', 1, 0, 'C', '0', '0', 'demand:list', 'list', 'admin', NOW(), '求购浏览列表');
