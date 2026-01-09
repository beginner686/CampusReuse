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
import com.campusreuse.market.domain.MarketSensitiveWord;
import com.campusreuse.market.service.IMarketSensitiveWordService;
import com.campusreuse.market.service.ISensitiveWordService;
import com.campusreuse.common.utils.poi.ExcelUtil;
import com.campusreuse.common.core.page.TableDataInfo;

/**
 * 敏感词管理Controller
 * 
 * @author campusreuse
 * @date 2026-01-10
 */
@RestController
@RequestMapping("/market/sensitiveWord")
public class MarketSensitiveWordController extends BaseController {

    @Autowired
    private IMarketSensitiveWordService marketSensitiveWordService;

    @Autowired
    private ISensitiveWordService sensitiveWordService;

    /**
     * 查询敏感词列表
     */
    @PreAuthorize("@ss.hasPermi('market:sensitiveWord:list')")
    @GetMapping("/list")
    public TableDataInfo list(MarketSensitiveWord marketSensitiveWord) {
        startPage();
        List<MarketSensitiveWord> list = marketSensitiveWordService.selectMarketSensitiveWordList(marketSensitiveWord);
        return getDataTable(list);
    }

    /**
     * 导出敏感词列表
     */
    @PreAuthorize("@ss.hasPermi('market:sensitiveWord:export')")
    @Log(title = "敏感词", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MarketSensitiveWord marketSensitiveWord) {
        List<MarketSensitiveWord> list = marketSensitiveWordService.selectMarketSensitiveWordList(marketSensitiveWord);
        ExcelUtil<MarketSensitiveWord> util = new ExcelUtil<MarketSensitiveWord>(MarketSensitiveWord.class);
        util.exportExcel(response, list, "敏感词数据");
    }

    /**
     * 获取敏感词详细信息
     */
    @PreAuthorize("@ss.hasPermi('market:sensitiveWord:query')")
    @GetMapping(value = "/{wordId}")
    public AjaxResult getInfo(@PathVariable("wordId") Long wordId) {
        return success(marketSensitiveWordService.selectMarketSensitiveWordById(wordId));
    }

    /**
     * 新增敏感词
     */
    @PreAuthorize("@ss.hasPermi('market:sensitiveWord:add')")
    @Log(title = "敏感词", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MarketSensitiveWord marketSensitiveWord) {
        marketSensitiveWord.setCreateBy(getUsername());
        return toAjax(marketSensitiveWordService.insertMarketSensitiveWord(marketSensitiveWord));
    }

    /**
     * 修改敏感词
     */
    @PreAuthorize("@ss.hasPermi('market:sensitiveWord:edit')")
    @Log(title = "敏感词", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MarketSensitiveWord marketSensitiveWord) {
        marketSensitiveWord.setUpdateBy(getUsername());
        return toAjax(marketSensitiveWordService.updateMarketSensitiveWord(marketSensitiveWord));
    }

    /**
     * 删除敏感词
     */
    @PreAuthorize("@ss.hasPermi('market:sensitiveWord:remove')")
    @Log(title = "敏感词", businessType = BusinessType.DELETE)
    @DeleteMapping("/{wordIds}")
    public AjaxResult remove(@PathVariable Long[] wordIds) {
        return toAjax(marketSensitiveWordService.deleteMarketSensitiveWordByIds(wordIds));
    }

    /**
     * 刷新敏感词缓存
     */
    @PreAuthorize("@ss.hasPermi('market:sensitiveWord:edit')")
    @Log(title = "敏感词", businessType = BusinessType.UPDATE)
    @PostMapping("/refreshCache")
    public AjaxResult refreshCache() {
        sensitiveWordService.refreshCache();
        return success("敏感词缓存刷新成功");
    }

    /**
     * 测试敏感词检测
     */
    @PreAuthorize("@ss.hasPermi('market:sensitiveWord:list')")
    @PostMapping("/test")
    public AjaxResult testSensitiveWord(@RequestBody String text) {
        return success(sensitiveWordService.check(text));
    }
}
