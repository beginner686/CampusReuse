package com.campusreuse.market.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.campusreuse.market.domain.MarketFavorite;

/**
 * 收藏Mapper接口
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public interface MarketFavoriteMapper {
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
     * 删除收藏
     * 
     * @param favoriteId 收藏主键
     * @return 结果
     */
    public int deleteMarketFavoriteById(Long favoriteId);

    /**
     * 批量删除收藏
     * 
     * @param favoriteIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteMarketFavoriteByIds(Long[] favoriteIds);

    /**
     * 根据用户ID和商品ID查询收藏
     * 
     * @param userId  用户ID
     * @param goodsId 商品ID
     * @return 收藏
     */
    public MarketFavorite selectFavoriteByUserAndGoods(@Param("userId") Long userId, @Param("goodsId") Long goodsId);
}
