-- =============================================
-- 评论模块简化脚本
-- 执行时间: 2026-01-10
-- 说明: 移除审核功能，改为敏感词直接拦截
-- =============================================

-- 1. 删除评论审核菜单
DELETE FROM sys_menu WHERE menu_name = '评论审核' AND path = 'commentAudit';

-- 2. 删除评论表中的审核相关字段（可选，保留不影响功能）
-- 如果之前添加了这些字段，可以删除：
-- ALTER TABLE market_comment DROP COLUMN audit_user_id;
-- ALTER TABLE market_comment DROP COLUMN audit_time;
-- ALTER TABLE market_comment DROP COLUMN audit_remark;
-- ALTER TABLE market_comment DROP COLUMN hit_words;

-- 3. 将所有待审核状态的评论改为正常状态（如有）
UPDATE market_comment SET status = '0' WHERE status = '1';

-- 4. 确保敏感词表存在
CREATE TABLE IF NOT EXISTS market_sensitive_word (
    word_id      BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '敏感词ID',
    word         VARCHAR(100) NOT NULL COMMENT '敏感词',
    word_type    VARCHAR(20) DEFAULT 'common' COMMENT '类型(common普通/porn涉黄/politics政治/abuse辱骂)',
    replace_char VARCHAR(10) DEFAULT '***' COMMENT '替换字符',
    is_enabled   CHAR(1) DEFAULT '0' COMMENT '是否启用(0启用 1停用)',
    create_by    VARCHAR(64) DEFAULT '' COMMENT '创建者',
    create_time  DATETIME COMMENT '创建时间',
    update_by    VARCHAR(64) DEFAULT '' COMMENT '更新者',
    update_time  DATETIME COMMENT '更新时间',
    remark       VARCHAR(500) DEFAULT '' COMMENT '备注',
    UNIQUE KEY uk_word (word)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='敏感词表';

-- 5. 插入敏感词示例数据（如果不存在）
INSERT IGNORE INTO market_sensitive_word (word, word_type, is_enabled, create_time, remark) VALUES
('傻逼', 'abuse', '0', NOW(), '辱骂词汇'),
('垃圾', 'abuse', '0', NOW(), '辱骂词汇'),
('骗子', 'abuse', '0', NOW(), '辱骂词汇'),
('操你', 'abuse', '0', NOW(), '辱骂词汇'),
('滚蛋', 'abuse', '0', NOW(), '辱骂词汇'),
('白痴', 'abuse', '0', NOW(), '辱骂词汇'),
('智障', 'abuse', '0', NOW(), '辱骂词汇'),
('废物', 'abuse', '0', NOW(), '辱骂词汇');

-- 6. 确保敏感词管理菜单存在（使用正确的父菜单名称）
INSERT IGNORE INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, visible, status, perms, icon, create_time)
SELECT '敏感词管理', menu_id, 8, 'sensitiveWord', 'market/sensitiveWord/index', 'C', '0', '0', 'market:sensitiveWord:list', 'education', NOW()
FROM sys_menu WHERE menu_name = '校园二手交易' LIMIT 1;
