-- 修复缺失的系统关联表
-- 由于精简了部门和岗位模块，以下关联表需要存在（即使为空）以避免SQL错误

-- 用户岗位关联表
DROP TABLE IF EXISTS sys_user_post;
CREATE TABLE sys_user_post (
  user_id bigint NOT NULL COMMENT '用户ID',
  post_id bigint NOT NULL COMMENT '岗位ID',
  PRIMARY KEY (user_id, post_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户与岗位关联表';

-- 角色部门关联表
DROP TABLE IF EXISTS sys_role_dept;
CREATE TABLE sys_role_dept (
  role_id bigint NOT NULL COMMENT '角色ID',
  dept_id bigint NOT NULL COMMENT '部门ID',
  PRIMARY KEY (role_id, dept_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色和部门关联表';
