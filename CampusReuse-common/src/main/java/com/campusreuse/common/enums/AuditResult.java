package com.campusreuse.common.enums;

/**
 * AI 审核结果枚举
 * 
 * @author campusreuse
 */
public enum AuditResult {
    /**
     * 合规，直接通过
     */
    PASS,

    /**
     * 违规，自动驳回
     */
    REJECT,

    /**
     * 疑似或审核失败，转人工审核
     */
    MANUAL
}
