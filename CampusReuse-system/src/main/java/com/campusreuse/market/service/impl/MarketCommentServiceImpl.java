package com.campusreuse.market.service.impl;

import java.util.List;
import com.campusreuse.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.campusreuse.market.mapper.MarketCommentMapper;
import com.campusreuse.market.domain.MarketComment;
import com.campusreuse.market.service.IMarketCommentService;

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
    @Override
    public int insertMarketComment(MarketComment marketComment) {
        marketComment.setCreateTime(DateUtils.getNowDate());
        marketComment.setDelFlag("0");
        marketComment.setStatus("0");
        marketComment.setLikeCount(0);
        if (marketComment.getParentId() == null) {
            marketComment.setParentId(0L);
        }
        // 如果是求购评论，goodsId可能为空，设置为0
        if (marketComment.getGoodsId() == null) {
            marketComment.setGoodsId(0L);
        }
        int rows = marketCommentMapper.insertMarketComment(marketComment);
        if (rows > 0) {
            try {
                // 发送通知
                Long targetUserId = null;
                String title = "收到新的评论";
                String content = "";
                Long targetId = 0L;
                String targetTitle = "";

                if (marketComment.getGoodsId() != null && marketComment.getGoodsId() != 0L) {
                    targetId = marketComment.getGoodsId();
                    com.campusreuse.market.domain.MarketGoods goods = marketGoodsMapper
                            .selectMarketGoodsById(targetId);
                    if (goods != null) {
                        targetTitle = goods.getGoodsTitle();
                        if (marketComment.getParentId() == null || marketComment.getParentId() == 0L) {
                            targetUserId = goods.getSellerId();
                            content = "有人评论了您的商品【" + targetTitle + "】：" + marketComment.getContent();
                        }
                    }
                } else if (marketComment.getDemandId() != null && marketComment.getDemandId() != 0L) {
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
}
