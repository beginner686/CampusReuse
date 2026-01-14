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
import com.campusreuse.common.core.domain.entity.SysUser;
import com.campusreuse.common.enums.BusinessType;
import com.campusreuse.market.domain.MarketGoods;
import com.campusreuse.market.service.IMarketGoodsService;
import com.campusreuse.market.service.ISensitiveWordService;
import com.campusreuse.common.utils.poi.ExcelUtil;
import com.campusreuse.common.core.page.TableDataInfo;
import com.campusreuse.common.constant.MarketConstants;

/**
 * 商品Controller
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
@RestController
@RequestMapping("/market/goods")
public class MarketGoodsController extends BaseController {
    @Autowired
    private IMarketGoodsService marketGoodsService;

    @Autowired
    private ISensitiveWordService sensitiveWordService;

    /**
     * 查询商品列表
     * 管理员可查看所有商品，普通用户只能查看自己的商品
     */
    @GetMapping("/list")
    public TableDataInfo list(MarketGoods marketGoods) {
        Long userId = getUserId();
        // 非管理员只能查看自己的商品
        if (!SysUser.isAdmin(userId)) {
            marketGoods.setSellerId(userId);
        }
        startPage();
        List<MarketGoods> list = marketGoodsService.selectMarketGoodsList(marketGoods);
        return getDataTable(list);
    }

    /**
     * 查询我的商品列表（个人中心专用）
     * 无论是否为管理员，都只能查看自己发布的商品
     */
    @GetMapping("/myList")
    public TableDataInfo myList(MarketGoods marketGoods) {
        // 强制过滤：只查询当前用户自己发布的商品，不受管理员权限影响
        marketGoods.setSellerId(getUserId());
        startPage();
        List<MarketGoods> list = marketGoodsService.selectMarketGoodsList(marketGoods);
        return getDataTable(list);
    }

    /**
     * 导出商品列表
     */
    @PreAuthorize("@ss.hasPermi('market:goods:export')")
    @Log(title = "商品", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MarketGoods marketGoods) {
        List<MarketGoods> list = marketGoodsService.selectMarketGoodsList(marketGoods);
        ExcelUtil<MarketGoods> util = new ExcelUtil<MarketGoods>(MarketGoods.class);
        util.exportExcel(response, list, "商品数据");
    }

    /**
     * 获取商品详细信息
     */
    @GetMapping(value = "/{goodsId}")
    public AjaxResult getInfo(@PathVariable("goodsId") Long goodsId) {
        // 增加浏览次数
        marketGoodsService.incrementViewCount(goodsId);
        return success(marketGoodsService.selectMarketGoodsById(goodsId));
    }

    /**
     * 新增商品
     * 敏感词检测：对标题和描述进行校验
     */
    @PreAuthorize("@ss.hasPermi('market:goods:add') || @ss.hasRole('common') || @ss.hasRole('student')")
    @Log(title = "商品", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MarketGoods marketGoods) {
        // 敏感词检测：标题
        Set<String> titleHits = sensitiveWordService.check(marketGoods.getGoodsTitle());
        if (titleHits != null && !titleHits.isEmpty()) {
            return error("商品标题包含敏感词，请修改后重新发布");
        }
        // 敏感词检测：描述
        Set<String> descHits = sensitiveWordService.check(marketGoods.getGoodsDesc());
        if (descHits != null && !descHits.isEmpty()) {
            return error("商品描述包含敏感词，请修改后重新发布");
        }

        marketGoods.setSellerId(getUserId());
        marketGoods.setCreateBy(getUsername());
        return toAjax(marketGoodsService.insertMarketGoods(marketGoods));
    }

    /**
     * 修改商品（带权限校验）
     * 敏感词检测：对标题和描述进行校验
     */
    @PreAuthorize("@ss.hasPermi('market:goods:edit') || @ss.hasRole('common') || @ss.hasRole('student')")
    @Log(title = "商品", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MarketGoods marketGoods) {
        // 敏感词检测：标题
        Set<String> titleHits = sensitiveWordService.check(marketGoods.getGoodsTitle());
        if (titleHits != null && !titleHits.isEmpty()) {
            return error("商品标题包含敏感词，请修改后重新保存");
        }
        // 敏感词检测：描述
        Set<String> descHits = sensitiveWordService.check(marketGoods.getGoodsDesc());
        if (descHits != null && !descHits.isEmpty()) {
            return error("商品描述包含敏感词，请修改后重新保存");
        }

        // 权限校验：非管理员只能修改自己的商品
        Long userId = getUserId();
        if (!SysUser.isAdmin(userId)) {
            MarketGoods existGoods = marketGoodsService.selectMarketGoodsById(marketGoods.getGoodsId());
            if (existGoods == null) {
                return AjaxResult.error("商品不存在");
            }
            if (!userId.equals(existGoods.getSellerId())) {
                return AjaxResult.error("您无权修改他人的商品");
            }
        }
        marketGoods.setUpdateBy(getUsername());
        return toAjax(marketGoodsService.updateMarketGoods(marketGoods));
    }

    /**
     * 删除商品（带权限校验）
     */
    @PreAuthorize("@ss.hasPermi('market:goods:remove') || @ss.hasRole('common') || @ss.hasRole('student')")
    @Log(title = "商品", businessType = BusinessType.DELETE)
    @DeleteMapping("/{goodsIds}")
    public AjaxResult remove(@PathVariable Long[] goodsIds) {
        // 权限校验：非管理员只能删除自己的商品
        Long userId = getUserId();
        if (!SysUser.isAdmin(userId)) {
            for (Long goodsId : goodsIds) {
                MarketGoods existGoods = marketGoodsService.selectMarketGoodsById(goodsId);
                if (existGoods == null) {
                    return AjaxResult.error("商品ID " + goodsId + " 不存在");
                }
                if (!userId.equals(existGoods.getSellerId())) {
                    return AjaxResult.error("您无权删除他人的商品");
                }
            }
        }
        return toAjax(marketGoodsService.deleteMarketGoodsByIds(goodsIds));
    }

    /**
     * 更新商品状态
     */
    @PutMapping("/status")
    public AjaxResult updateStatus(@RequestBody MarketGoods marketGoods) {
        return toAjax(marketGoodsService.updateGoodsStatus(marketGoods.getGoodsId(), marketGoods.getGoodsStatus()));
    }

    /**
     * 审核商品
     */
    @PreAuthorize("@ss.hasPermi('market:goods:audit')")
    @Log(title = "商品审核", businessType = BusinessType.UPDATE)
    @PutMapping("/audit")
    public AjaxResult audit(@RequestBody MarketGoods marketGoods) {
        return toAjax(marketGoodsService.auditGoods(marketGoods.getGoodsId(), marketGoods.getAuditStatus(),
                marketGoods.getAuditRemark()));
    }

    /**
     * 获取商品统计数据
     */
    @GetMapping("/statistical")
    public AjaxResult getStatistical() {
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        // 总数
        data.put("goodsTotal", marketGoodsService.selectMarketGoodsCount(new MarketGoods()));
        // 待审核数
        MarketGoods auditGoods = new MarketGoods();
        auditGoods.setAuditStatus(MarketConstants.AUDIT_STATUS_PENDING);
        data.put("auditCount", marketGoodsService.selectMarketGoodsCount(auditGoods));
        // 分类占比
        data.put("categoryData", marketGoodsService.selectCategoryStatistical());
        return AjaxResult.success(data);
    }
}
