package com.campusreuse.market.service;

import java.util.List;
import com.campusreuse.market.domain.MarketComment;

/**
 * 评论Service接口
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public interface IMarketCommentService {
    /**
     * 查询评论
     * 
     * @param commentId 评论主键
     * @return 评论
     */
    public MarketComment selectMarketCommentById(Long commentId);

    /**
     * 查询评论列表
     * 
     * @param marketComment 评论
     * @return 评论集合
     */
    public List<MarketComment> selectMarketCommentList(MarketComment marketComment);

    /**
     * 新增评论
     * 
     * @param marketComment 评论
     * @return 结果
     */
    public int insertMarketComment(MarketComment marketComment);

    /**
     * 修改评论
     * 
     * @param marketComment 评论
     * @return 结果
     */
    public int updateMarketComment(MarketComment marketComment);

    /**
     * 批量删除评论
     * 
     * @param commentIds 需要删除的评论主键集合
     * @return 结果
     */
    public int deleteMarketCommentByIds(Long[] commentIds);

    /**
     * 删除评论信息
     * 
     * @param commentId 评论主键
     * @return 结果
     */
    public int deleteMarketCommentById(Long commentId);

    /**
     * 查询商品的所有评论（树形结构）
     * 
     * @param goodsId 商品ID
     * @return 评论集合
     */
    public List<MarketComment> selectCommentsByGoodsId(Long goodsId);

    /**
     * 查询求购的所有评论（树形结构）
     * 
     * @param demandId 求购ID
     * @return 评论集合
     */
    public List<MarketComment> selectCommentsByDemandId(Long demandId);

    /**
     * 查询主评论列表（parent_id = 0），带回复数量统计
     * 
     * @param marketComment 查询条件
     * @return 主评论集合
     */
    public List<MarketComment> selectMainCommentList(MarketComment marketComment);

    /**
     * 根据父评论ID查询子回复列表
     * 
     * @param parentId 父评论ID
     * @return 子回复集合
     */
    public List<MarketComment> selectReplyListByParentId(Long parentId);
}
