package com.campusreuse.market.controller;

import java.util.List;
import java.util.Set;
import javax.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.campusreuse.common.annotation.Log;
import com.campusreuse.common.core.controller.BaseController;
import com.campusreuse.common.core.domain.AjaxResult;
import com.campusreuse.common.enums.BusinessType;
import com.campusreuse.market.domain.MarketDemand;
import com.campusreuse.market.service.IMarketDemandService;
import com.campusreuse.market.service.ISensitiveWordService;
import com.campusreuse.common.utils.poi.ExcelUtil;
import com.campusreuse.common.core.page.TableDataInfo;
import com.campusreuse.common.utils.SecurityUtils;

/**
 * 求购信息Controller
 * 
 * @author ruoyi
 * @date 2025-01-08
 */
@RestController
@RequestMapping("/market/demand")
public class MarketDemandController extends BaseController {
    @Autowired
    private IMarketDemandService marketDemandService;

    @Autowired
    private ISensitiveWordService sensitiveWordService;

    /**
     * 查询求购信息列表 (Public - for viewing demands)
     */
    @GetMapping("/list")
    public TableDataInfo list(MarketDemand marketDemand) {
        startPage();
        List<MarketDemand> list = marketDemandService.selectMarketDemandList(marketDemand);
        return getDataTable(list);
    }

    /**
     * 查询我的求购信息列表
     */
    @GetMapping("/myList")
    public TableDataInfo myList(MarketDemand marketDemand) {
        marketDemand.setUserId(SecurityUtils.getUserId());
        startPage();
        List<MarketDemand> list = marketDemandService.selectMarketDemandList(marketDemand);
        return getDataTable(list);
    }

    /**
     * 导出求购信息列表
     */
    @Log(title = "求购信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MarketDemand marketDemand) {
        List<MarketDemand> list = marketDemandService.selectMarketDemandList(marketDemand);
        ExcelUtil<MarketDemand> util = new ExcelUtil<MarketDemand>(MarketDemand.class);
        util.exportExcel(response, list, "求购信息数据");
    }

    /**
     * 获取求购信息详细信息
     */
    @GetMapping(value = "/{demandId}")
    public AjaxResult getInfo(@PathVariable("demandId") Long demandId) {
        return success(marketDemandService.selectMarketDemandById(demandId));
    }

    /**
     * 新增求购信息
     * 敏感词检测：对标题和描述进行校验
     */
    @Log(title = "求购信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MarketDemand marketDemand) {
        // 敏感词检测：标题
        Set<String> titleHits = sensitiveWordService.check(marketDemand.getTitle());
        if (titleHits != null && !titleHits.isEmpty()) {
            return error("求购标题包含敏感词，请修改后重新发布");
        }
        // 敏感词检测：描述
        Set<String> descHits = sensitiveWordService.check(marketDemand.getDescription());
        if (descHits != null && !descHits.isEmpty()) {
            return error("求购描述包含敏感词，请修改后重新发布");
        }

        return toAjax(marketDemandService.insertMarketDemand(marketDemand));
    }

    /**
     * 修改求购信息
     * 敏感词检测：对标题 and 描述进行校验
     */
    @Log(title = "求购信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MarketDemand marketDemand) {
        MarketDemand demand = marketDemandService.selectMarketDemandById(marketDemand.getDemandId());
        if (demand == null) {
            return error("求购信息不存在");
        }
        Long userId = getUserId();
        if (!com.campusreuse.common.core.domain.entity.SysUser.isAdmin(userId)
                && !userId.equals(demand.getUserId())) {
            return error("无权修改该求购信息");
        }

        // 敏感词检测：标题
        Set<String> titleHits = sensitiveWordService.check(marketDemand.getTitle());
        if (titleHits != null && !titleHits.isEmpty()) {
            return error("求购标题包含敏感词，请修改后重新保存");
        }
        // 敏感词检测：描述
        Set<String> descHits = sensitiveWordService.check(marketDemand.getDescription());
        if (descHits != null && !descHits.isEmpty()) {
            return error("求购描述包含敏感词，请修改后重新保存");
        }

        return toAjax(marketDemandService.updateMarketDemand(marketDemand));
    }

    /**
     * 删除求购信息
     */
    @Log(title = "求购信息", businessType = BusinessType.DELETE)
    @DeleteMapping("/{demandIds}")
    public AjaxResult remove(@PathVariable Long[] demandIds) {
        for (Long id : demandIds) {
            MarketDemand demand = marketDemandService.selectMarketDemandById(id);
            if (demand != null) {
                Long userId = getUserId();
                if (!com.campusreuse.common.core.domain.entity.SysUser.isAdmin(userId)
                        && !userId.equals(demand.getUserId())) {
                    return error("求购信息 " + id + " 无权删除");
                }
            }
        }
        return toAjax(marketDemandService.deleteMarketDemandByIds(demandIds));
    }
}
