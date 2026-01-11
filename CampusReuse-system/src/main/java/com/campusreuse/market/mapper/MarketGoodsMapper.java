package com.campusreuse.market.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.campusreuse.market.domain.MarketGoods;

/**
 * 商品Mapper接口
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public interface MarketGoodsMapper {
    /**
     * 查询商品
     * 
     * @param goodsId 商品主键
     * @return 商品
     */
    public MarketGoods selectMarketGoodsById(Long goodsId);

    /**
     * 查询商品列表
     * 
     * @param marketGoods 商品
     * @return 商品集合
     */
    public List<MarketGoods> selectMarketGoodsList(MarketGoods marketGoods);

    /**
     * 新增商品
     * 
     * @param marketGoods 商品
     * @return 结果
     */
    public int insertMarketGoods(MarketGoods marketGoods);

    /**
     * 修改商品
     * 
     * @param marketGoods 商品
     * @return 结果
     */
    public int updateMarketGoods(MarketGoods marketGoods);

    /**
     * 删除商品
     * 
     * @param goodsId 商品主键
     * @return 结果
     */
    public int deleteMarketGoodsById(Long goodsId);

    /**
     * 批量删除商品
     * 
     * @param goodsIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteMarketGoodsByIds(Long[] goodsIds);

    /**
     * 更新商品浏览次数
     * 
     * @param goodsId 商品ID
     * @return 结果
     */
    public int updateViewCount(Long goodsId);

    /**
     * 更新商品收藏次数
     * 
     * @param goodsId 商品ID
     * @param count   变化数量（正数增加，负数减少）
     * @return 结果
     */
    public int updateFavoriteCount(@Param("goodsId") Long goodsId, @Param("count") Integer count);

    /**
     * 更新商品状态
     * 
     * @param goodsId     商品ID
     * @param goodsStatus 商品状态
     * @return 结果
     */
    public int updateGoodsStatus(@Param("goodsId") Long goodsId, @Param("goodsStatus") String goodsStatus);

    /**
     * 扣减库存（乐观锁）
     * 
     * @param goodsId 商品ID
     * @return 影响行数
     */
    public int reduceStock(@Param("goodsId") Long goodsId);

    /**
     * 查询商品大厅列表（仅已上架已审核的商品）
     * 
     * @param query 查询参数
     * @return 商品VO列表
     */
    public java.util.List<com.campusreuse.market.domain.vo.GoodsMallVO> selectGoodsMallList(
            com.campusreuse.market.domain.dto.GoodsMallQuery query);

    /**
     * 查询商品大厅详情（仅已上架已审核的商品）
     * 
     * @param goodsId 商品ID
     * @return 商品VO
     */
    public com.campusreuse.market.domain.vo.GoodsMallVO selectGoodsMallById(Long goodsId);

    /**
     * 查询商品总数
     * 
     * @param marketGoods 过滤条件
     * @return 商品总数
     */
    public int selectMarketGoodsCount(MarketGoods marketGoods);

    /**
     * 查询商品分类占比统计
     * 
     * @return 统计列表
     */
    public java.util.List<java.util.Map<String, Object>> selectCategoryStatistical();
}
