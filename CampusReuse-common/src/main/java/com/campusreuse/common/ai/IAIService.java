package com.campusreuse.common.ai;

/**
 * AI 服务统一接口
 * 
 * @author campusreuse
 */
public interface IAIService {

    /**
     * 调用大语言模型
     * 
     * @param systemPrompt 系统提示词
     * @param userPrompt   用户提示词
     * @return 模型返回的文本
     */
    String callLLM(String systemPrompt, String userPrompt);

    /**
     * 生成商品文案
     * 
     * @param keyword  商品关键词
     * @param category 商品分类
     * @return JSON格式的文案和价格建议
     */
    String generateGoodsContent(String keyword, String category);

    /**
     * 审核商品内容
     * 
     * @param title       商品标题
     * @param description 商品描述
     * @return "合规" 或 "违规"
     */
    String auditContent(String title, String description);

    /**
     * 估算商品价格
     * 
     * @param keyword   商品关键词
     * @param category  商品分类
     * @param condition 商品成色
     * @return JSON格式的价格区间和理由
     */
    String estimatePrice(String keyword, String category, String condition);
}
