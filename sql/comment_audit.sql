-- =============================================
-- 评论审核模块数据库脚本
-- 执行时间: 2026-01-10
-- =============================================

-- 1. 创建敏感词表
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

-- 2. 评论表添加审核相关字段
ALTER TABLE market_comment 
    ADD COLUMN IF NOT EXISTS audit_user_id BIGINT DEFAULT NULL COMMENT '审核人ID',
    ADD COLUMN IF NOT EXISTS audit_time DATETIME DEFAULT NULL COMMENT '审核时间',
    ADD COLUMN IF NOT EXISTS audit_remark VARCHAR(500) DEFAULT '' COMMENT '审核备注',
    ADD COLUMN IF NOT EXISTS hit_words VARCHAR(500) DEFAULT '' COMMENT '命中的敏感词';

-- 3. 添加审核状态索引（如果不存在）
CREATE INDEX IF NOT EXISTS idx_comment_status ON market_comment(status);

-- 4. 插入常用敏感词示例数据
INSERT IGNORE INTO market_sensitive_word (word, word_type, is_enabled, create_time, remark) VALUES
('傻逼', 'abuse', '0', NOW(), '辱骂词汇'),
('垃圾', 'abuse', '0', NOW(), '辱骂词汇'),
('骗子', 'abuse', '0', NOW(), '辱骂词汇'),
('操你', 'abuse', '0', NOW(), '辱骂词汇'),
('滚蛋', 'abuse', '0', NOW(), '辱骂词汇'),
('白痴', 'abuse', '0', NOW(), '辱骂词汇'),
('智障', 'abuse', '0', NOW(), '辱骂词汇'),
('废物', 'abuse', '0', NOW(), '辱骂词汇');

-- 5. 敏感词管理菜单
-- 首先查询二手市场菜单ID，然后插入子菜单
-- 请手动执行以下SQL，将 {parent_id} 替换为实际的二手市场菜单ID
-- SELECT menu_id FROM sys_menu WHERE menu_name = '二手市场';
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, visible, status, perms, icon, create_time)
VALUES ('敏感词管理', (SELECT menu_id FROM (SELECT menu_id FROM sys_menu WHERE menu_name = '二手市场' LIMIT 1) AS tmp), 8, 'sensitiveWord', 'market/sensitiveWord/index', 'C', '0', '0', 'market:sensitiveWord:list', 'education', NOW());

-- 6. 评论审核菜单
INSERT INTO sys_menu (menu_name, parent_id, order_num, path, component, menu_type, visible, status, perms, icon, create_time)
VALUES ('评论审核', (SELECT menu_id FROM (SELECT menu_id FROM sys_menu WHERE menu_name = '二手市场' LIMIT 1) AS tmp), 9, 'commentAudit', 'market/comment/audit', 'C', '0', '0', 'market:comment:audit', 'form', NOW());

