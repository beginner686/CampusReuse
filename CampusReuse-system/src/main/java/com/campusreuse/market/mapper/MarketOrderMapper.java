package com.campusreuse.market.mapper;

import java.util.List;
import com.campusreuse.market.domain.MarketOrder;

/**
 * 订单Mapper接口
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public interface MarketOrderMapper {
    /**
     * 查询订单
     * 
     * @param orderId 订单主键
     * @return 订单
     */
    public MarketOrder selectMarketOrderById(Long orderId);

    /**
     * 查询订单列表
     * 
     * @param marketOrder 订单
     * @return 订单集合
     */
    public List<MarketOrder> selectMarketOrderList(MarketOrder marketOrder);

    /**
     * 新增订单
     * 
     * @param marketOrder 订单
     * @return 结果
     */
    public int insertMarketOrder(MarketOrder marketOrder);

    /**
     * 修改订单
     * 
     * @param marketOrder 订单
     * @return 结果
     */
    public int updateMarketOrder(MarketOrder marketOrder);

    /**
     * 删除订单
     * 
     * @param orderId 订单主键
     * @return 结果
     */
    public int deleteMarketOrderById(Long orderId);

    /**
     * 批量删除订单
     * 
     * @param orderIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteMarketOrderByIds(Long[] orderIds);

    /**
     * 根据订单编号查询订单
     * 
     * @param orderNo 订单编号
     * @return 订单
     */
    public MarketOrder selectMarketOrderByOrderNo(String orderNo);

    /**
     * 更新订单状态
     * 
     * @param orderId     订单ID
     * @param orderStatus 订单状态
     * @return 结果
     */
    public int updateOrderStatus(Long orderId, String orderStatus);

    /**
     * 更新支付状态
     * 
     * @param orderId   订单ID
     * @param payStatus 支付状态
     * @return 结果
     */
    public int updatePayStatus(Long orderId, String payStatus);

    /**
     * 查询总成交金额
     * 
     * @return 总金额
     */
    public java.math.BigDecimal selectTotalTradeAmount();

    /**
     * 查询订单趋势统计（近7日）
     * 
     * @return 统计列表
     */
    public java.util.List<java.util.Map<String, Object>> selectOrderTrendStatistical();
}
