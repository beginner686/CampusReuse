package com.campusreuse.market.service.impl;

import java.util.List;
import com.campusreuse.common.utils.DateUtils;
import com.campusreuse.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.campusreuse.market.mapper.MarketDemandMapper;
import com.campusreuse.market.domain.MarketDemand;
import com.campusreuse.market.service.IMarketDemandService;

/**
 * 求购信息Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-01-08
 */
@Service
public class MarketDemandServiceImpl implements IMarketDemandService {
    @Autowired
    private MarketDemandMapper marketDemandMapper;

    /**
     * 查询求购信息
     * 
     * @param demandId 求购信息ID
     * @return 求购信息
     */
    @Override
    public MarketDemand selectMarketDemandById(Long demandId) {
        return marketDemandMapper.selectMarketDemandById(demandId);
    }

    /**
     * 查询求购信息列表
     * 
     * @param marketDemand 求购信息
     * @return 求购信息
     */
    @Override
    public List<MarketDemand> selectMarketDemandList(MarketDemand marketDemand) {
        return marketDemandMapper.selectMarketDemandList(marketDemand);
    }

    /**
     * 新增求购信息
     * 
     * @param marketDemand 求购信息
     * @return 结果
     */
    @Override
    public int insertMarketDemand(MarketDemand marketDemand) {
        marketDemand.setCreateTime(DateUtils.getNowDate());
        marketDemand.setUserId(SecurityUtils.getUserId());
        marketDemand.setCreateBy(SecurityUtils.getUsername());
        return marketDemandMapper.insertMarketDemand(marketDemand);
    }

    /**
     * 修改求购信息
     * 
     * @param marketDemand 求购信息
     * @return 结果
     */
    @Override
    public int updateMarketDemand(MarketDemand marketDemand) {
        marketDemand.setUpdateTime(DateUtils.getNowDate());
        marketDemand.setUpdateBy(SecurityUtils.getUsername());
        return marketDemandMapper.updateMarketDemand(marketDemand);
    }

    /**
     * 批量删除求购信息
     * 
     * @param demandIds 需要删除的求购信息ID
     * @return 结果
     */
    @Override
    public int deleteMarketDemandByIds(Long[] demandIds) {
        return marketDemandMapper.deleteMarketDemandByIds(demandIds);
    }

    /**
     * 删除求购信息信息
     * 
     * @param demandId 求购信息ID
     * @return 结果
     */
    @Override
    public int deleteMarketDemandById(Long demandId) {
        return marketDemandMapper.deleteMarketDemandById(demandId);
    }
}
