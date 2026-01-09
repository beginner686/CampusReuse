package com.campusreuse.market.service.impl;

import java.util.List;
import com.campusreuse.common.utils.DateUtils;
import com.campusreuse.common.utils.SecurityUtils;
import com.campusreuse.common.core.domain.entity.SysUser;
import com.campusreuse.common.exception.ServiceException;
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
     * 查询商品列表（带数据权限过滤）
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
        // 设置卖家ID为当前登录用户
        marketGoods.setSellerId(SecurityUtils.getUserId());
        marketGoods.setCreateBy(SecurityUtils.getUsername());
        marketGoods.setCreateTime(DateUtils.getNowDate());
        marketGoods.setDelFlag("0");
        marketGoods.setGoodsStatus("0"); // 默认在售
        marketGoods.setAuditStatus("0"); // 默认待审核
        marketGoods.setViewCount(0);
        marketGoods.setFavoriteCount(0);
        return marketGoodsMapper.insertMarketGoods(marketGoods);
    }

    /**
     * 修改商品（带权限校验）
     * 
     * @param marketGoods 商品
     * @return 结果
     */
    @Override
    public int updateMarketGoods(MarketGoods marketGoods) {
        // 权限校验：非管理员只能修改自己的商品
        checkGoodsPermission(marketGoods.getGoodsId());
        marketGoods.setUpdateBy(SecurityUtils.getUsername());
        marketGoods.setUpdateTime(DateUtils.getNowDate());
        return marketGoodsMapper.updateMarketGoods(marketGoods);
    }

    /**
     * 批量删除商品（带权限校验）
     * 
     * @param goodsIds 需要删除的商品主键
     * @return 结果
     */
    @Override
    public int deleteMarketGoodsByIds(Long[] goodsIds) {
        // 权限校验：非管理员只能删除自己的商品
        for (Long goodsId : goodsIds) {
            checkGoodsPermission(goodsId);
        }
        return marketGoodsMapper.deleteMarketGoodsByIds(goodsIds);
    }

    /**
     * 删除商品信息（带权限校验）
     * 
     * @param goodsId 商品主键
     * @return 结果
     */
    @Override
    public int deleteMarketGoodsById(Long goodsId) {
        // 权限校验
        checkGoodsPermission(goodsId);
        return marketGoodsMapper.deleteMarketGoodsById(goodsId);
    }

    /**
     * 校验商品操作权限
     * 非管理员用户只能操作自己发布的商品
     * 
     * @param goodsId 商品ID
     */
    private void checkGoodsPermission(Long goodsId) {
        Long userId = SecurityUtils.getUserId();
        // 管理员跳过权限校验
        if (SysUser.isAdmin(userId)) {
            return;
        }
        // 查询商品信息
        MarketGoods goods = marketGoodsMapper.selectMarketGoodsById(goodsId);
        if (goods == null) {
            throw new ServiceException("商品不存在");
        }
        // 校验是否为商品所有者
        if (!userId.equals(goods.getSellerId())) {
            throw new ServiceException("您无权操作他人的商品");
        }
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

    @Override
    public int selectMarketGoodsCount(MarketGoods marketGoods) {
        return marketGoodsMapper.selectMarketGoodsCount(marketGoods);
    }

    @Override
    public java.util.List<java.util.Map<String, Object>> selectCategoryStatistical() {
        return marketGoodsMapper.selectCategoryStatistical();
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
