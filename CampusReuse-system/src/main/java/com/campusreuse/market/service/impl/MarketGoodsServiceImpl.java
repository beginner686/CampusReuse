package com.campusreuse.market.service.impl;

import java.util.List;
import com.campusreuse.common.utils.DateUtils;
import com.campusreuse.common.utils.SecurityUtils;
import com.campusreuse.common.core.domain.entity.SysUser;
import com.campusreuse.common.exception.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.campusreuse.market.mapper.MarketGoodsMapper;
import org.springframework.scheduling.annotation.Async;
import com.campusreuse.common.ai.IAIService;
import com.campusreuse.market.domain.MarketGoods;
import com.campusreuse.market.service.IMarketGoodsService;
import com.campusreuse.market.utils.AIAuditHelper;
import com.campusreuse.common.enums.AuditResult;
import com.campusreuse.common.constant.MarketConstants;
import com.campusreuse.common.utils.DesensitizedUtil;
import com.campusreuse.market.domain.vo.GoodsMallVO;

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

    @Autowired
    private AIAuditHelper aiAuditHelper;

    @Autowired
    private com.campusreuse.market.service.IMarketMessageService marketMessageService;

    /**
     * 查询商品
     * 
     * @param goodsId 商品主键
     * @return 商品
     */
    @Override
    public MarketGoods selectMarketGoodsById(Long goodsId) {
        MarketGoods goods = marketGoodsMapper.selectMarketGoodsById(goodsId);
        if (goods != null) {
            try {
                Long currentUserId = SecurityUtils.getUserId();
                // 非本人且非管理员，执行脱敏
                if (!SysUser.isAdmin(currentUserId) && !currentUserId.equals(goods.getSellerId())) {
                    goods.setContactWay(DesensitizedUtil.mobilePhone(goods.getContactWay()));
                }
            } catch (Exception e) {
                // 未登录或者其他情况，默认脱敏
                goods.setContactWay(DesensitizedUtil.mobilePhone(goods.getContactWay()));
            }
        }
        return goods;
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
        // 【修复】新发布商品默认下架，待审核通过后才上架
        marketGoods.setGoodsStatus(MarketConstants.GOODS_STATUS_OFF_SHELF); // 默认下架
        marketGoods.setAuditStatus(MarketConstants.AUDIT_STATUS_PENDING); // 默认待审核
        marketGoods.setViewCount(0);
        marketGoods.setFavoriteCount(0);

        // --- AI 自动审核逻辑开始 ---
        try {
            String auditContent = "标题：" + marketGoods.getGoodsTitle() + "\n描述：" + marketGoods.getGoodsDesc();
            AuditResult result = aiAuditHelper.audit(auditContent);

            if (AuditResult.PASS.equals(result)) {
                marketGoods.setAuditStatus(MarketConstants.AUDIT_STATUS_PASS); // 审核通过
                marketGoods.setAuditRemark("AI 自动审核：合规");
                // 【修复】AI审核通过时自动上架
                marketGoods.setGoodsStatus(MarketConstants.GOODS_STATUS_ON_SALE);
            } else if (AuditResult.REJECT.equals(result)) {
                marketGoods.setAuditStatus(MarketConstants.AUDIT_STATUS_REJECT); // 审核驳回
                marketGoods.setAuditRemark("AI 自动审核：涉嫌违规内容");
                // 驳回时保持下架状态
                marketGoods.setGoodsStatus(MarketConstants.GOODS_STATUS_OFF_SHELF);
            }
            // else MANUAL or Exception -> 保持 "0" 待审核（降级人工），商品保持下架
        } catch (Exception e) {
            // 兜底逻辑：记录日志但不影响主流程
            marketGoods.setAuditStatus(MarketConstants.AUDIT_STATUS_PENDING); // 保持待审核状态
            // 保持下架状态
        }
        // --- AI 自动审核逻辑结束 ---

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
     * 【修复】审核状态与商品状态联动：通过时上架，驳回时下架
     * 【新增】发送审核结果系统通知
     * 
     * @param goodsId     商品ID
     * @param auditStatus 审核状态
     * @param auditRemark 审核备注
     * @return 结果
     */
    @Override
    public int auditGoods(Long goodsId, String auditStatus, String auditRemark) {
        // 先查询商品信息（用于通知）
        MarketGoods existingGoods = marketGoodsMapper.selectMarketGoodsById(goodsId);

        MarketGoods goods = new MarketGoods();
        goods.setGoodsId(goodsId);
        goods.setAuditStatus(auditStatus);
        goods.setAuditRemark(auditRemark);
        goods.setUpdateTime(DateUtils.getNowDate());

        // 【修复】审核状态与商品状态联动
        String notificationContent;
        if (MarketConstants.AUDIT_STATUS_PASS.equals(auditStatus)) {
            // 审核通过 -> 自动上架
            goods.setGoodsStatus(MarketConstants.GOODS_STATUS_ON_SALE);
            notificationContent = "您的商品【" + existingGoods.getGoodsTitle() + "】已通过审核，现已上架。";
        } else if (MarketConstants.AUDIT_STATUS_REJECT.equals(auditStatus)) {
            // 审核驳回 -> 自动下架
            goods.setGoodsStatus(MarketConstants.GOODS_STATUS_OFF_SHELF);
            notificationContent = "您的商品【" + existingGoods.getGoodsTitle() + "】未通过审核，原因：" + auditRemark;
        } else {
            notificationContent = null;
        }

        int result = marketGoodsMapper.updateMarketGoods(goods);

        // 【新增】发送系统通知给卖家
        if (result > 0 && existingGoods != null && notificationContent != null) {
            try {
                marketMessageService.sendNotification(
                        existingGoods.getSellerId(), // 接收者：卖家
                        "商品审核通知", // 标题
                        notificationContent, // 内容
                        MarketConstants.MESSAGE_TYPE_NOTICE, // 类型：系统通知
                        goodsId, // 关联商品ID
                        null // 发送者：系统
                );
            } catch (Exception e) {
                // 通知发送失败不影响主流程
                System.err.println("商品审核通知发送失败: " + e.getMessage());
            }
        }

        return result;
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
        GoodsMallVO vo = marketGoodsMapper.selectGoodsMallById(goodsId);
        if (vo != null) {
            // 商城详情面向公众，一律执行脱敏以引导使用内置私信系统
            vo.setContactWay(DesensitizedUtil.mobilePhone(vo.getContactWay()));
        }
        return vo;
    }

    @Autowired
    private IAIService aiService;

    /**
     * 批量审核商品（异步）
     */
    @Async
    @Override
    public void batchAuditGoodsAsync(List<Long> goodsIds) {
        if (goodsIds == null || goodsIds.isEmpty()) {
            return;
        }

        for (Long id : goodsIds) {
            MarketGoods goods = selectMarketGoodsById(id);
            if (goods == null || !MarketConstants.AUDIT_STATUS_PENDING.equals(goods.getAuditStatus())) {
                continue;
            }

            try {
                String auditResult = aiService.auditContent(goods.getGoodsTitle(), goods.getGoodsDesc());
                String status = "合规".equals(auditResult) ? MarketConstants.AUDIT_STATUS_PASS
                        : MarketConstants.AUDIT_STATUS_REJECT;
                String remark = "AI自动审核：" + auditResult;
                auditGoods(id, status, remark);
            } catch (Exception e) {
                // 异步处理中，单个失败不影响整体
                System.err.println("AI 异步审核商品 [" + id + "] 失败: " + e.getMessage());
            }
        }
    }
}
