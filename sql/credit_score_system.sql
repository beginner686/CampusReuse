-- 1. Add credit_score column to sys_user
ALTER TABLE sys_user ADD COLUMN credit_score INT DEFAULT 80 COMMENT '校园信用分';

-- 2. Create sys_credit_log table
DROP TABLE IF EXISTS sys_credit_log;
CREATE TABLE sys_credit_log (
  log_id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  user_id BIGINT(20) NOT NULL COMMENT '用户ID',
  type VARCHAR(50) DEFAULT '' COMMENT '变动类型 (ORDER_COMPLETE, GET_GOOD_COMMENT, GET_BAD_COMMENT, VIOLATION_CANCEL)',
  score_change INT(11) NOT NULL COMMENT '变动分数 (正数为加，负数为减)',
  reason VARCHAR(255) DEFAULT '' COMMENT '变动原因',
  ref_id BIGINT(20) DEFAULT NULL COMMENT '关联ID (订单ID或评论ID)',
  create_time DATETIME DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (log_id)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='信用分变动日志表';

-- Optional: Initial data reset for existing users
UPDATE sys_user SET credit_score = 80 WHERE credit_score IS NULL;
