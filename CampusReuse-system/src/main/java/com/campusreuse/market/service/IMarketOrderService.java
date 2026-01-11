package com.campusreuse.market.service;

import java.util.List;
import com.campusreuse.market.domain.MarketOrder;

/**
 * 订单Service接口
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public interface IMarketOrderService {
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
     * 批量删除订单
     * 
     * @param orderIds 需要删除的订单主键集合
     * @return 结果
     */
    public int deleteMarketOrderByIds(Long[] orderIds);

    /**
     * 删除订单信息
     * 
     * @param orderId 订单主键
     * @return 结果
     */
    public int deleteMarketOrderById(Long orderId);

    /**
     * 根据订单编号查询订单
     * 
     * @param orderNo 订单编号
     * @return 订单
     */
    public MarketOrder selectMarketOrderByOrderNo(String orderNo);

    /**
     * 创建订单
     * 
     * @param marketOrder 订单信息
     * @return 结果
     */
    public int createOrder(MarketOrder marketOrder);

    /**
     * 支付订单
     * 
     * @param orderId 订单ID
     * @param payWay  支付方式
     * @return 结果
     */
    public int payOrder(Long orderId, String payWay);

    /**
     * 取消订单
     * 
     * @param orderId      订单ID
     * @param cancelReason 取消原因
     * @return 结果
     */
    public int cancelOrder(Long orderId, String cancelReason);

    /**
     * 发货
     * 
     * @param orderId 订单ID
     * @return 结果
     */
    public int shipOrder(Long orderId);

    /**
     * 确认收货
     * 
     * @param orderId 订单ID
     * @return 结果
     */
    public int confirmReceive(Long orderId);

    /**
     * 申请退款
     * 
     * @param orderId      订单ID
     * @param refundReason 退款原因
     * @return 结果
     */
    public int applyRefund(Long orderId, String refundReason);

    /**
     * 处理退款
     * 
     * @param orderId 订单ID
     * @param isAgree 是否同意
     * @return 结果
     */
    public int processRefund(Long orderId, boolean isAgree);

    /**
     * 查询总成交金额
     * 
     * @return 总金额
     */
    public java.math.BigDecimal selectTotalTradeAmount();

    /**
     * 查询订单趋势统计
     * 
     * @return 统计列表
     */
    public java.util.List<java.util.Map<String, Object>> selectOrderTrendStatistical();

    /**
     * 批量创建订单（购物车结算）
     * 
     * @param cartIds 购物车ID列表
     * @param buyerId 买家ID
     * @return 结果
     */
    public int createBatchOrder(List<Long> cartIds, Long buyerId);

    /**
     * 关闭超时未支付订单
     * 
     * @return 处理的订单数
     */
    public int closeExpiredOrders();
}
