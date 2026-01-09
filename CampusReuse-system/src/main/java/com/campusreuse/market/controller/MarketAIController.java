package com.campusreuse.market.controller;

import java.util.List;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.campusreuse.common.ai.IAIService;
import com.campusreuse.market.domain.MarketGoods;
import com.campusreuse.common.core.controller.BaseController;
import com.campusreuse.common.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * AI 智能辅助控制器
 * 
 * @author campusreuse
 */
@RestController
@RequestMapping("/market/ai")
public class MarketAIController extends BaseController {

    @Autowired
    private IAIService aiService;

    @Autowired
    private com.campusreuse.market.service.IMarketGoodsService marketGoodsService;

    /**
     * 生成商品文案
     */
    @PostMapping("/generate-assist")
    public AjaxResult generateAssist(@RequestBody JSONObject params) {
        String keyword = params.getString("keyword");
        String category = params.getString("category");

        if (keyword == null || keyword.isEmpty()) {
            return error("请输入商品关键词");
        }

        String result = aiService.generateGoodsContent(keyword, category != null ? category : "其他");

        try {
            // 尝试解析为 JSON
            JSONObject jsonResult = JSON.parseObject(result);
            return success(jsonResult);
        } catch (Exception e) {
            // 如果不是有效 JSON，直接返回文本
            JSONObject response = new JSONObject();
            response.put("description", result);
            response.put("priceRange", "");
            return success(response);
        }
    }

    /**
     * 智能估价
     */
    @PostMapping("/estimate-price")
    public AjaxResult estimatePrice(@RequestBody JSONObject params) {
        String keyword = params.getString("keyword");
        String category = params.getString("category");
        String condition = params.getString("condition");

        if (keyword == null || keyword.isEmpty()) {
            return error("请输入商品关键词");
        }

        String result = aiService.estimatePrice(
                keyword,
                category != null ? category : "其他",
                condition != null ? condition : "九成新");

        try {
            JSONObject jsonResult = JSON.parseObject(result);
            return success(jsonResult);
        } catch (Exception e) {
            JSONObject response = new JSONObject();
            response.put("priceRange", "");
            response.put("reasoning", result);
            return success(response);
        }
    }

    /**
     * 内容审核
     */
    @PostMapping("/audit-content")
    public AjaxResult auditContent(@RequestBody JSONObject params) {
        String title = params.getString("title");
        String description = params.getString("description");

        if (title == null || title.isEmpty()) {
            return error("商品标题不能为空");
        }

        String result = aiService.auditContent(title, description != null ? description : "");

        JSONObject response = new JSONObject();
        response.put("result", result);
        response.put("isCompliant", "合规".equals(result));
        return success(response);
    }

    /**
     * 批量 AI 审核
     */
    @PostMapping("/audit/batch")
    public AjaxResult batchAuditGoods(@RequestBody List<Long> goodsIds) {
        if (goodsIds == null || goodsIds.isEmpty()) {
            return error("请选择需审核的商品");
        }

        int successCount = 0;

        for (Long id : goodsIds) {
            MarketGoods goods = marketGoodsService.selectMarketGoodsById(id);
            if (goods == null)
                continue;

            // 跳过已审核的
            if (!"0".equals(goods.getAuditStatus())) {
                continue;
            }

            String auditResult = aiService.auditContent(goods.getGoodsTitle(), goods.getGoodsDesc());
            // 1:通过, 2:已拒绝
            String status = "合规".equals(auditResult) ? "1" : "2";
            String remark = "AI自动审核：" + auditResult;

            marketGoodsService.auditGoods(id, status, remark);
            successCount++;
        }

        return success("AI 批量审核完成，共处理 " + successCount + " 条数据");
    }
}
