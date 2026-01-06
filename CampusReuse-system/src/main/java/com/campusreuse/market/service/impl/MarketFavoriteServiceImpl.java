package com.campusreuse.market.service.impl;

import java.util.List;
import com.campusreuse.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.campusreuse.market.mapper.MarketFavoriteMapper;
import com.campusreuse.market.mapper.MarketGoodsMapper;
import com.campusreuse.market.domain.MarketFavorite;
import com.campusreuse.market.service.IMarketFavoriteService;
import com.campusreuse.market.service.IMarketGoodsService;

/**
 * 收藏Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
@Service
public class MarketFavoriteServiceImpl implements IMarketFavoriteService 
{
    @Autowired
    private MarketFavoriteMapper marketFavoriteMapper;

    @Autowired
    private IMarketGoodsService marketGoodsService;

    /**
     * 查询收藏
     * 
     * @param favoriteId 收藏主键
     * @return 收藏
     */
    @Override
    public MarketFavorite selectMarketFavoriteById(Long favoriteId)
    {
        return marketFavoriteMapper.selectMarketFavoriteById(favoriteId);
    }

    /**
     * 查询收藏列表
     * 
     * @param marketFavorite 收藏
     * @return 收藏
     */
    @Override
    public List<MarketFavorite> selectMarketFavoriteList(MarketFavorite marketFavorite)
    {
        return marketFavoriteMapper.selectMarketFavoriteList(marketFavorite);
    }

    /**
     * 新增收藏
     * 
     * @param marketFavorite 收藏
     * @return 结果
     */
    @Override
    public int insertMarketFavorite(MarketFavorite marketFavorite)
    {
        marketFavorite.setCreateTime(DateUtils.getNowDate());
        marketFavorite.setDelFlag("0");
        return marketFavoriteMapper.insertMarketFavorite(marketFavorite);
    }

    /**
     * 修改收藏
     * 
     * @param marketFavorite 收藏
     * @return 结果
     */
    @Override
    public int updateMarketFavorite(MarketFavorite marketFavorite)
    {
        marketFavorite.setUpdateTime(DateUtils.getNowDate());
        return marketFavoriteMapper.updateMarketFavorite(marketFavorite);
    }

    /**
     * 批量删除收藏
     * 
     * @param favoriteIds 需要删除的收藏主键
     * @return 结果
     */
    @Override
    public int deleteMarketFavoriteByIds(Long[] favoriteIds)
    {
        return marketFavoriteMapper.deleteMarketFavoriteByIds(favoriteIds);
    }

    /**
     * 删除收藏信息
     * 
     * @param favoriteId 收藏主键
     * @return 结果
     */
    @Override
    public int deleteMarketFavoriteById(Long favoriteId)
    {
        return marketFavoriteMapper.deleteMarketFavoriteById(favoriteId);
    }

    /**
     * 添加或取消收藏
     * 
     * @param goodsId 商品ID
     * @param userId 用户ID
     * @return 结果（1:添加成功, 0:取消收藏）
     */
    @Override
    @Transactional
    public int toggleFavorite(Long goodsId, Long userId)
    {
        MarketFavorite existing = marketFavoriteMapper.selectFavoriteByUserAndGoods(userId, goodsId);
        if (existing != null)
        {
            // 已收藏，取消收藏
            deleteMarketFavoriteById(existing.getFavoriteId());
            // 更新商品收藏数
            marketGoodsService.updateFavoriteCount(goodsId, -1);
            return 0;
        }
        else
        {
            // 未收藏，添加收藏
            MarketFavorite favorite = new MarketFavorite();
            favorite.setUserId(userId);
            favorite.setGoodsId(goodsId);
            favorite.setCreateTime(DateUtils.getNowDate());
            favorite.setDelFlag("0");
            int result = marketFavoriteMapper.insertMarketFavorite(favorite);
            // 更新商品收藏数
            if (result > 0)
            {
                marketGoodsService.updateFavoriteCount(goodsId, 1);
            }
            return result;
        }
    }

    /**
     * 检查是否已收藏
     * 
     * @param goodsId 商品ID
     * @param userId 用户ID
     * @return true:已收藏, false:未收藏
     */
    @Override
    public boolean isFavorited(Long goodsId, Long userId)
    {
        MarketFavorite favorite = marketFavoriteMapper.selectFavoriteByUserAndGoods(userId, goodsId);
        return favorite != null;
    }
}


