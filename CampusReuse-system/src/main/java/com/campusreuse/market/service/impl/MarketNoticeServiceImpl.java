package com.campusreuse.market.service.impl;

import java.util.List;
import com.campusreuse.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.campusreuse.market.mapper.MarketNoticeMapper;
import com.campusreuse.market.domain.MarketNotice;
import com.campusreuse.market.service.IMarketNoticeService;

/**
 * 公告Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
@Service
public class MarketNoticeServiceImpl implements IMarketNoticeService 
{
    @Autowired
    private MarketNoticeMapper marketNoticeMapper;

    /**
     * 查询公告
     * 
     * @param noticeId 公告主键
     * @return 公告
     */
    @Override
    public MarketNotice selectMarketNoticeById(Long noticeId)
    {
        return marketNoticeMapper.selectMarketNoticeById(noticeId);
    }

    /**
     * 查询公告列表
     * 
     * @param marketNotice 公告
     * @return 公告
     */
    @Override
    public List<MarketNotice> selectMarketNoticeList(MarketNotice marketNotice)
    {
        return marketNoticeMapper.selectMarketNoticeList(marketNotice);
    }

    /**
     * 新增公告
     * 
     * @param marketNotice 公告
     * @return 结果
     */
    @Override
    public int insertMarketNotice(MarketNotice marketNotice)
    {
        marketNotice.setCreateTime(DateUtils.getNowDate());
        marketNotice.setDelFlag("0");
        marketNotice.setStatus("0");
        marketNotice.setViewCount(0);
        if (marketNotice.getIsTop() == null)
        {
            marketNotice.setIsTop("0");
        }
        return marketNoticeMapper.insertMarketNotice(marketNotice);
    }

    /**
     * 修改公告
     * 
     * @param marketNotice 公告
     * @return 结果
     */
    @Override
    public int updateMarketNotice(MarketNotice marketNotice)
    {
        marketNotice.setUpdateTime(DateUtils.getNowDate());
        return marketNoticeMapper.updateMarketNotice(marketNotice);
    }

    /**
     * 批量删除公告
     * 
     * @param noticeIds 需要删除的公告主键
     * @return 结果
     */
    @Override
    public int deleteMarketNoticeByIds(Long[] noticeIds)
    {
        return marketNoticeMapper.deleteMarketNoticeByIds(noticeIds);
    }

    /**
     * 删除公告信息
     * 
     * @param noticeId 公告主键
     * @return 结果
     */
    @Override
    public int deleteMarketNoticeById(Long noticeId)
    {
        return marketNoticeMapper.deleteMarketNoticeById(noticeId);
    }

    /**
     * 增加浏览次数
     * 
     * @param noticeId 公告ID
     * @return 结果
     */
    @Override
    public int incrementViewCount(Long noticeId)
    {
        return marketNoticeMapper.incrementViewCount(noticeId);
    }

    /**
     * 查询置顶公告列表
     * 
     * @return 公告集合
     */
    @Override
    public List<MarketNotice> selectTopNoticeList()
    {
        return marketNoticeMapper.selectTopNoticeList();
    }
}


