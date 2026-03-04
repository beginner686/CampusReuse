-- 修复用户头像问题
-- 本脚本用于更新用户的头像字段，使其指向已上传的头像文件

-- 查询用户ID（根据用户名）
SELECT user_id, user_name, nick_name, avatar FROM sys_user WHERE user_name = 'lizizi' OR nick_name LIKE '%李子%' LIMIT 10;

-- 更新头像路径（选择要更新的用户和头像文件）
-- 注意：需要根据实际的用户ID和已上传的头像文件名来修改
-- UPDATE sys_user SET avatar = '/profile/avatar/2026/01/11/85ea9b212c0d44f7a0e40b9df7df4349.jpg' 
-- WHERE user_id = ?;  -- 请替换为实际的用户ID

-- 或者使用用户名更新
-- UPDATE sys_user SET avatar = '/profile/avatar/2026/01/11/85ea9b212c0d44f7a0e40b9df7df4349.jpg'
-- WHERE user_name = 'lizizi';
