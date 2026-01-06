package com.campusreuse.market.service;

import java.util.List;
import com.campusreuse.market.domain.MarketFavorite;

/**
 * 收藏Service接口
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public interface IMarketFavoriteService 
{
    /**
     * 查询收藏
     * 
     * @param favoriteId 收藏主键
     * @return 收藏
     */
    public MarketFavorite selectMarketFavoriteById(Long favoriteId);

    /**
     * 查询收藏列表
     * 
     * @param marketFavorite 收藏
     * @return 收藏集合
     */
    public List<MarketFavorite> selectMarketFavoriteList(MarketFavorite marketFavorite);

    /**
     * 新增收藏
     * 
     * @param marketFavorite 收藏
     * @return 结果
     */
    public int insertMarketFavorite(MarketFavorite marketFavorite);

    /**
     * 修改收藏
     * 
     * @param marketFavorite 收藏
     * @return 结果
     */
    public int updateMarketFavorite(MarketFavorite marketFavorite);

    /**
     * 批量删除收藏
     * 
     * @param favoriteIds 需要删除的收藏主键集合
     * @return 结果
     */
    public int deleteMarketFavoriteByIds(Long[] favoriteIds);

    /**
     * 删除收藏信息
     * 
     * @param favoriteId 收藏主键
     * @return 结果
     */
    public int deleteMarketFavoriteById(Long favoriteId);

    /**
     * 添加或取消收藏
     * 
     * @param goodsId 商品ID
     * @param userId 用户ID
     * @return 结果（1:添加成功, 0:取消收藏）
     */
    public int toggleFavorite(Long goodsId, Long userId);

    /**
     * 检查是否已收藏
     * 
     * @param goodsId 商品ID
     * @param userId 用户ID
     * @return true:已收藏, false:未收藏
     */
    public boolean isFavorited(Long goodsId, Long userId);
}


