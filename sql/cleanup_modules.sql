-- ============================================
-- 校园二手交易系统 - 模块精简清理脚本
-- 保留：通知公告、代码生成器、系统监控
-- 移除：定时任务、岗位管理、部门管理
-- 执行前请先备份数据库！
-- ============================================

-- 删除角色与菜单关联（待删除菜单）
DELETE FROM sys_role_menu WHERE menu_id IN (
    -- 部门管理及按钮
    103, 1016, 1017, 1018, 1019,
    -- 岗位管理及按钮
    104, 1020, 1021, 1022, 1023, 1024,
    -- 定时任务及按钮
    110, 1049, 1050, 1051, 1052, 1053, 1054,
    -- 若依官网
    4
);

-- 删除菜单数据（按钮级别）
DELETE FROM sys_menu WHERE menu_id IN (
    -- 部门管理按钮
    1016, 1017, 1018, 1019,
    -- 岗位管理按钮
    1020, 1021, 1022, 1023, 1024,
    -- 定时任务按钮
    1049, 1050, 1051, 1052, 1053, 1054
);

-- 删除菜单项（二级菜单）
DELETE FROM sys_menu WHERE menu_id IN (
    103,  -- 部门管理
    104,  -- 岗位管理
    110   -- 定时任务
);

-- 删除目录菜单（一级菜单）
DELETE FROM sys_menu WHERE menu_id IN (
    4   -- 若依官网
);

-- ============================================
-- 删除相关数据表
-- ============================================

-- 删除部门相关表
DROP TABLE IF EXISTS sys_role_dept;
DROP TABLE IF EXISTS sys_dept;

-- 删除岗位相关表
DROP TABLE IF EXISTS sys_user_post;
DROP TABLE IF EXISTS sys_post;

-- 删除定时任务相关表
DROP TABLE IF EXISTS sys_job_log;
DROP TABLE IF EXISTS sys_job;

-- 删除Quartz调度表（如果存在）
DROP TABLE IF EXISTS qrtz_fired_triggers;
DROP TABLE IF EXISTS qrtz_paused_trigger_grps;
DROP TABLE IF EXISTS qrtz_scheduler_state;
DROP TABLE IF EXISTS qrtz_locks;
DROP TABLE IF EXISTS qrtz_simple_triggers;
DROP TABLE IF EXISTS qrtz_simprop_triggers;
DROP TABLE IF EXISTS qrtz_cron_triggers;
DROP TABLE IF EXISTS qrtz_blob_triggers;
DROP TABLE IF EXISTS qrtz_triggers;
DROP TABLE IF EXISTS qrtz_job_details;
DROP TABLE IF EXISTS qrtz_calendars;

-- ============================================
-- 清理字典数据
-- ============================================

-- 删除定时任务相关字典数据
DELETE FROM sys_dict_data WHERE dict_type IN ('sys_job_status', 'sys_job_group');

-- 删除定时任务相关字典类型
DELETE FROM sys_dict_type WHERE dict_type IN ('sys_job_status', 'sys_job_group');

-- ============================================
-- 更新用户和角色数据
-- ============================================

-- 清空用户的部门ID字段
UPDATE sys_user SET dept_id = NULL;

-- 更新角色名称
UPDATE sys_role SET role_name = '系统管理员', remark = '系统管理员' WHERE role_id = 1;
UPDATE sys_role SET role_name = '学生', role_key = 'student', remark = '普通学生用户' WHERE role_id = 2;

-- ============================================
-- 完成提示
-- ============================================
SELECT '模块精简完成！保留了代码生成器和系统监控。请重启后端服务。' AS message;
