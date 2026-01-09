package com.campusreuse.market.mapper;

import java.util.List;
import com.campusreuse.market.domain.MarketComment;

/**
 * 评论Mapper接口
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public interface MarketCommentMapper {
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
     * 删除评论
     * 
     * @param commentId 评论主键
     * @return 结果
     */
    public int deleteMarketCommentById(Long commentId);

    /**
     * 批量删除评论
     * 
     * @param commentIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteMarketCommentByIds(Long[] commentIds);

    /**
     * 查询商品的所有评论（包含回复）
     * 
     * @param goodsId 商品ID
     * @return 评论集合
     */
    public List<MarketComment> selectCommentsByGoodsId(Long goodsId);

    /**
     * 查询求购的所有评论（包含回复）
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
