package com.campusreuse.market.service;

import java.util.List;
import com.campusreuse.market.domain.MarketHistory;

/**
 * 浏览记录Service接口
 * 
 * @author ruoyi
 * @date 2025-01-07
 */
public interface IMarketHistoryService {
    /**
     * 查询浏览记录
     * 
     * @param historyId 浏览记录主键
     * @return 浏览记录
     */
    public MarketHistory selectMarketHistoryByHistoryId(Long historyId);

    /**
     * 查询浏览记录列表
     * 
     * @param marketHistory 浏览记录
     * @return 浏览记录集合
     */
    public List<MarketHistory> selectMarketHistoryList(MarketHistory marketHistory);

    /**
     * 记录浏览行为（存在则更新时间，不存在则插入，并保持最多50条）
     * 
     * @param userId  用户ID
     * @param goodsId 商品ID
     */
    public void recordHistory(Long userId, Long goodsId);

    /**
     * 批量删除浏览记录
     * 
     * @param historyIds 需要删除的浏览记录主键集合
     * @return 结果
     */
    public int deleteMarketHistoryByHistoryIds(Long[] historyIds);

    /**
     * 清空用户浏览记录
     * 
     * @param userId 用户ID
     * @return 结果
     */
    public int cleanUserHistory(Long userId);
}
