package com.campusreuse.common.constant;

/**
 * 校园二手交易系统 业务常量
 * 
 * @author campusreuse
 */
public class MarketConstants {

    /** 订单状态：待付款 */
    public static final String ORDER_STATUS_PENDING_PAY = "0";
    /** 订单状态：待发货 */
    public static final String ORDER_STATUS_PENDING_SHIP = "1";
    /** 订单状态：待收货 */
    public static final String ORDER_STATUS_PENDING_RECEIVE = "2";
    /** 订单状态：已完成 */
    public static final String ORDER_STATUS_COMPLETED = "3";
    /** 订单状态：已取消 */
    public static final String ORDER_STATUS_CANCELLED = "4";
    /** 订单状态：退款中 */
    public static final String ORDER_STATUS_REFUNDING = "5";
    /** 订单状态：已退款 */
    public static final String ORDER_STATUS_REFUNDED = "6";

    /** 支付状态：未支付 */
    public static final String PAY_STATUS_UNPAID = "0";
    /** 支付状态：已支付 */
    public static final String PAY_STATUS_PAID = "1";

    /** 商品状态：在售 */
    public static final String GOODS_STATUS_ON_SALE = "0";
    /** 商品状态：已售 */
    public static final String GOODS_STATUS_SOLD = "1";
    /** 商品状态：已下架 */
    public static final String GOODS_STATUS_OFF_SHELF = "2";

    /** 审核状态：待审核 */
    public static final String AUDIT_STATUS_PENDING = "0";
    /** 审核状态：审核通过 */
    public static final String AUDIT_STATUS_PASS = "1";
    /** 审核状态：审核拒绝 */
    public static final String AUDIT_STATUS_REJECT = "2";

    /** 消息类型：通知 */
    public static final String MESSAGE_TYPE_NOTICE = "0";
    /** 消息类型：私聊 */
    public static final String MESSAGE_TYPE_CHAT = "1";
    /** 消息类型：订单消息 */
    public static final String MESSAGE_TYPE_ORDER = "2";
}
