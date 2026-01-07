package com.campusreuse.market.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.campusreuse.market.domain.MarketCart;

/**
 * 购物车Mapper接口
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public interface MarketCartMapper {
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
     * 删除购物车
     * 
     * @param cartId 购物车主键
     * @return 结果
     */
    public int deleteMarketCartById(Long cartId);

    /**
     * 批量删除购物车
     * 
     * @param cartIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteMarketCartByIds(Long[] cartIds);

    /**
     * 根据用户ID和商品ID查询购物车
     * 
     * @param userId  用户ID
     * @param goodsId 商品ID
     * @return 购物车
     */
    public MarketCart selectCartByUserAndGoods(@Param("userId") Long userId, @Param("goodsId") Long goodsId);

    /**
     * 更新购物车数量
     * 
     * @param cartId   购物车ID
     * @param quantity 数量
     * @return 结果
     */
    public int updateCartQuantity(@Param("cartId") Long cartId, @Param("quantity") Integer quantity);
}
