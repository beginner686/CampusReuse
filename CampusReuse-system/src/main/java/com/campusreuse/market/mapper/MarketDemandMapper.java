package com.campusreuse.market.mapper;

import java.util.List;
import com.campusreuse.market.domain.MarketDemand;

/**
 * 求购信息Mapper接口
 * 
 * @author ruoyi
 * @date 2025-01-08
 */
public interface MarketDemandMapper {
    /**
     * 查询求购信息
     * 
     * @param demandId 求购信息ID
     * @return 求购信息
     */
    public MarketDemand selectMarketDemandById(Long demandId);

    /**
     * 查询求购信息列表
     * 
     * @param marketDemand 求购信息
     * @return 求购信息集合
     */
    public List<MarketDemand> selectMarketDemandList(MarketDemand marketDemand);

    /**
     * 新增求购信息
     * 
     * @param marketDemand 求购信息
     * @return 结果
     */
    public int insertMarketDemand(MarketDemand marketDemand);

    /**
     * 修改求购信息
     * 
     * @param marketDemand 求购信息
     * @return 结果
     */
    public int updateMarketDemand(MarketDemand marketDemand);

    /**
     * 删除求购信息
     * 
     * @param demandId 求购信息ID
     * @return 结果
     */
    public int deleteMarketDemandById(Long demandId);

    /**
     * 批量删除求购信息
     * 
     * @param demandIds 需要删除的数据ID
     * @return 结果
     */
    public int deleteMarketDemandByIds(Long[] demandIds);
}
