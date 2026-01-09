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
import com.campusreuse.market.domain.MarketComment;
import com.campusreuse.market.service.IMarketCommentService;
import com.campusreuse.common.utils.poi.ExcelUtil;
import com.campusreuse.common.core.page.TableDataInfo;

/**
 * 评论Controller
 * 
 * @author ruoyi
 * @date 2025-01-01
 */
@RestController
@RequestMapping("/market/comment")
public class MarketCommentController extends BaseController {
    @Autowired
    private IMarketCommentService marketCommentService;

    /**
     * 查询评论列表
     */
    @GetMapping("/list")
    public TableDataInfo list(MarketComment marketComment) {
        startPage();
        List<MarketComment> list = marketCommentService.selectMarketCommentList(marketComment);
        return getDataTable(list);
    }

    /**
     * 查询主评论列表（管理端使用，支持展开子回复）
     */
    @GetMapping("/listMain")
    public TableDataInfo listMain(MarketComment marketComment) {
        startPage();
        List<MarketComment> list = marketCommentService.selectMainCommentList(marketComment);
        return getDataTable(list);
    }

    /**
     * 查询子回复列表（根据父评论ID）
     */
    @GetMapping("/listReply/{parentId}")
    public AjaxResult listReply(@PathVariable("parentId") Long parentId) {
        List<MarketComment> list = marketCommentService.selectReplyListByParentId(parentId);
        return success(list);
    }

    /**
     * 导出评论列表
     */
    @PreAuthorize("@ss.hasPermi('market:comment:export')")
    @Log(title = "评论", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MarketComment marketComment) {
        List<MarketComment> list = marketCommentService.selectMarketCommentList(marketComment);
        ExcelUtil<MarketComment> util = new ExcelUtil<MarketComment>(MarketComment.class);
        util.exportExcel(response, list, "评论数据");
    }

    /**
     * 获取评论详细信息
     */
    @GetMapping(value = "/{commentId}")
    public AjaxResult getInfo(@PathVariable("commentId") Long commentId) {
        return success(marketCommentService.selectMarketCommentById(commentId));
    }

    /**
     * 获取商品评论列表（树形结构）
     */
    @GetMapping("/goods/{goodsId}")
    public AjaxResult getCommentsByGoodsId(@PathVariable("goodsId") Long goodsId) {
        List<MarketComment> list = marketCommentService.selectCommentsByGoodsId(goodsId);
        return success(list);
    }

    /**
     * 获取求购评论列表（树形结构）
     */
    @GetMapping("/demand/{demandId}")
    public AjaxResult getCommentsByDemandId(@PathVariable("demandId") Long demandId) {
        List<MarketComment> list = marketCommentService.selectCommentsByDemandId(demandId);
        return success(list);
    }

    /**
     * 新增评论
     * 敏感词检测：命中敏感词直接拦截，返回错误提示
     */
    @Log(title = "评论", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MarketComment marketComment) {
        marketComment.setUserId(getUserId());
        marketComment.setCreateBy(getUsername());
        int result = marketCommentService.insertMarketComment(marketComment);
        if (result == -1) {
            // 敏感词拦截
            return error("评论内容包含敏感词，请修改后重新发布");
        }
        return toAjax(result);
    }

    /**
     * 修改评论
     */
    @PreAuthorize("@ss.hasPermi('market:comment:edit')")
    @Log(title = "评论", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MarketComment marketComment) {
        marketComment.setUpdateBy(getUsername());
        return toAjax(marketCommentService.updateMarketComment(marketComment));
    }

    /**
     * 删除评论
     */
    // @PreAuthorize("@ss.hasPermi('market:comment:remove')")
    @Log(title = "评论", businessType = BusinessType.DELETE)
    @DeleteMapping("/{commentIds}")
    public AjaxResult remove(@PathVariable Long[] commentIds) {
        // 允许管理员或本人删除
        boolean isAdmin = false;
        try {
            // 尝试检查是否有管理员权限，如果SecurityUtils不可用或抛异常，则视为非管理员
            // 这里假设SecurityUtils可用，若未导入需补上
            // 由于无法确保SecurityUtils已导入，我们使用 getLoginUser() 或其他方式
            // 最好的方式是导入SecurityUtils
            isAdmin = com.campusreuse.common.utils.SecurityUtils.hasPermi("market:comment:remove")
                    || com.campusreuse.common.utils.SecurityUtils.isAdmin(getUserId());
        } catch (Exception e) {
            // 忽略
        }

        if (!isAdmin) {
            for (Long id : commentIds) {
                MarketComment comment = marketCommentService.selectMarketCommentById(id);
                if (comment == null)
                    continue;
                if (!comment.getUserId().equals(getUserId())) {
                    return error("无权删除他人评论");
                }
            }
        }
        return toAjax(marketCommentService.deleteMarketCommentByIds(commentIds));
    }
}
