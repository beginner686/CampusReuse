package com.campusreuse.market.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.campusreuse.common.annotation.Log;
import com.campusreuse.common.core.controller.BaseController;
import com.campusreuse.common.core.domain.AjaxResult;
import com.campusreuse.common.enums.BusinessType;
import com.campusreuse.market.domain.MarketHistory;
import com.campusreuse.market.service.IMarketHistoryService;
import com.campusreuse.common.core.page.TableDataInfo;

/**
 * 浏览记录Controller
 * 
 * @author ruoyi
 * @date 2025-01-07
 */
@RestController
@RequestMapping("/market/history")
public class MarketHistoryController extends BaseController {
    @Autowired
    private IMarketHistoryService marketHistoryService;

    /**
     * 查询浏览记录列表
     */
    @GetMapping("/list")
    public TableDataInfo list(MarketHistory marketHistory) {
        startPage();
        marketHistory.setUserId(getUserId());
        List<MarketHistory> list = marketHistoryService.selectMarketHistoryList(marketHistory);
        return getDataTable(list);
    }

    /**
     * 记录浏览行为
     */
    @PostMapping("/record/{goodsId}")
    public AjaxResult record(@PathVariable("goodsId") Long goodsId) {
        marketHistoryService.recordHistory(getUserId(), goodsId);
        return success();
    }

    /**
     * 删除浏览记录
     */
    @Log(title = "浏览记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{historyIds}")
    public AjaxResult remove(@PathVariable Long[] historyIds) {
        return toAjax(marketHistoryService.deleteMarketHistoryByHistoryIds(historyIds));
    }

    /**
     * 清空浏览记录
     */
    @Log(title = "浏览记录", businessType = BusinessType.CLEAN)
    @DeleteMapping("/clean")
    public AjaxResult clean() {
        return toAjax(marketHistoryService.cleanUserHistory(getUserId()));
    }
}
