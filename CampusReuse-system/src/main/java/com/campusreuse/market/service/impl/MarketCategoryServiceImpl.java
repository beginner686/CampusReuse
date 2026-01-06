package com.campusreuse.market.service.impl;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import com.campusreuse.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.campusreuse.market.mapper.MarketCategoryMapper;
import com.campusreuse.market.domain.MarketCategory;
import com.campusreuse.market.service.IMarketCategoryService;

/**
 * 商品分类Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
@Service
public class MarketCategoryServiceImpl implements IMarketCategoryService 
{
    @Autowired
    private MarketCategoryMapper marketCategoryMapper;

    /**
     * 查询商品分类
     * 
     * @param categoryId 商品分类主键
     * @return 商品分类
     */
    @Override
    public MarketCategory selectMarketCategoryById(Long categoryId)
    {
        return marketCategoryMapper.selectMarketCategoryById(categoryId);
    }

    /**
     * 查询商品分类列表
     * 
     * @param marketCategory 商品分类
     * @return 商品分类
     */
    @Override
    public List<MarketCategory> selectMarketCategoryList(MarketCategory marketCategory)
    {
        return marketCategoryMapper.selectMarketCategoryList(marketCategory);
    }

    /**
     * 新增商品分类
     * 
     * @param marketCategory 商品分类
     * @return 结果
     */
    @Override
    public int insertMarketCategory(MarketCategory marketCategory)
    {
        marketCategory.setCreateTime(DateUtils.getNowDate());
        marketCategory.setDelFlag("0");
        if (marketCategory.getParentId() == null)
        {
            marketCategory.setParentId(0L);
        }
        if (marketCategory.getStatus() == null)
        {
            marketCategory.setStatus("0");
        }
        return marketCategoryMapper.insertMarketCategory(marketCategory);
    }

    /**
     * 修改商品分类
     * 
     * @param marketCategory 商品分类
     * @return 结果
     */
    @Override
    public int updateMarketCategory(MarketCategory marketCategory)
    {
        marketCategory.setUpdateTime(DateUtils.getNowDate());
        return marketCategoryMapper.updateMarketCategory(marketCategory);
    }

    /**
     * 批量删除商品分类
     * 
     * @param categoryIds 需要删除的商品分类主键
     * @return 结果
     */
    @Override
    public int deleteMarketCategoryByIds(Long[] categoryIds)
    {
        return marketCategoryMapper.deleteMarketCategoryByIds(categoryIds);
    }

    /**
     * 删除商品分类信息
     * 
     * @param categoryId 商品分类主键
     * @return 结果
     */
    @Override
    public int deleteMarketCategoryById(Long categoryId)
    {
        return marketCategoryMapper.deleteMarketCategoryById(categoryId);
    }

    /**
     * 查询分类树列表
     * 
     * @return 分类集合
     */
    @Override
    public List<MarketCategory> selectCategoryTree()
    {
        List<MarketCategory> categories = marketCategoryMapper.selectCategoryTree();
        return buildCategoryTree(categories);
    }

    /**
     * 构建分类树
     */
    private List<MarketCategory> buildCategoryTree(List<MarketCategory> categories)
    {
        List<MarketCategory> returnList = new ArrayList<>();
        List<Long> tempList = new ArrayList<>();
        for (MarketCategory category : categories)
        {
            tempList.add(category.getCategoryId());
        }
        for (Iterator<MarketCategory> iterator = categories.iterator(); iterator.hasNext();)
        {
            MarketCategory category = iterator.next();
            // 如果是顶级节点, 遍历该父节点的所有子节点
            if (!tempList.contains(category.getParentId()))
            {
                recursionFn(categories, category);
                returnList.add(category);
            }
        }
        if (returnList.isEmpty())
        {
            returnList = categories;
        }
        return returnList;
    }

    /**
     * 递归列表
     */
    private void recursionFn(List<MarketCategory> list, MarketCategory t)
    {
        // 得到子节点列表
        List<MarketCategory> childList = getChildList(list, t);
        // 设置子节点列表
        for (MarketCategory tChild : childList)
        {
            if (hasChild(list, tChild))
            {
                // 判断是否有子节点
                recursionFn(list, tChild);
            }
        }
    }

    /**
     * 得到子节点列表
     */
    private List<MarketCategory> getChildList(List<MarketCategory> list, MarketCategory t)
    {
        List<MarketCategory> tlist = new ArrayList<>();
        Iterator<MarketCategory> it = list.iterator();
        while (it.hasNext())
        {
            MarketCategory n = it.next();
            if (n.getParentId().longValue() == t.getCategoryId().longValue())
            {
                tlist.add(n);
            }
        }
        return tlist;
    }

    /**
     * 判断是否有子节点
     */
    private boolean hasChild(List<MarketCategory> list, MarketCategory t)
    {
        return getChildList(list, t).size() > 0;
    }
}


