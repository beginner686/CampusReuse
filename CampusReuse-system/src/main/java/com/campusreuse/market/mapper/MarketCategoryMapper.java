package com.campusreuse.market.mapper;

import java.util.List;
import com.campusreuse.market.domain.MarketCategory;

/**
 * 商品分类Mapper接口
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public interface MarketCategoryMapper 
{
    /**
     * 查询商品分类
     * 
     * @param categoryId 商品分类主键
     * @return 商品分类
     */
    public MarketCategory selectMarketCategoryById(Long categoryId);

    /**
     * 查询商品分类列表
     * 
     * @param marketCategory 商品分类
     * @return 商品分类集合
     */
    public List<MarketCategory> selectMarketCategoryList(MarketCategory marketCategory);

    /**
     * 新增商品分类
     * 
     * @param marketCategory 商品分类
     * @return 结果
     */
    public int insertMarketCategory(MarketCategory marketCategory);

    /**
     * 修改商品分类
     * 
     * @param marketCategory 商品分类
     * @return 结果
     */
    public int updateMarketCategory(MarketCategory marketCategory);

    /**
     * 删除商品分类
     * 
     * @param categoryId 商品分类主键
     * @return 结果
     */
    public int deleteMarketCategoryById(Long categoryId);

    /**
     * 批量删除商品分类
     * 
     * @param categoryIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteMarketCategoryByIds(Long[] categoryIds);

    /**
     * 查询分类树列表
     * 
     * @return 分类集合
     */
    public List<MarketCategory> selectCategoryTree();
}

