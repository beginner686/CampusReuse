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
import com.campusreuse.market.domain.MarketCategory;
import com.campusreuse.market.service.IMarketCategoryService;
import com.campusreuse.common.utils.poi.ExcelUtil;
import com.campusreuse.common.core.page.TableDataInfo;

/**
 * 商品分类Controller
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
@RestController
@RequestMapping("/market/category")
public class MarketCategoryController extends BaseController
{
    @Autowired
    private IMarketCategoryService marketCategoryService;

    /**
     * 查询商品分类列表
     */
    @GetMapping("/list")
    public TableDataInfo list(MarketCategory marketCategory)
    {
        startPage();
        List<MarketCategory> list = marketCategoryService.selectMarketCategoryList(marketCategory);
        return getDataTable(list);
    }

    /**
     * 查询分类树列表
     */
    @GetMapping("/tree")
    public AjaxResult tree()
    {
        List<MarketCategory> list = marketCategoryService.selectCategoryTree();
        return success(list);
    }

    /**
     * 导出商品分类列表
     */
    @PreAuthorize("@ss.hasPermi('market:category:export')")
    @Log(title = "商品分类", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MarketCategory marketCategory)
    {
        List<MarketCategory> list = marketCategoryService.selectMarketCategoryList(marketCategory);
        ExcelUtil<MarketCategory> util = new ExcelUtil<MarketCategory>(MarketCategory.class);
        util.exportExcel(response, list, "商品分类数据");
    }

    /**
     * 获取商品分类详细信息
     */
    @GetMapping(value = "/{categoryId}")
    public AjaxResult getInfo(@PathVariable("categoryId") Long categoryId)
    {
        return success(marketCategoryService.selectMarketCategoryById(categoryId));
    }

    /**
     * 新增商品分类
     */
    @PreAuthorize("@ss.hasPermi('market:category:add')")
    @Log(title = "商品分类", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MarketCategory marketCategory)
    {
        marketCategory.setCreateBy(getUsername());
        return toAjax(marketCategoryService.insertMarketCategory(marketCategory));
    }

    /**
     * 修改商品分类
     */
    @PreAuthorize("@ss.hasPermi('market:category:edit')")
    @Log(title = "商品分类", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MarketCategory marketCategory)
    {
        marketCategory.setUpdateBy(getUsername());
        return toAjax(marketCategoryService.updateMarketCategory(marketCategory));
    }

    /**
     * 删除商品分类
     */
    @PreAuthorize("@ss.hasPermi('market:category:remove')")
    @Log(title = "商品分类", businessType = BusinessType.DELETE)
    @DeleteMapping("/{categoryIds}")
    public AjaxResult remove(@PathVariable Long[] categoryIds)
    {
        return toAjax(marketCategoryService.deleteMarketCategoryByIds(categoryIds));
    }
}


