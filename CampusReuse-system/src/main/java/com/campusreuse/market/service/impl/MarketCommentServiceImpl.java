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
public class MarketCommentServiceImpl implements IMarketCommentService 
{
    @Autowired
    private MarketCommentMapper marketCommentMapper;

    /**
     * 查询评论
     * 
     * @param commentId 评论主键
     * @return 评论
     */
    @Override
    public MarketComment selectMarketCommentById(Long commentId)
    {
        return marketCommentMapper.selectMarketCommentById(commentId);
    }

    /**
     * 查询评论列表
     * 
     * @param marketComment 评论
     * @return 评论
     */
    @Override
    public List<MarketComment> selectMarketCommentList(MarketComment marketComment)
    {
        return marketCommentMapper.selectMarketCommentList(marketComment);
    }

    /**
     * 新增评论
     * 
     * @param marketComment 评论
     * @return 结果
     */
    @Override
    public int insertMarketComment(MarketComment marketComment)
    {
        marketComment.setCreateTime(DateUtils.getNowDate());
        marketComment.setDelFlag("0");
        marketComment.setStatus("0");
        marketComment.setLikeCount(0);
        if (marketComment.getParentId() == null)
        {
            marketComment.setParentId(0L);
        }
        return marketCommentMapper.insertMarketComment(marketComment);
    }

    /**
     * 修改评论
     * 
     * @param marketComment 评论
     * @return 结果
     */
    @Override
    public int updateMarketComment(MarketComment marketComment)
    {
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
    public int deleteMarketCommentByIds(Long[] commentIds)
    {
        return marketCommentMapper.deleteMarketCommentByIds(commentIds);
    }

    /**
     * 删除评论信息
     * 
     * @param commentId 评论主键
     * @return 结果
     */
    @Override
    public int deleteMarketCommentById(Long commentId)
    {
        return marketCommentMapper.deleteMarketCommentById(commentId);
    }

    /**
     * 查询商品的所有评论（树形结构）
     * 
     * @param goodsId 商品ID
     * @return 评论集合
     */
    @Override
    public List<MarketComment> selectCommentsByGoodsId(Long goodsId)
    {
        return marketCommentMapper.selectCommentsByGoodsId(goodsId);
    }
}

