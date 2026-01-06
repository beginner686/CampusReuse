-- ----------------------------
-- 校园二手交易系统菜单SQL
-- ----------------------------

-- 先删除可能存在的菜单数据（避免重复插入）
-- 注意：需要先删除角色菜单关联，再删除菜单
DELETE FROM sys_role_menu WHERE menu_id >= 2000 AND menu_id < 2100;
DELETE FROM sys_menu WHERE menu_id >= 2000 AND menu_id < 2100;

-- 校园二手交易管理（父菜单）
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2000, '校园二手交易', 0, 5, 'market', NULL, 1, 0, 'M', '0', '0', '', 'shopping', 'admin', sysdate(), '', NULL, '校园二手交易管理目录');

-- 商品管理
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2001, '商品管理', 2000, 1, 'goods', 'market/goods/index', 1, 0, 'C', '0', '0', 'market:goods:list', 'goods', 'admin', sysdate(), '', NULL, '商品管理菜单');

-- 商品查询
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2002, '商品查询', 2001, 1, '', '', 1, 0, 'F', '0', '0', 'market:goods:query', '#', 'admin', sysdate(), '', NULL, '');

-- 商品新增
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2003, '商品新增', 2001, 2, '', '', 1, 0, 'F', '0', '0', 'market:goods:add', '#', 'admin', sysdate(), '', NULL, '');

-- 商品修改
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2004, '商品修改', 2001, 3, '', '', 1, 0, 'F', '0', '0', 'market:goods:edit', '#', 'admin', sysdate(), '', NULL, '');

-- 商品删除
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2005, '商品删除', 2001, 4, '', '', 1, 0, 'F', '0', '0', 'market:goods:remove', '#', 'admin', sysdate(), '', NULL, '');

-- 商品导出
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2006, '商品导出', 2001, 5, '', '', 1, 0, 'F', '0', '0', 'market:goods:export', '#', 'admin', sysdate(), '', NULL, '');

-- 商品审核
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2007, '商品审核', 2001, 6, '', '', 1, 0, 'F', '0', '0', 'market:goods:audit', '#', 'admin', sysdate(), '', NULL, '');

-- 订单管理
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2010, '订单管理', 2000, 2, 'order', 'market/order/index', 1, 0, 'C', '0', '0', 'market:order:list', 'order', 'admin', sysdate(), '', NULL, '订单管理菜单');

-- 订单查询
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2011, '订单查询', 2010, 1, '', '', 1, 0, 'F', '0', '0', 'market:order:query', '#', 'admin', sysdate(), '', NULL, '');

-- 订单新增
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2012, '订单新增', 2010, 2, '', '', 1, 0, 'F', '0', '0', 'market:order:add', '#', 'admin', sysdate(), '', NULL, '');

-- 订单修改
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2017, '订单修改', 2010, 3, '', '', 1, 0, 'F', '0', '0', 'market:order:edit', '#', 'admin', sysdate(), '', NULL, '');

-- 订单删除
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2013, '订单删除', 2010, 4, '', '', 1, 0, 'F', '0', '0', 'market:order:remove', '#', 'admin', sysdate(), '', NULL, '');

-- 订单导出
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2014, '订单导出', 2010, 5, '', '', 1, 0, 'F', '0', '0', 'market:order:export', '#', 'admin', sysdate(), '', NULL, '');

-- 订单发货
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2015, '订单发货', 2010, 6, '', '', 1, 0, 'F', '0', '0', 'market:order:ship', '#', 'admin', sysdate(), '', NULL, '');

-- 订单退款
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2016, '订单退款', 2010, 7, '', '', 1, 0, 'F', '0', '0', 'market:order:refund', '#', 'admin', sysdate(), '', NULL, '');

-- 评论管理
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2020, '评论管理', 2000, 3, 'comment', 'market/comment/index', 1, 0, 'C', '0', '0', 'market:comment:list', 'comment', 'admin', sysdate(), '', NULL, '评论管理菜单');

-- 评论查询
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2021, '评论查询', 2020, 1, '', '', 1, 0, 'F', '0', '0', 'market:comment:query', '#', 'admin', sysdate(), '', NULL, '');

-- 评论新增
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2022, '评论新增', 2020, 2, '', '', 1, 0, 'F', '0', '0', 'market:comment:add', '#', 'admin', sysdate(), '', NULL, '');

-- 评论修改
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2023, '评论修改', 2020, 3, '', '', 1, 0, 'F', '0', '0', 'market:comment:edit', '#', 'admin', sysdate(), '', NULL, '');

-- 评论删除
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2024, '评论删除', 2020, 4, '', '', 1, 0, 'F', '0', '0', 'market:comment:remove', '#', 'admin', sysdate(), '', NULL, '');

-- 评论导出
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2025, '评论导出', 2020, 5, '', '', 1, 0, 'F', '0', '0', 'market:comment:export', '#', 'admin', sysdate(), '', NULL, '');

-- 公告管理
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2030, '公告管理', 2000, 4, 'notice', 'market/notice/index', 1, 0, 'C', '0', '0', 'market:notice:list', 'message', 'admin', sysdate(), '', NULL, '公告管理菜单');

-- 公告查询
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2031, '公告查询', 2030, 1, '', '', 1, 0, 'F', '0', '0', 'market:notice:query', '#', 'admin', sysdate(), '', NULL, '');

-- 公告新增
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2032, '公告新增', 2030, 2, '', '', 1, 0, 'F', '0', '0', 'market:notice:add', '#', 'admin', sysdate(), '', NULL, '');

-- 公告修改
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2033, '公告修改', 2030, 3, '', '', 1, 0, 'F', '0', '0', 'market:notice:edit', '#', 'admin', sysdate(), '', NULL, '');

-- 公告删除
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2034, '公告删除', 2030, 4, '', '', 1, 0, 'F', '0', '0', 'market:notice:remove', '#', 'admin', sysdate(), '', NULL, '');

-- 公告导出
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2035, '公告导出', 2030, 5, '', '', 1, 0, 'F', '0', '0', 'market:notice:export', '#', 'admin', sysdate(), '', NULL, '');

-- 分类管理（可选，如果需要单独管理分类）
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2040, '分类管理', 2000, 5, 'category', 'market/category/index', 1, 0, 'C', '0', '0', 'market:category:list', 'tree', 'admin', sysdate(), '', NULL, '分类管理菜单');

-- 分类查询
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2041, '分类查询', 2040, 1, '', '', 1, 0, 'F', '0', '0', 'market:category:query', '#', 'admin', sysdate(), '', NULL, '');

-- 分类新增
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2042, '分类新增', 2040, 2, '', '', 1, 0, 'F', '0', '0', 'market:category:add', '#', 'admin', sysdate(), '', NULL, '');

-- 分类修改
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2043, '分类修改', 2040, 3, '', '', 1, 0, 'F', '0', '0', 'market:category:edit', '#', 'admin', sysdate(), '', NULL, '');

-- 分类删除
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2044, '分类删除', 2040, 4, '', '', 1, 0, 'F', '0', '0', 'market:category:remove', '#', 'admin', sysdate(), '', NULL, '');

-- 分类导出
INSERT INTO sys_menu(menu_id, menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark) 
VALUES(2045, '分类导出', 2040, 5, '', '', 1, 0, 'F', '0', '0', 'market:category:export', '#', 'admin', sysdate(), '', NULL, '');

-- ----------------------------
-- 将菜单分配给管理员角色（role_id=1）
-- ----------------------------
INSERT INTO sys_role_menu(role_id, menu_id)
SELECT 1, menu_id FROM sys_menu WHERE menu_id >= 2000 AND menu_id < 2100;

