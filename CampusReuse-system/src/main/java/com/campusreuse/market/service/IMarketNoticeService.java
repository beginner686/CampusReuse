package com.campusreuse.market.service;

import java.util.List;
import com.campusreuse.market.domain.MarketNotice;

/**
 * 公告Service接口
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
public interface IMarketNoticeService 
{
    /**
     * 查询公告
     * 
     * @param noticeId 公告主键
     * @return 公告
     */
    public MarketNotice selectMarketNoticeById(Long noticeId);

    /**
     * 查询公告列表
     * 
     * @param marketNotice 公告
     * @return 公告集合
     */
    public List<MarketNotice> selectMarketNoticeList(MarketNotice marketNotice);

    /**
     * 新增公告
     * 
     * @param marketNotice 公告
     * @return 结果
     */
    public int insertMarketNotice(MarketNotice marketNotice);

    /**
     * 修改公告
     * 
     * @param marketNotice 公告
     * @return 结果
     */
    public int updateMarketNotice(MarketNotice marketNotice);

    /**
     * 批量删除公告
     * 
     * @param noticeIds 需要删除的公告主键集合
     * @return 结果
     */
    public int deleteMarketNoticeByIds(Long[] noticeIds);

    /**
     * 删除公告信息
     * 
     * @param noticeId 公告主键
     * @return 结果
     */
    public int deleteMarketNoticeById(Long noticeId);

    /**
     * 增加浏览次数
     * 
     * @param noticeId 公告ID
     * @return 结果
     */
    public int incrementViewCount(Long noticeId);

    /**
     * 查询置顶公告列表
     * 
     * @return 公告集合
     */
    public List<MarketNotice> selectTopNoticeList();
}


