-- 修复求购管理菜单的路由地址和组件路径
-- 避免与求购大厅的路由冲突

UPDATE sys_menu 
SET path = 'demandManage', 
    component = 'market/demandManage/index',
    route_name = 'DemandManage'
WHERE menu_name = '求购管理';
