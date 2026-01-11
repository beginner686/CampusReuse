package com.campusreuse.market.utils;

import com.campusreuse.common.ai.IAIService;
import com.campusreuse.common.enums.AuditResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * AI 自动审核助手类
 * 负责调用 LLM 执行大模型驱动的内容合规性检查（敏感词、违禁品等）
 * 符合学术规范的内容过滤模块实现
 * 
 * @author campusreuse
 */
@Component
public class AIAuditHelper {
    private static final Logger log = LoggerFactory.getLogger(AIAuditHelper.class);

    @Autowired
    private IAIService aiService;

    /** 审核系统提示词 */
    private static final String SYSTEM_PROMPT = "你是一个严格的内容安全审核员。\n" +
            "请判断输入文本是否存在违规内容，包括：\n" +
            "违禁品、色情低俗、暴力恐怖、赌博、诈骗、引流信息。\n" +
            "你只能回复以下三个词之一：\n" +
            "【合规】、【违规】、【疑似】\n" +
            "不要解释，不要输出其他内容。";

    /**
     * 执行内容审核
     * 
     * @param content 待审核文本
     * @return 审核结果枚举 (PASS/REJECT/MANUAL)
     */
    public AuditResult audit(String content) {
        if (content == null || content.trim().isEmpty()) {
            return AuditResult.PASS;
        }

        try {
            log.info("开始执行 AI 内容审核，内容摘要: {}", content.length() > 50 ? content.substring(0, 50) + "..." : content);

            // 调用大模型接口
            String response = aiService.callLLM(SYSTEM_PROMPT, content);

            if (response == null || response.trim().isEmpty()) {
                log.warn("AI 审核结果为空，降级为人工审核");
                return AuditResult.MANUAL;
            }

            log.info("AI 审核接口原始返回: {}", response);

            // 结果判定
            if (response.contains("合规")) {
                return AuditResult.PASS;
            } else if (response.contains("违规")) {
                return AuditResult.REJECT;
            } else {
                return AuditResult.MANUAL;
            }
        } catch (Exception e) {
            log.error("AI 审核过程发生异常，已降级为人工审核。异常信息: {}", e.getMessage());
            return AuditResult.MANUAL;
        }
    }
}
