package com.campusreuse.market.service.impl;

import java.util.List;
import com.campusreuse.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.campusreuse.market.mapper.MarketGoodsMapper;
import com.campusreuse.market.domain.MarketGoods;
import com.campusreuse.market.service.IMarketGoodsService;

/**
 * 商品Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
@Service
public class MarketGoodsServiceImpl implements IMarketGoodsService {
    @Autowired
    private MarketGoodsMapper marketGoodsMapper;

    /**
     * 查询商品
     * 
     * @param goodsId 商品主键
     * @return 商品
     */
    @Override
    public MarketGoods selectMarketGoodsById(Long goodsId) {
        return marketGoodsMapper.selectMarketGoodsById(goodsId);
    }

    /**
     * 查询商品列表
     * 
     * @param marketGoods 商品
     * @return 商品
     */
    @Override
    public List<MarketGoods> selectMarketGoodsList(MarketGoods marketGoods) {
        return marketGoodsMapper.selectMarketGoodsList(marketGoods);
    }

    /**
     * 新增商品
     * 
     * @param marketGoods 商品
     * @return 结果
     */
    @Override
    public int insertMarketGoods(MarketGoods marketGoods) {
        marketGoods.setCreateTime(DateUtils.getNowDate());
        marketGoods.setDelFlag("0");
        marketGoods.setGoodsStatus("0"); // 默认在售
        marketGoods.setAuditStatus("0"); // 默认待审核
        marketGoods.setViewCount(0);
        marketGoods.setFavoriteCount(0);
        return marketGoodsMapper.insertMarketGoods(marketGoods);
    }

    /**
     * 修改商品
     * 
     * @param marketGoods 商品
     * @return 结果
     */
    @Override
    public int updateMarketGoods(MarketGoods marketGoods) {
        marketGoods.setUpdateTime(DateUtils.getNowDate());
        return marketGoodsMapper.updateMarketGoods(marketGoods);
    }

    /**
     * 批量删除商品
     * 
     * @param goodsIds 需要删除的商品主键
     * @return 结果
     */
    @Override
    public int deleteMarketGoodsByIds(Long[] goodsIds) {
        return marketGoodsMapper.deleteMarketGoodsByIds(goodsIds);
    }

    /**
     * 删除商品信息
     * 
     * @param goodsId 商品主键
     * @return 结果
     */
    @Override
    public int deleteMarketGoodsById(Long goodsId) {
        return marketGoodsMapper.deleteMarketGoodsById(goodsId);
    }

    /**
     * 增加浏览次数
     * 
     * @param goodsId 商品ID
     * @return 结果
     */
    @Override
    public int incrementViewCount(Long goodsId) {
        return marketGoodsMapper.updateViewCount(goodsId);
    }

    /**
     * 更新收藏次数
     * 
     * @param goodsId 商品ID
     * @param count   变化数量
     * @return 结果
     */
    @Override
    public int updateFavoriteCount(Long goodsId, Integer count) {
        return marketGoodsMapper.updateFavoriteCount(goodsId, count);
    }

    /**
     * 更新商品状态
     * 
     * @param goodsId     商品ID
     * @param goodsStatus 商品状态
     * @return 结果
     */
    @Override
    public int updateGoodsStatus(Long goodsId, String goodsStatus) {
        return marketGoodsMapper.updateGoodsStatus(goodsId, goodsStatus);
    }

    /**
     * 审核商品
     * 
     * @param goodsId     商品ID
     * @param auditStatus 审核状态
     * @param auditRemark 审核备注
     * @return 结果
     */
    @Override
    public int auditGoods(Long goodsId, String auditStatus, String auditRemark) {
        MarketGoods goods = new MarketGoods();
        goods.setGoodsId(goodsId);
        goods.setAuditStatus(auditStatus);
        goods.setAuditRemark(auditRemark);
        goods.setUpdateTime(DateUtils.getNowDate());
        return marketGoodsMapper.updateMarketGoods(goods);
    }

    /**
     * 查询商品大厅列表（仅已上架已审核的商品）
     * 
     * @param query 查询参数
     * @return 商品VO列表
     */
    @Override
    public java.util.List<com.campusreuse.market.domain.vo.GoodsMallVO> selectGoodsMallList(
            com.campusreuse.market.domain.dto.GoodsMallQuery query) {
        return marketGoodsMapper.selectGoodsMallList(query);
    }

    /**
     * 查询商品大厅详情
     * 
     * @param goodsId 商品ID
     * @return 商品VO
     */
    @Override
    public com.campusreuse.market.domain.vo.GoodsMallVO selectGoodsMallById(Long goodsId) {
        return marketGoodsMapper.selectGoodsMallById(goodsId);
    }
}
