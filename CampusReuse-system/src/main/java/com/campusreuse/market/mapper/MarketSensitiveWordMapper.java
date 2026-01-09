package com.campusreuse.market.mapper;

import java.util.List;
import com.campusreuse.market.domain.MarketSensitiveWord;

/**
 * 敏感词Mapper接口
 * 
 * @author campusreuse
 * @date 2026-01-10
 */
public interface MarketSensitiveWordMapper {

    /**
     * 查询敏感词
     * 
     * @param wordId 敏感词主键
     * @return 敏感词
     */
    public MarketSensitiveWord selectMarketSensitiveWordById(Long wordId);

    /**
     * 查询敏感词列表
     * 
     * @param marketSensitiveWord 敏感词
     * @return 敏感词集合
     */
    public List<MarketSensitiveWord> selectMarketSensitiveWordList(MarketSensitiveWord marketSensitiveWord);

    /**
     * 查询所有启用的敏感词
     * 
     * @return 敏感词集合
     */
    public List<MarketSensitiveWord> selectAllEnabledWords();

    /**
     * 新增敏感词
     * 
     * @param marketSensitiveWord 敏感词
     * @return 结果
     */
    public int insertMarketSensitiveWord(MarketSensitiveWord marketSensitiveWord);

    /**
     * 修改敏感词
     * 
     * @param marketSensitiveWord 敏感词
     * @return 结果
     */
    public int updateMarketSensitiveWord(MarketSensitiveWord marketSensitiveWord);

    /**
     * 删除敏感词
     * 
     * @param wordId 敏感词主键
     * @return 结果
     */
    public int deleteMarketSensitiveWordById(Long wordId);

    /**
     * 批量删除敏感词
     * 
     * @param wordIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteMarketSensitiveWordByIds(Long[] wordIds);
}
