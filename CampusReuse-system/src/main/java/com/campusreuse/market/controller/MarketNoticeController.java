package com.campusreuse.market.controller;

import java.util.List;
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
import com.campusreuse.market.domain.MarketNotice;
import com.campusreuse.market.service.IMarketNoticeService;
import com.campusreuse.common.utils.poi.ExcelUtil;
import com.campusreuse.common.core.page.TableDataInfo;

/**
 * 公告Controller
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
@RestController
@RequestMapping("/market/notice")
public class MarketNoticeController extends BaseController
{
    @Autowired
    private IMarketNoticeService marketNoticeService;

    /**
     * 查询公告列表
     */
    @GetMapping("/list")
    public TableDataInfo list(MarketNotice marketNotice)
    {
        startPage();
        List<MarketNotice> list = marketNoticeService.selectMarketNoticeList(marketNotice);
        return getDataTable(list);
    }

    /**
     * 查询置顶公告列表
     */
    @GetMapping("/top")
    public AjaxResult getTopNotices()
    {
        List<MarketNotice> list = marketNoticeService.selectTopNoticeList();
        return success(list);
    }

    /**
     * 导出公告列表
     */
    @PreAuthorize("@ss.hasPermi('market:notice:export')")
    @Log(title = "公告", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MarketNotice marketNotice)
    {
        List<MarketNotice> list = marketNoticeService.selectMarketNoticeList(marketNotice);
        ExcelUtil<MarketNotice> util = new ExcelUtil<MarketNotice>(MarketNotice.class);
        util.exportExcel(response, list, "公告数据");
    }

    /**
     * 获取公告详细信息
     */
    @GetMapping(value = "/{noticeId}")
    public AjaxResult getInfo(@PathVariable("noticeId") Long noticeId)
    {
        // 增加浏览次数
        marketNoticeService.incrementViewCount(noticeId);
        return success(marketNoticeService.selectMarketNoticeById(noticeId));
    }

    /**
     * 新增公告
     */
    @PreAuthorize("@ss.hasPermi('market:notice:add')")
    @Log(title = "公告", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MarketNotice marketNotice)
    {
        marketNotice.setCreateBy(getUsername());
        return toAjax(marketNoticeService.insertMarketNotice(marketNotice));
    }

    /**
     * 修改公告
     */
    @PreAuthorize("@ss.hasPermi('market:notice:edit')")
    @Log(title = "公告", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MarketNotice marketNotice)
    {
        marketNotice.setUpdateBy(getUsername());
        return toAjax(marketNoticeService.updateMarketNotice(marketNotice));
    }

    /**
     * 删除公告
     */
    @PreAuthorize("@ss.hasPermi('market:notice:remove')")
    @Log(title = "公告", businessType = BusinessType.DELETE)
    @DeleteMapping("/{noticeIds}")
    public AjaxResult remove(@PathVariable Long[] noticeIds)
    {
        return toAjax(marketNoticeService.deleteMarketNoticeByIds(noticeIds));
    }
}


