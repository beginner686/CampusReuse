package com.campusreuse.market.service;

import java.util.List;
import com.campusreuse.market.domain.MarketGoods;

/**
 * 商品Service接口
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public interface IMarketGoodsService {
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
     * 批量删除商品
     * 
     * @param goodsIds 需要删除的商品主键集合
     * @return 结果
     */
    public int deleteMarketGoodsByIds(Long[] goodsIds);

    /**
     * 删除商品信息
     * 
     * @param goodsId 商品主键
     * @return 结果
     */
    public int deleteMarketGoodsById(Long goodsId);

    /**
     * 增加浏览次数
     * 
     * @param goodsId 商品ID
     * @return 结果
     */
    public int incrementViewCount(Long goodsId);

    /**
     * 更新收藏次数
     * 
     * @param goodsId 商品ID
     * @param count   变化数量
     * @return 结果
     */
    public int updateFavoriteCount(Long goodsId, Integer count);

    /**
     * 更新商品状态
     * 
     * @param goodsId     商品ID
     * @param goodsStatus 商品状态
     * @return 结果
     */
    public int updateGoodsStatus(Long goodsId, String goodsStatus);

    /**
     * 审核商品
     * 
     * @param goodsId     商品ID
     * @param auditStatus 审核状态
     * @param auditRemark 审核备注
     * @return 结果
     */
    public int auditGoods(Long goodsId, String auditStatus, String auditRemark);

    /**
     * 查询商品大厅列表（仅已上架已审核的商品）
     * 
     * @param query 查询参数
     * @return 商品VO列表
     */
    public List<com.campusreuse.market.domain.vo.GoodsMallVO> selectGoodsMallList(
            com.campusreuse.market.domain.dto.GoodsMallQuery query);

    /**
     * 查询商品大厅详情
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
     * 查询分类统计数据
     * 
     * @return 统计列表
     */
    public java.util.List<java.util.Map<String, Object>> selectCategoryStatistical();

    /**
     * 批量审核商品（异步）
     * 
     * @param goodsIds 商品ID集合
     */
    public void batchAuditGoodsAsync(java.util.List<Long> goodsIds);
}
