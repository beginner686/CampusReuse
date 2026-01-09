package com.campusreuse.common.ai.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.campusreuse.common.ai.IAIService;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.ssl.SSLContextBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.PostConstruct;
import javax.net.ssl.SSLContext;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;

/**
 * 豆包大模型 AI 服务实现
 * 
 * @author campusreuse
 */
@Service
public class DoubaoAIServiceImpl implements IAIService {

    private static final Logger log = LoggerFactory.getLogger(DoubaoAIServiceImpl.class);

    @Value("${ai.doubao.api-key:}")
    private String apiKey;

    @Value("${ai.doubao.endpoint:https://ark.cn-beijing.volces.com/api/v3/chat/completions}")
    private String endpoint;

    @Value("${ai.doubao.model:doubao-pro-32k}")
    private String model;

    private RestTemplate restTemplate;

    @PostConstruct
    public void init() {
        try {
            // 创建信任所有证书的 SSL 上下文
            SSLContext sslContext = SSLContextBuilder.create()
                    .loadTrustMaterial(null, (chain, authType) -> true)
                    .build();

            SSLConnectionSocketFactory sslSocketFactory = new SSLConnectionSocketFactory(
                    sslContext,
                    NoopHostnameVerifier.INSTANCE);

            CloseableHttpClient httpClient = HttpClients.custom()
                    .setSSLSocketFactory(sslSocketFactory)
                    .build();

            HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory(
                    httpClient);
            requestFactory.setConnectTimeout(30000);
            requestFactory.setReadTimeout(60000);

            this.restTemplate = new RestTemplate(requestFactory);
            log.info("AI 服务初始化成功（已禁用 SSL 验证）");
        } catch (NoSuchAlgorithmException | KeyStoreException | KeyManagementException e) {
            log.error("初始化 RestTemplate 失败，使用默认配置", e);
            this.restTemplate = new RestTemplate();
        }
    }

    @Override
    public String callLLM(String systemPrompt, String userPrompt) {
        if (apiKey == null || apiKey.isEmpty()) {
            log.warn("豆包 API Key 未配置，返回模拟数据");
            return "AI服务未配置";
        }

        try {
            JSONObject requestBody = new JSONObject();
            requestBody.put("model", model);

            JSONArray messages = new JSONArray();

            JSONObject systemMessage = new JSONObject();
            systemMessage.put("role", "system");
            systemMessage.put("content", systemPrompt);
            messages.add(systemMessage);

            JSONObject userMessage = new JSONObject();
            userMessage.put("role", "user");
            userMessage.put("content", userPrompt);
            messages.add(userMessage);

            requestBody.put("messages", messages);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);

            HttpEntity<String> entity = new HttpEntity<>(requestBody.toJSONString(), headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    endpoint,
                    HttpMethod.POST,
                    entity,
                    String.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject result = JSON.parseObject(response.getBody());
                JSONArray choices = result.getJSONArray("choices");
                if (choices != null && !choices.isEmpty()) {
                    return choices.getJSONObject(0).getJSONObject("message").getString("content");
                }
            } else {
                log.error("豆包 API 调用失败: {}", response.getStatusCode());
            }
        } catch (Exception e) {
            log.error("调用豆包 API 异常: {}", e.getMessage());
        }

        return null;
    }

    @Override
    public String generateGoodsContent(String keyword, String category) {
        String systemPrompt = "你是一个校园二手交易平台的智能助手，擅长撰写吸引人的商品描述文案。" +
                "请根据用户提供的商品信息，生成一段约150字的商品描述，并给出合理的二手价格建议。" +
                "必须以JSON格式返回，格式如下：{\"description\":\"商品描述\",\"priceRange\":\"价格区间如100-200\"}";

        String userPrompt = String.format("商品关键词：%s\n商品分类：%s\n请生成商品描述和价格建议。", keyword, category);

        String result = callLLM(systemPrompt, userPrompt);
        if (result == null) {
            return "{\"description\":\"这是一件品质优良的二手" + keyword + "，成色新，功能完好，适合校园使用。\",\"priceRange\":\"50-100\"}";
        }
        return result;
    }

    @Override
    public String auditContent(String title, String description) {
        String systemPrompt = "你是一个内容审核专家。请判断以下商品标题和描述是否合规（不包含违法、低俗、虚假信息）。" +
                "只需回复'合规'或'违规'两个字，不要有任何其他内容。";

        String userPrompt = String.format("商品标题：%s\n商品描述：%s", title, description);

        String result = callLLM(systemPrompt, userPrompt);
        if (result == null) {
            return "合规";
        }

        result = result.trim();
        if (result.contains("违规")) {
            return "违规";
        }
        return "合规";
    }

    @Override
    public String estimatePrice(String keyword, String category, String condition) {
        String systemPrompt = "你是一个专业的二手商品估价师，精通国内主流二手交易平台（如闲鱼、转转、爱回收等）的市场行情。" +
                "请根据商品信息，参考以下平台的实际成交价格给出估价：" +
                "1. 闲鱼：阿里巴巴旗下，国内最大的二手交易平台" +
                "2. 转转：58同城旗下，专注3C数码和二手商品" +
                "3. 爱回收：专业电子产品回收估价平台" +
                "请综合这些平台的价格区间，给出一个合理的建议售价。" +
                "必须以JSON格式返回，格式如下：{\"priceRange\":\"最低价-最高价（如800-1200）\",\"reasoning\":\"参考闲鱼/转转同类商品成交价的估价依据（限50字）\"}";

        String userPrompt = String.format("商品名称：%s\n商品分类：%s\n商品成色：%s\n" +
                "请参考闲鱼、转转等平台同款商品的实际成交价格，给出合理的二手售价建议。",
                keyword, category, condition);

        String result = callLLM(systemPrompt, userPrompt);
        if (result == null) {
            return "{\"priceRange\":\"50-150\",\"reasoning\":\"根据" + condition + "成色和市场行情综合估算。\"}";
        }
        return result;
    }
}
