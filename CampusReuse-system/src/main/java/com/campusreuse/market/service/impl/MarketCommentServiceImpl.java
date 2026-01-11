package com.campusreuse.market.service.impl;

import java.util.List;
import java.util.Set;
import com.campusreuse.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.campusreuse.market.mapper.MarketCommentMapper;
import com.campusreuse.market.domain.MarketComment;
import com.campusreuse.market.service.IMarketCommentService;
import com.campusreuse.market.service.ISensitiveWordService;
import com.campusreuse.market.utils.AIAuditHelper;
import com.campusreuse.common.enums.AuditResult;

/**
 * 评论Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
@Service
public class MarketCommentServiceImpl implements IMarketCommentService {
    @Autowired
    private MarketCommentMapper marketCommentMapper;

    @Autowired
    private com.campusreuse.market.mapper.MarketGoodsMapper marketGoodsMapper;

    @Autowired
    private com.campusreuse.market.service.IMarketMessageService marketMessageService;

    @Autowired
    private com.campusreuse.market.mapper.MarketDemandMapper marketDemandMapper;

    @Autowired
    private ISensitiveWordService sensitiveWordService;

    @Autowired
    private AIAuditHelper aiAuditHelper;

    /**
     * 查询评论
     * 
     * @param commentId 评论主键
     * @return 评论
     */
    @Override
    public MarketComment selectMarketCommentById(Long commentId) {
        return marketCommentMapper.selectMarketCommentById(commentId);
    }

    /**
     * 查询评论列表
     * 
     * @param marketComment 评论
     * @return 评论
     */
    @Override
    public List<MarketComment> selectMarketCommentList(MarketComment marketComment) {
        return marketCommentMapper.selectMarketCommentList(marketComment);
    }

    /**
     * 新增评论
     * 
     * @param marketComment 评论
     * @return 结果
     */
    @Autowired
    private org.springframework.context.ApplicationEventPublisher eventPublisher;

    @Override
    public int insertMarketComment(MarketComment marketComment) {
        marketComment.setCreateTime(DateUtils.getNowDate());
        marketComment.setDelFlag("0");
        marketComment.setLikeCount(0);
        if (marketComment.getParentId() == null) {
            marketComment.setParentId(0L);
        }
        // 如果评分未设置，默认为0（表示普通留言，非评价）
        if (marketComment.getRating() == null) {
            marketComment.setRating(0);
        }
        // 如果是求购评论，goodsId可能为空，设置为0
        if (marketComment.getGoodsId() == null) {
            marketComment.setGoodsId(0L);
        }

        // 敏感词检测：命中直接拦截，不入库
        Set<String> hitWords = sensitiveWordService.check(marketComment.getContent());
        if (hitWords != null && !hitWords.isEmpty()) {
            // 命中敏感词，直接拦截，返回-1表示被拦截
            // 将命中的敏感词保存到评论对象中，供Controller读取并返回给前端
            marketComment.setHitWords(String.join(",", hitWords));
            return -1; // 特殊返回值，表示被敏感词拦截
        }

        // 未命中敏感词，正常保存
        marketComment.setStatus("0"); // 默认待审核

        // --- AI 自动审核逻辑开始 ---
        try {
            AuditResult result = aiAuditHelper.audit(marketComment.getContent());
            if (AuditResult.PASS.equals(result)) {
                marketComment.setStatus("1"); // 审核通过
                marketComment.setAuditRemark("AI 自动审核：合规");
            } else if (AuditResult.REJECT.equals(result)) {
                marketComment.setStatus("2"); // 审核驳回
                marketComment.setAuditRemark("AI 自动审核：涉嫌违规内容");
            }
            // else MANUAL or Exception -> 保持 "0" 待审核
        } catch (Exception e) {
            marketComment.setStatus("0");
        }
        // --- AI 自动审核逻辑结束 ---

        int rows = marketCommentMapper.insertMarketComment(marketComment);
        if (rows > 0) {
            // 如果评论审核未通过（状态不是1），则不发送通知
            if (!"1".equals(marketComment.getStatus())) {
                return rows;
            }
            try {
                // 发送通知
                Long targetUserId = null;
                String title = "收到新的评论";
                String content = "";
                Long targetId = 0L;
                String targetTitle = "";

                // 判断是否是对商品的评论
                if (marketComment.getGoodsId() != null && marketComment.getGoodsId() != 0L) {
                    targetId = marketComment.getGoodsId();
                    com.campusreuse.market.domain.MarketGoods goods = marketGoodsMapper
                            .selectMarketGoodsById(targetId);
                    if (goods != null) {
                        targetTitle = goods.getGoodsTitle();
                        if (marketComment.getParentId() == null || marketComment.getParentId() == 0L) {
                            targetUserId = goods.getSellerId(); // 目标是被评人（卖家）
                            content = "有人评论了您的商品【" + targetTitle + "】：" + marketComment.getContent();
                        }
                    }
                }
                // 判断是否是对求购的评论
                else if (marketComment.getDemandId() != null && marketComment.getDemandId() != 0L) {
                    targetId = marketComment.getDemandId();
                    com.campusreuse.market.domain.MarketDemand demand = marketDemandMapper
                            .selectMarketDemandById(targetId);
                    if (demand != null) {
                        targetTitle = demand.getTitle();
                        if (marketComment.getParentId() == null || marketComment.getParentId() == 0L) {
                            targetUserId = demand.getUserId();
                            content = "有人评论了您的求购【" + targetTitle + "】：" + marketComment.getContent();
                        }
                    }
                }

                if (marketComment.getParentId() != null && marketComment.getParentId() != 0L) {
                    // 回复评论
                    MarketComment parentComment = marketCommentMapper
                            .selectMarketCommentById(marketComment.getParentId());
                    if (parentComment != null) {
                        targetUserId = parentComment.getUserId();
                        title = "收到新的回复";
                        content = "有人在【" + targetTitle + "】下回复了您：" + marketComment.getContent();
                    }
                }

                // --- 信用分变动逻辑 Start ---
                // 只有对商品的评价才涉及信用分（求购评论暂时不算，或者算？）
                // 规则：收到 4-5 星评价 +2 (GET_GOOD_COMMENT), 收到 1-2 星评价 -10 (GET_BAD_COMMENT)
                // 只针对商品的主评价 (parentId == 0)
                if (targetUserId != null && (marketComment.getParentId() == null || marketComment.getParentId() == 0L)
                        && (marketComment.getGoodsId() != null && marketComment.getGoodsId() != 0L)) {
                    Integer rating = marketComment.getRating();
                    if (rating != null) {
                        if (rating >= 4) {
                            eventPublisher.publishEvent(new com.campusreuse.system.event.CreditEvent(this, targetUserId,
                                    "GET_GOOD_COMMENT", marketComment.getCommentId(), 2, "收到好评"));
                        } else if (rating <= 2) {
                            eventPublisher.publishEvent(new com.campusreuse.system.event.CreditEvent(this, targetUserId,
                                    "GET_BAD_COMMENT", marketComment.getCommentId(), -10, "收到差评"));
                        }
                    }
                }
                // --- 信用分变动逻辑 End ---

                if (targetUserId != null && !targetUserId.equals(marketComment.getUserId())) {
                    String msgType = "0";
                    if (marketComment.getDemandId() != null && marketComment.getDemandId() != 0L) {
                        msgType = "1";
                    }
                    marketMessageService.sendNotification(targetUserId, title, content, msgType, targetId,
                            marketComment.getUserId());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return rows;
    }

    /**
     * 修改评论
     * 
     * @param marketComment 评论
     * @return 结果
     */
    @Override
    public int updateMarketComment(MarketComment marketComment) {
        marketComment.setUpdateTime(DateUtils.getNowDate());
        return marketCommentMapper.updateMarketComment(marketComment);
    }

    /**
     * 批量删除评论
     * 
     * @param commentIds 需要删除的评论主键
     * @return 结果
     */
    @Override
    public int deleteMarketCommentByIds(Long[] commentIds) {
        return marketCommentMapper.deleteMarketCommentByIds(commentIds);
    }

    /**
     * 删除评论信息
     * 
     * @param commentId 评论主键
     * @return 结果
     */
    @Override
    public int deleteMarketCommentById(Long commentId) {
        return marketCommentMapper.deleteMarketCommentById(commentId);
    }

    /**
     * 查询商品的所有评论（树形结构）
     * 
     * @param goodsId 商品ID
     * @return 评论集合
     */
    @Override
    public List<MarketComment> selectCommentsByGoodsId(Long goodsId) {
        return marketCommentMapper.selectCommentsByGoodsId(goodsId);
    }

    /**
     * 查询求购的所有评论（树形结构）
     * 
     * @param demandId 求购ID
     * @return 评论集合
     */
    @Override
    public List<MarketComment> selectCommentsByDemandId(Long demandId) {
        return marketCommentMapper.selectCommentsByDemandId(demandId);
    }

    /**
     * 查询主评论列表（parent_id = 0），带回复数量统计
     * 
     * @param marketComment 查询条件
     * @return 主评论集合
     */
    @Override
    public List<MarketComment> selectMainCommentList(MarketComment marketComment) {
        return marketCommentMapper.selectMainCommentList(marketComment);
    }

    /**
     * 根据父评论ID查询子回复列表
     * 
     * @param parentId 父评论ID
     * @return 子回复集合
     */
    @Override
    public List<MarketComment> selectReplyListByParentId(Long parentId) {
        return marketCommentMapper.selectReplyListByParentId(parentId);
    }
}
