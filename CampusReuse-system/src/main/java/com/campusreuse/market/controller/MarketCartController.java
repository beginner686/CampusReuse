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
import com.campusreuse.market.domain.MarketCart;
import com.campusreuse.market.service.IMarketCartService;
import com.campusreuse.common.utils.poi.ExcelUtil;
import com.campusreuse.common.core.page.TableDataInfo;

/**
 * 购物车Controller
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
@RestController
@RequestMapping("/market/cart")
public class MarketCartController extends BaseController {
    @Autowired
    private IMarketCartService marketCartService;

    /**
     * 查询购物车列表
     */
    @GetMapping("/list")
    public TableDataInfo list(MarketCart marketCart) {
        startPage();
        // 只查询当前用户的购物车
        marketCart.setUserId(getUserId());
        List<MarketCart> list = marketCartService.selectMarketCartList(marketCart);
        return getDataTable(list);
    }

    /**
     * 导出购物车列表
     */
    @PreAuthorize("@ss.hasPermi('market:cart:export')")
    @Log(title = "购物车", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MarketCart marketCart) {
        List<MarketCart> list = marketCartService.selectMarketCartList(marketCart);
        ExcelUtil<MarketCart> util = new ExcelUtil<MarketCart>(MarketCart.class);
        util.exportExcel(response, list, "购物车数据");
    }

    /**
     * 获取购物车详细信息
     */
    @GetMapping(value = "/{cartId}")
    public AjaxResult getInfo(@PathVariable("cartId") Long cartId) {
        return success(marketCartService.selectMarketCartById(cartId));
    }

    /**
     * 新增购物车（添加商品到购物车）
     */
    @Log(title = "购物车", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MarketCart marketCart) {
        marketCart.setUserId(getUserId());
        marketCart.setCreateBy(getUsername());
        Integer quantity = marketCart.getQuantity() != null ? marketCart.getQuantity() : 1;
        return toAjax(marketCartService.addToCart(marketCart.getGoodsId(), quantity, getUserId()));
    }

    /**
     * 修改购物车
     */
    @Log(title = "购物车", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MarketCart marketCart) {
        marketCart.setUpdateBy(getUsername());
        return toAjax(marketCartService.updateMarketCart(marketCart));
    }

    /**
     * 更新购物车数量
     */
    @PutMapping("/quantity/{cartId}")
    public AjaxResult updateQuantity(@PathVariable("cartId") Long cartId, @RequestBody MarketCart marketCart) {
        return toAjax(marketCartService.updateQuantity(cartId, marketCart.getQuantity()));
    }

    /**
     * 删除购物车
     */
    @Log(title = "购物车", businessType = BusinessType.DELETE)
    @DeleteMapping("/{cartIds}")
    public AjaxResult remove(@PathVariable Long[] cartIds) {
        return toAjax(marketCartService.deleteMarketCartByIds(cartIds));
    }

    /**
     * 清空购物车
     */
    @Log(title = "购物车", businessType = BusinessType.DELETE)
    @PostMapping("/clear")
    public AjaxResult clearCart() {
        return toAjax(marketCartService.clearCart(getUserId()));
    }

    /**
     * 检查商品是否在购物车中
     */
    @GetMapping("/check/{goodsId}")
    public AjaxResult checkInCart(@PathVariable("goodsId") Long goodsId) {
        boolean inCart = marketCartService.isGoodsInCart(goodsId, getUserId());
        return success(inCart);
    }
}
