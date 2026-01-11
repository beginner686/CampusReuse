package com.campusreuse.market.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.campusreuse.common.annotation.Log;
import com.campusreuse.common.core.controller.BaseController;
import com.campusreuse.common.core.domain.AjaxResult;
import com.campusreuse.common.enums.BusinessType;
import com.campusreuse.market.domain.MarketOrder;
import com.campusreuse.market.service.IMarketOrderService;
import com.campusreuse.common.utils.poi.ExcelUtil;
import com.campusreuse.common.core.page.TableDataInfo;

/**
 * 订单Controller
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
@RestController
@RequestMapping("/market/order")
public class MarketOrderController extends BaseController {
    @Autowired
    private IMarketOrderService marketOrderService;

    /**
     * 查询订单列表
     */
    @GetMapping("/list")
    public TableDataInfo list(MarketOrder marketOrder) {
        startPage();
        List<MarketOrder> list = marketOrderService.selectMarketOrderList(marketOrder);
        return getDataTable(list);
    }

    /**
     * 导出订单列表
     */
    @PreAuthorize("@ss.hasPermi('market:order:export')")
    @Log(title = "订单", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MarketOrder marketOrder) {
        List<MarketOrder> list = marketOrderService.selectMarketOrderList(marketOrder);
        ExcelUtil<MarketOrder> util = new ExcelUtil<MarketOrder>(MarketOrder.class);
        util.exportExcel(response, list, "订单数据");
    }

    /**
     * 获取订单详细信息
     */
    @GetMapping(value = "/{orderId}")
    public AjaxResult getInfo(@PathVariable("orderId") Long orderId) {
        MarketOrder order = marketOrderService.selectMarketOrderById(orderId);
        if (order == null) {
            return error("订单不存在");
        }

        // 权限校验：只有管理员、买家、卖家能查看
        Long userId = getUserId();
        if (!com.campusreuse.common.core.domain.entity.SysUser.isAdmin(userId)
                && !userId.equals(order.getBuyerId())
                && !userId.equals(order.getSellerId())) {
            return error("无权访问该订单信息");
        }

        // 隐私处理：如果是面交（模拟逻辑，后续可扩展），可以脱敏地址
        // if ("1".equals(order.getTradeType())) {
        // order.setReceiverAddress("约定地点：" + order.getReceiverAddress());
        // }

        return success(order);
    }

    /**
     * 新增订单（创建订单）
     */
    @Log(title = "订单", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MarketOrder marketOrder) {
        marketOrder.setBuyerId(getUserId());
        marketOrder.setCreateBy(getUsername());
        int rows = marketOrderService.createOrder(marketOrder);
        if (rows > 0) {
            return success(marketOrder.getOrderId());
        } else if (rows == -1) {
            return error("商品不存在");
        } else if (rows == -2) {
            return error("不能购买自己发布的商品");
        }
        return error("创建订单失败");
    }

    /**
     * 修改订单
     */
    @PreAuthorize("@ss.hasPermi('market:order:edit')")
    @Log(title = "订单", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MarketOrder marketOrder) {
        MarketOrder order = marketOrderService.selectMarketOrderById(marketOrder.getOrderId());
        if (order == null) {
            return error("订单不存在");
        }
        // 权限校验：只有管理员或买家（修改收货信息）能操作
        Long userId = getUserId();
        if (!com.campusreuse.common.core.domain.entity.SysUser.isAdmin(userId)
                && !userId.equals(order.getBuyerId())) {
            return error("无权修改该订单");
        }
        marketOrder.setUpdateBy(getUsername());
        return toAjax(marketOrderService.updateMarketOrder(marketOrder));
    }

    /**
     * 删除订单
     */
    @PreAuthorize("@ss.hasPermi('market:order:remove')")
    @Log(title = "订单", businessType = BusinessType.DELETE)
    @DeleteMapping("/{orderIds}")
    public AjaxResult remove(@PathVariable Long[] orderIds) {
        for (Long id : orderIds) {
            MarketOrder order = marketOrderService.selectMarketOrderById(id);
            if (order != null) {
                Long userId = getUserId();
                if (!com.campusreuse.common.core.domain.entity.SysUser.isAdmin(userId)
                        && !userId.equals(order.getBuyerId())
                        && !userId.equals(order.getSellerId())) {
                    return error("订单 " + id + " 无权删除");
                }
            }
        }
        return toAjax(marketOrderService.deleteMarketOrderByIds(orderIds));
    }

    /**
     * 支付订单
     */
    @PostMapping("/pay/{orderId}")
    public AjaxResult payOrder(@PathVariable("orderId") Long orderId, @RequestBody MarketOrder order) {
        MarketOrder originOrder = marketOrderService.selectMarketOrderById(orderId);
        if (originOrder == null) {
            return error("订单不存在");
        }
        if (!getUserId().equals(originOrder.getBuyerId())) {
            return error("只有买家才能支付该订单");
        }
        return toAjax(marketOrderService.payOrder(orderId, order.getPayWay()));
    }

    /**
     * 取消订单
     */
    @PostMapping("/cancel/{orderId}")
    public AjaxResult cancelOrder(@PathVariable("orderId") Long orderId, @RequestBody MarketOrder order) {
        MarketOrder originOrder = marketOrderService.selectMarketOrderById(orderId);
        if (originOrder == null) {
            return error("订单不存在");
        }
        Long userId = getUserId();
        if (!userId.equals(originOrder.getBuyerId()) && !userId.equals(originOrder.getSellerId())) {
            return error("无权取消该订单");
        }
        return toAjax(marketOrderService.cancelOrder(orderId, order.getCancelReason()));
    }

    /**
     * 发货
     */
    @Log(title = "订单发货", businessType = BusinessType.UPDATE)
    @PostMapping("/ship/{orderId}")
    public AjaxResult shipOrder(@PathVariable("orderId") Long orderId) {
        // 验证当前用户是否是卖家
        MarketOrder order = marketOrderService.selectMarketOrderById(orderId);
        if (order == null) {
            return error("订单不存在");
        }
        if (!getUserId().equals(order.getSellerId())) {
            return error("只有卖家才能发货");
        }
        return toAjax(marketOrderService.shipOrder(orderId));
    }

    /**
     * 确认收货
     */
    @PostMapping("/receive/{orderId}")
    public AjaxResult confirmReceive(@PathVariable("orderId") Long orderId) {
        MarketOrder originOrder = marketOrderService.selectMarketOrderById(orderId);
        if (originOrder == null) {
            return error("订单不存在");
        }
        if (!getUserId().equals(originOrder.getBuyerId())) {
            return error("只有买家才能确认收货");
        }
        return toAjax(marketOrderService.confirmReceive(orderId));
    }

    /**
     * 申请退款
     */
    @PostMapping("/refund/{orderId}")
    public AjaxResult applyRefund(@PathVariable("orderId") Long orderId, @RequestBody MarketOrder order) {
        MarketOrder originOrder = marketOrderService.selectMarketOrderById(orderId);
        if (originOrder == null) {
            return error("订单不存在");
        }
        if (!getUserId().equals(originOrder.getBuyerId())) {
            return error("只有买家才能申请退款");
        }
        return toAjax(marketOrderService.applyRefund(orderId, order.getRefundReason()));
    }

    /**
     * 处理退款
     */
    @Log(title = "订单退款处理", businessType = BusinessType.UPDATE)
    @PostMapping("/refund/process/{orderId}")
    public AjaxResult processRefund(@PathVariable("orderId") Long orderId, @RequestBody MarketOrder order) {
        MarketOrder originOrder = marketOrderService.selectMarketOrderById(orderId);
        if (originOrder == null) {
            return error("订单不存在");
        }
        Long userId = getUserId();
        if (!userId.equals(originOrder.getSellerId())
                && !com.campusreuse.common.core.domain.entity.SysUser.isAdmin(userId)) {
            return error("无权处理该退款");
        }
        boolean isAgree = "1".equals(order.getOrderStatus());
        return toAjax(marketOrderService.processRefund(orderId, isAgree));
    }

    /**
     * 获取订单交易趋势统计
     */
    @GetMapping("/trend")
    public AjaxResult getOrderTrend() {
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        // 总成交额
        data.put("tradeAmount", marketOrderService.selectTotalTradeAmount());

        // 趋势数据
        java.util.List<java.util.Map<String, Object>> trendList = marketOrderService.selectOrderTrendStatistical();
        java.util.List<String> dateList = new java.util.ArrayList<>();
        java.util.List<Long> orderList = new java.util.ArrayList<>();
        java.util.List<java.math.BigDecimal> amountList = new java.util.ArrayList<>();

        for (java.util.Map<String, Object> map : trendList) {
            dateList.add(String.valueOf(map.get("day")));
            orderList.add((Long) map.get("count"));
            amountList.add((java.math.BigDecimal) map.get("amount"));
        }

        data.put("dateList", dateList);
        data.put("orderList", orderList);
        data.put("amountList", amountList);

        return AjaxResult.success(data);
    }
}
