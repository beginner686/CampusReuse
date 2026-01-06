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
import com.campusreuse.market.domain.MarketFavorite;
import com.campusreuse.market.service.IMarketFavoriteService;
import com.campusreuse.common.utils.poi.ExcelUtil;
import com.campusreuse.common.core.page.TableDataInfo;

/**
 * 收藏Controller
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
@RestController
@RequestMapping("/market/favorite")
public class MarketFavoriteController extends BaseController
{
    @Autowired
    private IMarketFavoriteService marketFavoriteService;

    /**
     * 查询收藏列表
     */
    @GetMapping("/list")
    public TableDataInfo list(MarketFavorite marketFavorite)
    {
        startPage();
        // 只查询当前用户的收藏
        marketFavorite.setUserId(getUserId());
        List<MarketFavorite> list = marketFavoriteService.selectMarketFavoriteList(marketFavorite);
        return getDataTable(list);
    }

    /**
     * 导出收藏列表
     */
    @PreAuthorize("@ss.hasPermi('market:favorite:export')")
    @Log(title = "收藏", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MarketFavorite marketFavorite)
    {
        List<MarketFavorite> list = marketFavoriteService.selectMarketFavoriteList(marketFavorite);
        ExcelUtil<MarketFavorite> util = new ExcelUtil<MarketFavorite>(MarketFavorite.class);
        util.exportExcel(response, list, "收藏数据");
    }

    /**
     * 获取收藏详细信息
     */
    @GetMapping(value = "/{favoriteId}")
    public AjaxResult getInfo(@PathVariable("favoriteId") Long favoriteId)
    {
        return success(marketFavoriteService.selectMarketFavoriteById(favoriteId));
    }

    /**
     * 新增收藏（添加或取消收藏）
     */
    @Log(title = "收藏", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MarketFavorite marketFavorite)
    {
        marketFavorite.setUserId(getUserId());
        marketFavorite.setCreateBy(getUsername());
        int result = marketFavoriteService.toggleFavorite(marketFavorite.getGoodsId(), getUserId());
        if (result > 0)
        {
            return success("收藏成功");
        }
        else
        {
            return success("取消收藏成功");
        }
    }

    /**
     * 检查是否已收藏
     */
    @GetMapping("/check/{goodsId}")
    public AjaxResult checkFavorite(@PathVariable("goodsId") Long goodsId)
    {
        boolean isFavorited = marketFavoriteService.isFavorited(goodsId, getUserId());
        return success(isFavorited);
    }

    /**
     * 删除收藏
     */
    @Log(title = "收藏", businessType = BusinessType.DELETE)
    @DeleteMapping("/{favoriteIds}")
    public AjaxResult remove(@PathVariable Long[] favoriteIds)
    {
        return toAjax(marketFavoriteService.deleteMarketFavoriteByIds(favoriteIds));
    }
}


