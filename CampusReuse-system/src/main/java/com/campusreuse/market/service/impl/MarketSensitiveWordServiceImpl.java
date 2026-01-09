package com.campusreuse.market.service.impl;

import java.util.List;
import com.campusreuse.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.campusreuse.market.mapper.MarketSensitiveWordMapper;
import com.campusreuse.market.domain.MarketSensitiveWord;
import com.campusreuse.market.service.IMarketSensitiveWordService;
import com.campusreuse.market.service.ISensitiveWordService;

/**
 * 敏感词管理Service业务层处理
 * 
 * @author campusreuse
 * @date 2026-01-10
 */
@Service
public class MarketSensitiveWordServiceImpl implements IMarketSensitiveWordService {

    @Autowired
    private MarketSensitiveWordMapper marketSensitiveWordMapper;

    @Autowired
    private ISensitiveWordService sensitiveWordService;

    /**
     * 查询敏感词
     * 
     * @param wordId 敏感词主键
     * @return 敏感词
     */
    @Override
    public MarketSensitiveWord selectMarketSensitiveWordById(Long wordId) {
        return marketSensitiveWordMapper.selectMarketSensitiveWordById(wordId);
    }

    /**
     * 查询敏感词列表
     * 
     * @param marketSensitiveWord 敏感词
     * @return 敏感词
     */
    @Override
    public List<MarketSensitiveWord> selectMarketSensitiveWordList(MarketSensitiveWord marketSensitiveWord) {
        return marketSensitiveWordMapper.selectMarketSensitiveWordList(marketSensitiveWord);
    }

    /**
     * 新增敏感词
     * 
     * @param marketSensitiveWord 敏感词
     * @return 结果
     */
    @Override
    public int insertMarketSensitiveWord(MarketSensitiveWord marketSensitiveWord) {
        marketSensitiveWord.setCreateTime(DateUtils.getNowDate());
        int rows = marketSensitiveWordMapper.insertMarketSensitiveWord(marketSensitiveWord);
        if (rows > 0) {
            // 刷新敏感词缓存
            sensitiveWordService.refreshCache();
        }
        return rows;
    }

    /**
     * 修改敏感词
     * 
     * @param marketSensitiveWord 敏感词
     * @return 结果
     */
    @Override
    public int updateMarketSensitiveWord(MarketSensitiveWord marketSensitiveWord) {
        marketSensitiveWord.setUpdateTime(DateUtils.getNowDate());
        int rows = marketSensitiveWordMapper.updateMarketSensitiveWord(marketSensitiveWord);
        if (rows > 0) {
            // 刷新敏感词缓存
            sensitiveWordService.refreshCache();
        }
        return rows;
    }

    /**
     * 批量删除敏感词
     * 
     * @param wordIds 需要删除的敏感词主键
     * @return 结果
     */
    @Override
    public int deleteMarketSensitiveWordByIds(Long[] wordIds) {
        int rows = marketSensitiveWordMapper.deleteMarketSensitiveWordByIds(wordIds);
        if (rows > 0) {
            // 刷新敏感词缓存
            sensitiveWordService.refreshCache();
        }
        return rows;
    }

    /**
     * 删除敏感词信息
     * 
     * @param wordId 敏感词主键
     * @return 结果
     */
    @Override
    public int deleteMarketSensitiveWordById(Long wordId) {
        int rows = marketSensitiveWordMapper.deleteMarketSensitiveWordById(wordId);
        if (rows > 0) {
            // 刷新敏感词缓存
            sensitiveWordService.refreshCache();
        }
        return rows;
    }
}
