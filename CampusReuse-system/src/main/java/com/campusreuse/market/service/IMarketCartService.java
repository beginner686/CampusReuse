package com.campusreuse.market.service;

import java.util.List;
import com.campusreuse.market.domain.MarketCart;

/**
 * 购物车Service接口
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public interface IMarketCartService {
    /**
     * 查询购物车
     * 
     * @param cartId 购物车主键
     * @return 购物车
     */
    public MarketCart selectMarketCartById(Long cartId);

    /**
     * 查询购物车列表
     * 
     * @param marketCart 购物车
     * @return 购物车集合
     */
    public List<MarketCart> selectMarketCartList(MarketCart marketCart);

    /**
     * 新增购物车
     * 
     * @param marketCart 购物车
     * @return 结果
     */
    public int insertMarketCart(MarketCart marketCart);

    /**
     * 修改购物车
     * 
     * @param marketCart 购物车
     * @return 结果
     */
    public int updateMarketCart(MarketCart marketCart);

    /**
     * 批量删除购物车
     * 
     * @param cartIds 需要删除的购物车主键集合
     * @return 结果
     */
    public int deleteMarketCartByIds(Long[] cartIds);

    /**
     * 删除购物车信息
     * 
     * @param cartId 购物车主键
     * @return 结果
     */
    public int deleteMarketCartById(Long cartId);

    /**
     * 添加商品到购物车
     * 
     * @param goodsId  商品ID
     * @param quantity 数量
     * @param userId   用户ID
     * @return 结果
     */
    public int addToCart(Long goodsId, Integer quantity, Long userId);

    /**
     * 更新购物车商品数量
     * 
     * @param cartId   购物车ID
     * @param quantity 数量
     * @return 结果
     */
    public int updateQuantity(Long cartId, Integer quantity);

    /**
     * 清空购物车
     * 
     * @param userId 用户ID
     * @return 结果
     */
    public int clearCart(Long userId);

    /**
     * 检查商品是否在购物车中
     * 
     * @param goodsId 商品ID
     * @param userId  用户ID
     * @return true如果商品在购物车中
     */
    public boolean isGoodsInCart(Long goodsId, Long userId);
}
