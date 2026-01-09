package com.campusreuse.market.service.impl;

import java.util.Date;
import java.util.List;
import com.campusreuse.common.utils.DateUtils;
import com.campusreuse.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.campusreuse.market.mapper.MarketOrderMapper;
import com.campusreuse.market.mapper.MarketGoodsMapper;
import com.campusreuse.market.domain.MarketOrder;
import com.campusreuse.market.domain.MarketGoods;
import com.campusreuse.market.service.IMarketOrderService;

/**
 * 订单Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
@Service
public class MarketOrderServiceImpl implements IMarketOrderService {
    @Autowired
    private MarketOrderMapper marketOrderMapper;

    @Autowired
    private MarketGoodsMapper marketGoodsMapper;

    @Autowired
    private com.campusreuse.market.service.IMarketMessageService marketMessageService;

    /**
     * 查询订单
     * 
     * @param orderId 订单主键
     * @return 订单
     */
    @Override
    public MarketOrder selectMarketOrderById(Long orderId) {
        return marketOrderMapper.selectMarketOrderById(orderId);
    }

    /**
     * 查询订单列表
     * 
     * @param marketOrder 订单
     * @return 订单
     */
    @Override
    public List<MarketOrder> selectMarketOrderList(MarketOrder marketOrder) {
        return marketOrderMapper.selectMarketOrderList(marketOrder);
    }

    /**
     * 新增订单
     * 
     * @param marketOrder 订单
     * @return 结果
     */
    @Override
    public int insertMarketOrder(MarketOrder marketOrder) {
        marketOrder.setCreateTime(DateUtils.getNowDate());
        marketOrder.setDelFlag("0");
        return marketOrderMapper.insertMarketOrder(marketOrder);
    }

    /**
     * 修改订单
     * 
     * @param marketOrder 订单
     * @return 结果
     */
    @Override
    public int updateMarketOrder(MarketOrder marketOrder) {
        marketOrder.setUpdateTime(DateUtils.getNowDate());
        return marketOrderMapper.updateMarketOrder(marketOrder);
    }

    /**
     * 批量删除订单
     * 
     * @param orderIds 需要删除的订单主键
     * @return 结果
     */
    @Override
    public int deleteMarketOrderByIds(Long[] orderIds) {
        return marketOrderMapper.deleteMarketOrderByIds(orderIds);
    }

    /**
     * 删除订单信息
     * 
     * @param orderId 订单主键
     * @return 结果
     */
    @Override
    public int deleteMarketOrderById(Long orderId) {
        return marketOrderMapper.deleteMarketOrderById(orderId);
    }

    /**
     * 根据订单编号查询订单
     * 
     * @param orderNo 订单编号
     * @return 订单
     */
    @Override
    public MarketOrder selectMarketOrderByOrderNo(String orderNo) {
        return marketOrderMapper.selectMarketOrderByOrderNo(orderNo);
    }

    /**
     * 创建订单
     * 
     * @param marketOrder 订单信息
     * @return 结果
     */
    @Override
    @Transactional
    public int createOrder(MarketOrder marketOrder) {
        // 获取商品信息检查卖家
        MarketGoods goods = marketGoodsMapper.selectMarketGoodsById(marketOrder.getGoodsId());
        if (goods == null) {
            return -1; // 商品不存在
        }

        // 检查是否购买自己的商品
        if (goods.getSellerId().equals(marketOrder.getBuyerId())) {
            return -2; // 不能购买自己的商品
        }

        // 检查是否已有同商品的未支付订单（防止重复下单）
        MarketOrder queryOrder = new MarketOrder();
        queryOrder.setBuyerId(marketOrder.getBuyerId());
        queryOrder.setGoodsId(marketOrder.getGoodsId());
        queryOrder.setOrderStatus("0"); // 待付款状态
        List<MarketOrder> existingOrders = marketOrderMapper.selectMarketOrderList(queryOrder);
        if (existingOrders != null && !existingOrders.isEmpty()) {
            // 已有未支付订单，直接返回该订单（设置orderId后返回1表示成功）
            MarketOrder existingOrder = existingOrders.get(0);
            marketOrder.setOrderId(existingOrder.getOrderId());
            return 1; // 返回1表示成功，但使用已存在的订单
        }

        // 生成订单编号
        String orderNo = "ORD" + System.currentTimeMillis();
        marketOrder.setOrderNo(orderNo);
        marketOrder.setOrderStatus("0"); // 待付款
        marketOrder.setPayStatus("0"); // 未支付
        marketOrder.setCreateTime(DateUtils.getNowDate());
        marketOrder.setDelFlag("0");

        // 获取商品信息并保存快照（goods已在前面获取）
        marketOrder.setSellerId(goods.getSellerId());
        marketOrder.setGoodsTitle(goods.getGoodsTitle());
        if (StringUtils.isNotEmpty(goods.getImages())) {
            String[] images = goods.getImages().split(",");
            marketOrder.setGoodsImage(images[0]);
        }

        int rows = marketOrderMapper.insertMarketOrder(marketOrder);
        if (rows > 0 && goods != null) {
            marketMessageService.sendNotification(goods.getSellerId(), "新订单通知",
                    "您的商品【" + goods.getGoodsTitle() + "】有了新的订单，请及时处理。", "0", rows > 0 ? marketOrder.getOrderId() : null,
                    marketOrder.getBuyerId());
        }
        return rows;
    }

    /**
     * 支付订单
     * 
     * @param orderId 订单ID
     * @param payWay  支付方式
     * @return 结果
     */
    @Override
    @Transactional
    public int payOrder(Long orderId, String payWay) {
        MarketOrder order = marketOrderMapper.selectMarketOrderById(orderId);
        if (order == null || !"0".equals(order.getOrderStatus())) {
            return 0;
        }

        MarketOrder updateOrder = new MarketOrder();
        updateOrder.setOrderId(orderId);
        updateOrder.setPayStatus("1"); // 已支付
        updateOrder.setOrderStatus("1"); // 待发货
        updateOrder.setPayWay(payWay);
        updateOrder.setPayTime(new Date());
        updateOrder.setUpdateTime(DateUtils.getNowDate());

        // 更新商品状态为已售
        marketGoodsMapper.updateGoodsStatus(order.getGoodsId(), "1");

        int rows = marketOrderMapper.updateMarketOrder(updateOrder);
        if (rows > 0) {
            marketMessageService.sendNotification(order.getSellerId(), "订单已支付",
                    "订单【" + order.getOrderNo() + "】买家已付款，请尽快发货。", "0", orderId, order.getBuyerId());
        }
        return rows;
    }

    /**
     * 发货
     * 
     * @param orderId 订单ID
     * @return 结果
     */
    @Override
    public int shipOrder(Long orderId) {
        MarketOrder updateOrder = new MarketOrder();
        updateOrder.setOrderId(orderId);
        updateOrder.setOrderStatus("2"); // 待收货
        updateOrder.setShipTime(new Date());
        updateOrder.setUpdateTime(DateUtils.getNowDate());

        int rows = marketOrderMapper.updateMarketOrder(updateOrder);
        if (rows > 0) {
            MarketOrder order = marketOrderMapper.selectMarketOrderById(orderId);
            if (order != null) {
                marketMessageService.sendNotification(order.getBuyerId(), "订单已发货",
                        "您的订单【" + order.getOrderNo() + "】已发货，请注意查收。", "0", orderId, order.getSellerId());
            }
        }
        return rows;
    }

    @Autowired
    private org.springframework.context.ApplicationEventPublisher eventPublisher;

    /**
     * 确认收货
     * 
     * @param orderId 订单ID
     * @return 结果
     */
    @Override
    public int confirmReceive(Long orderId) {
        MarketOrder updateOrder = new MarketOrder();
        updateOrder.setOrderId(orderId);
        updateOrder.setOrderStatus("3"); // 已完成
        updateOrder.setReceiveTime(new Date());
        updateOrder.setUpdateTime(DateUtils.getNowDate());

        int rows = marketOrderMapper.updateMarketOrder(updateOrder);
        if (rows > 0) {
            MarketOrder order = marketOrderMapper.selectMarketOrderById(orderId);
            if (order != null) {
                marketMessageService.sendNotification(order.getSellerId(), "订单已收货", "买家已确认收货，交易完成。", "0", orderId,
                        order.getBuyerId());

                // 触发信用分变动：买家+2, 卖家+2
                eventPublisher.publishEvent(new com.campusreuse.system.event.CreditEvent(this, order.getBuyerId(),
                        "ORDER_COMPLETE", orderId, 2, "完成交易-买家奖励"));
                eventPublisher.publishEvent(new com.campusreuse.system.event.CreditEvent(this, order.getSellerId(),
                        "ORDER_COMPLETE", orderId, 2, "完成交易-卖家奖励"));
            }
        }
        return rows;
    }

    /**
     * 取消订单 (卖家取消已支付订单 -5)
     */
    @Override
    @Transactional
    public int cancelOrder(Long orderId, String cancelReason) {
        MarketOrder order = marketOrderMapper.selectMarketOrderById(orderId);
        // 如果是已支付(1) 或 待发货(1) 状态下取消，且是卖家取消（通常cancel接口需校验操作人身份，此处简便处理）
        boolean isPaid = "1".equals(order.getPayStatus()) || "2".equals(order.getOrderStatus())
                || "1".equals(order.getOrderStatus());

        if (order == null || ("3".equals(order.getOrderStatus()) || "4".equals(order.getOrderStatus()))) {
            // 已完成或已取消不可再取消
            return 0;
        }

        MarketOrder updateOrder = new MarketOrder();
        updateOrder.setOrderId(orderId);
        updateOrder.setOrderStatus("4"); // 已取消
        updateOrder.setCancelReason(cancelReason);
        updateOrder.setUpdateTime(DateUtils.getNowDate());

        int rows = marketOrderMapper.updateMarketOrder(updateOrder);

        if (rows > 0 && isPaid) {
            // 简单判定：如果是支付后取消，扣减卖家信用分
            // 实际应该校验是谁取消的。这里假设 cancelOrder 上下文是当前用户
            // 若当前用户是 seller -> 扣分
            Long currentUserId = com.campusreuse.common.utils.SecurityUtils.getUserId();
            if (currentUserId.equals(order.getSellerId())) {
                eventPublisher.publishEvent(new com.campusreuse.system.event.CreditEvent(this, order.getSellerId(),
                        "VIOLATION_CANCEL", orderId, -5, "违规取消订单"));
            }
        }

        return rows;
    }

    /**
     * 申请退款
     * 
     * @param orderId      订单ID
     * @param refundReason 退款原因
     * @return 结果
     */
    @Override
    public int applyRefund(Long orderId, String refundReason) {
        MarketOrder updateOrder = new MarketOrder();
        updateOrder.setOrderId(orderId);
        updateOrder.setOrderStatus("5"); // 退款中
        updateOrder.setRefundReason(refundReason);
        updateOrder.setUpdateTime(DateUtils.getNowDate());

        int rows = marketOrderMapper.updateMarketOrder(updateOrder);
        if (rows > 0) {
            MarketOrder order = marketOrderMapper.selectMarketOrderById(orderId);
            if (order != null) {
                marketMessageService.sendNotification(order.getSellerId(), "申请退款通知", "买家申请退款，原因：" + refundReason, "0",
                        orderId, order.getBuyerId());
            }
        }
        return rows;
    }

    /**
     * 处理退款
     * 
     * @param orderId 订单ID
     * @param isAgree 是否同意
     * @return 结果
     */
    @Override
    @Transactional
    public int processRefund(Long orderId, boolean isAgree) {
        MarketOrder order = marketOrderMapper.selectMarketOrderById(orderId);
        if (order == null || !"5".equals(order.getOrderStatus())) {
            return 0;
        }

        MarketOrder updateOrder = new MarketOrder();
        updateOrder.setOrderId(orderId);

        if (isAgree) {
            updateOrder.setOrderStatus("6"); // 已退款
            // 恢复商品状态为在售
            marketGoodsMapper.updateGoodsStatus(order.getGoodsId(), "0");
        } else {
            // 拒绝退款，恢复原状态
            updateOrder.setOrderStatus(order.getOrderStatus());
        }
        updateOrder.setUpdateTime(DateUtils.getNowDate());

        int rows = marketOrderMapper.updateMarketOrder(updateOrder);
        if (rows > 0) {
            String title = isAgree ? "退款申请已通过" : "退款申请已拒绝";
            String content = isAgree ? "商家已同意您的退款申请，款项将原路返回。" : "商家拒绝了您的退款申请。";
            marketMessageService.sendNotification(order.getBuyerId(), title, content, "0", orderId,
                    order.getSellerId());
        }
        return rows;
    }

    @Override
    public java.math.BigDecimal selectTotalTradeAmount() {
        return marketOrderMapper.selectTotalTradeAmount();
    }

    @Override
    public java.util.List<java.util.Map<String, Object>> selectOrderTrendStatistical() {
        return marketOrderMapper.selectOrderTrendStatistical();
    }
}
