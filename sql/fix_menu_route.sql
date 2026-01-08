-- 修复商品列表菜单路由配置
-- 若依动态路由需要正确的path和component配置

-- 首先查看现有菜单配置
-- SELECT * FROM sys_menu WHERE menu_name LIKE '%商品%';

-- 更新商品列表菜单（假设在"校园二手交易"下面）
-- 需要将path配置为完整路径，component指向正确的Vue组件

-- 方法1：更新现有菜单
UPDATE sys_menu 
SET path = 'goods/list', 
    component = 'market/goods/list',
    perms = 'mall:goods:list'
WHERE menu_name = '商品列表' AND component = 'market/goods/list';

-- 如果商品列表不存在，创建完整的菜单结构：

-- 先查询"校园二手交易"的menu_id
-- SELECT menu_id FROM sys_menu WHERE menu_name = '校园二手交易';
-- 假设结果是 2000

-- 删除可能错误的商品列表菜单
-- DELETE FROM sys_menu WHERE menu_name = '商品列表';

-- 重新插入正确配置的商品列表菜单（将parent_id替换为实际的校园二手交易menu_id）
-- INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) 
-- VALUES ('商品列表', 2000, 1, 'goods-list', 'market/goods/list', 1, 0, 'C', '0', '0', 'mall:goods:list', 'list', 'admin', NOW(), '商品浏览列表');

-- 商品详情页面（隐藏菜单）
-- INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) 
-- VALUES ('商品详情', 2000, 2, 'goods-detail/:goodsId', 'market/goods/detail', 1, 0, 'C', '1', '0', 'mall:goods:query', '', 'admin', NOW(), '商品详情页面');
