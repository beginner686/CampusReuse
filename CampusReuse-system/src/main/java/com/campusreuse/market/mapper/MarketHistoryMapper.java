package com.campusreuse.market.mapper;

import java.util.List;
import com.campusreuse.market.domain.MarketHistory;
import org.apache.ibatis.annotations.Param;

/**
 * 浏览记录Mapper接口
 * 
 * @author ruoyi
 * @date 2025-01-07
 */
public interface MarketHistoryMapper {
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
     * 新增浏览记录
     * 
     * @param marketHistory 浏览记录
     * @return 结果
     */
    public int insertMarketHistory(MarketHistory marketHistory);

    /**
     * 修改浏览记录
     * 
     * @param marketHistory 浏览记录
     * @return 结果
     */
    public int updateMarketHistory(MarketHistory marketHistory);

    /**
     * 删除浏览记录
     * 
     * @param historyId 浏览记录主键
     * @return 结果
     */
    public int deleteMarketHistoryByHistoryId(Long historyId);

    /**
     * 批量删除浏览记录
     * 
     * @param historyIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteMarketHistoryByHistoryIds(Long[] historyIds);

    /**
     * 检查是否已存在记录
     * 
     * @param userId  用户ID
     * @param goodsId 商品ID
     * @return 记录ID，不存在返回null
     */
    public Long checkHistoryExists(@Param("userId") Long userId, @Param("goodsId") Long goodsId);

    /**
     * 更新浏览时间
     * 
     * @param historyId 记录ID
     * @return 结果
     */
    public int updateViewTime(@Param("historyId") Long historyId);

    /**
     * 获取用户记录数量
     * 
     * @param userId
     * @return
     */
    public int countUserHistory(@Param("userId") Long userId);

    /**
     * 删除多余记录（保留最近50条）
     * 
     * @param userId 用户ID
     * @param limit  保留数量
     */
    public int deleteOldestHistory(@Param("userId") Long userId, @Param("limit") int limit);

    /**
     * 清空用户浏览记录
     * 
     * @param userId 用户ID
     * @return 结果
     */
    public int cleanUserHistory(@Param("userId") Long userId);
}
