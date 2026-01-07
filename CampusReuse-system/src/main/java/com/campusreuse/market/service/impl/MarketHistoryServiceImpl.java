package com.campusreuse.market.service.impl;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.campusreuse.market.mapper.MarketHistoryMapper;
import com.campusreuse.market.domain.MarketHistory;
import com.campusreuse.market.service.IMarketHistoryService;

/**
 * 浏览记录Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-01-07
 */
@Service
public class MarketHistoryServiceImpl implements IMarketHistoryService {
    @Autowired
    private MarketHistoryMapper marketHistoryMapper;

    /**
     * 查询浏览记录
     * 
     * @param historyId 浏览记录主键
     * @return 浏览记录
     */
    @Override
    public MarketHistory selectMarketHistoryByHistoryId(Long historyId) {
        return marketHistoryMapper.selectMarketHistoryByHistoryId(historyId);
    }

    /**
     * 查询浏览记录列表
     * 
     * @param marketHistory 浏览记录
     * @return 浏览记录
     */
    @Override
    public List<MarketHistory> selectMarketHistoryList(MarketHistory marketHistory) {
        return marketHistoryMapper.selectMarketHistoryList(marketHistory);
    }

    /**
     * 记录浏览行为
     * 
     * @param userId  用户ID
     * @param goodsId 商品ID
     */
    @Override
    @Transactional
    public void recordHistory(Long userId, Long goodsId) {
        if (userId == null || goodsId == null) {
            return;
        }

        // 1. 检查是否已存在
        Long historyId = marketHistoryMapper.checkHistoryExists(userId, goodsId);

        if (historyId != null) {
            // 2. 如果存在，更新浏览时间
            marketHistoryMapper.updateViewTime(historyId);
        } else {
            // 3. 如果不存在，插入新记录
            MarketHistory history = new MarketHistory();
            history.setUserId(userId);
            history.setGoodsId(goodsId);
            history.setViewTime(new Date());
            marketHistoryMapper.insertMarketHistory(history);

            // 4. 检查数量，保留最近50条
            int count = marketHistoryMapper.countUserHistory(userId);
            if (count > 50) {
                marketHistoryMapper.deleteOldestHistory(userId, 50);
            }
        }
    }

    /**
     * 批量删除浏览记录
     * 
     * @param historyIds 需要删除的浏览记录主键
     * @return 结果
     */
    @Override
    public int deleteMarketHistoryByHistoryIds(Long[] historyIds) {
        return marketHistoryMapper.deleteMarketHistoryByHistoryIds(historyIds);
    }

    /**
     * 清空用户浏览记录
     * 
     * @param userId 用户ID
     * @return 结果
     */
    @Override
    public int cleanUserHistory(Long userId) {
        return marketHistoryMapper.cleanUserHistory(userId);
    }
}
