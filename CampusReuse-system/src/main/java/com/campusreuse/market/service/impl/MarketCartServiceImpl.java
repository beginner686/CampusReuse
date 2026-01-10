package com.campusreuse.market.service.impl;

import java.util.List;
import com.campusreuse.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.campusreuse.market.mapper.MarketCartMapper;
import com.campusreuse.market.mapper.MarketGoodsMapper;
import com.campusreuse.market.domain.MarketCart;
import com.campusreuse.market.domain.MarketGoods;
import com.campusreuse.market.service.IMarketCartService;

/**
 * 购物车Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
@Service
public class MarketCartServiceImpl implements IMarketCartService {
    @Autowired
    private MarketCartMapper marketCartMapper;

    @Autowired
    private MarketGoodsMapper marketGoodsMapper;

    /**
     * 查询购物车
     * 
     * @param cartId 购物车主键
     * @return 购物车
     */
    @Override
    public MarketCart selectMarketCartById(Long cartId) {
        return marketCartMapper.selectMarketCartById(cartId);
    }

    /**
     * 查询购物车列表
     * 
     * @param marketCart 购物车
     * @return 购物车
     */
    @Override
    public List<MarketCart> selectMarketCartList(MarketCart marketCart) {
        return marketCartMapper.selectMarketCartList(marketCart);
    }

    /**
     * 新增购物车
     * 
     * @param marketCart 购物车
     * @return 结果
     */
    @Override
    public int insertMarketCart(MarketCart marketCart) {
        marketCart.setCreateTime(DateUtils.getNowDate());
        marketCart.setDelFlag("0");
        if (marketCart.getQuantity() == null) {
            marketCart.setQuantity(1);
        }
        return marketCartMapper.insertMarketCart(marketCart);
    }

    /**
     * 修改购物车
     * 
     * @param marketCart 购物车
     * @return 结果
     */
    @Override
    public int updateMarketCart(MarketCart marketCart) {
        marketCart.setUpdateTime(DateUtils.getNowDate());
        return marketCartMapper.updateMarketCart(marketCart);
    }

    /**
     * 批量删除购物车
     * 
     * @param cartIds 需要删除的购物车主键
     * @return 结果
     */
    @Override
    public int deleteMarketCartByIds(Long[] cartIds) {
        return marketCartMapper.deleteMarketCartByIds(cartIds);
    }

    /**
     * 删除购物车信息
     * 
     * @param cartId 购物车主键
     * @return 结果
     */
    @Override
    public int deleteMarketCartById(Long cartId) {
        return marketCartMapper.deleteMarketCartById(cartId);
    }

    /**
     * 添加商品到购物车
     * 
     * @param goodsId  商品ID
     * @param quantity 数量
     * @param userId   用户ID
     * @return 结果
     */
    @Override
    @Transactional
    public int addToCart(Long goodsId, Integer quantity, Long userId) {
        // 检查商品是否存在且状态正常
        MarketGoods goods = marketGoodsMapper.selectMarketGoodsById(goodsId);
        if (goods == null || !"0".equals(goods.getGoodsStatus()) || !"1".equals(goods.getAuditStatus())) {
            return 0;
        }

        // 检查购物车中是否已有该商品
        MarketCart existingCart = marketCartMapper.selectCartByUserAndGoods(userId, goodsId);
        if (existingCart != null) {
            // 更新数量
            int newQuantity = existingCart.getQuantity() + quantity;
            return marketCartMapper.updateCartQuantity(existingCart.getCartId(), newQuantity);
        } else {
            // 新增购物车
            MarketCart cart = new MarketCart();
            cart.setUserId(userId);
            cart.setGoodsId(goodsId);
            cart.setQuantity(quantity);
            cart.setCreateTime(DateUtils.getNowDate());
            cart.setDelFlag("0");
            return marketCartMapper.insertMarketCart(cart);
        }
    }

    /**
     * 更新购物车商品数量
     * 
     * @param cartId   购物车ID
     * @param quantity 数量
     * @return 结果
     */
    @Override
    public int updateQuantity(Long cartId, Integer quantity) {
        if (quantity <= 0) {
            return deleteMarketCartById(cartId);
        }
        return marketCartMapper.updateCartQuantity(cartId, quantity);
    }

    /**
     * 清空购物车
     * 
     * @param userId 用户ID
     * @return 结果
     */
    @Override
    public int clearCart(Long userId) {
        MarketCart cart = new MarketCart();
        cart.setUserId(userId);
        List<MarketCart> list = marketCartMapper.selectMarketCartList(cart);
        if (list.isEmpty()) {
            return 0;
        }
        Long[] cartIds = list.stream().map(MarketCart::getCartId).toArray(Long[]::new);
        return deleteMarketCartByIds(cartIds);
    }

    /**
     * 检查商品是否在购物车中
     * 
     * @param goodsId 商品ID
     * @param userId  用户ID
     * @return true如果商品在购物车中
     */
    @Override
    public boolean isGoodsInCart(Long goodsId, Long userId) {
        MarketCart existingCart = marketCartMapper.selectCartByUserAndGoods(userId, goodsId);
        return existingCart != null;
    }
}
