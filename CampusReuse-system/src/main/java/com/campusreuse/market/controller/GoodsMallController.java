package com.campusreuse.market.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.campusreuse.common.core.controller.BaseController;
import com.campusreuse.common.core.domain.AjaxResult;
import com.campusreuse.common.core.page.TableDataInfo;
import com.campusreuse.market.domain.dto.GoodsMallQuery;
import com.campusreuse.market.domain.vo.GoodsMallVO;
import com.campusreuse.market.service.IMarketGoodsService;

/**
 * 商品浏览Controller（面向学生用户的前台接口）
 * 
 * @author ruoyi
 * @date 2025-01-07
 */
@RestController
@RequestMapping("/mall/goods")
public class GoodsMallController extends BaseController {
    @Autowired
    private IMarketGoodsService marketGoodsService;

    /**
     * 查询商品大厅列表
     * 仅返回已上架(goodsStatus=0)且已审核通过(auditStatus=1)的商品
     */
    @GetMapping("/list")
    public TableDataInfo list(GoodsMallQuery query) {
        startPage();
        List<GoodsMallVO> list = marketGoodsService.selectGoodsMallList(query);
        return getDataTable(list);
    }

    /**
     * 获取商品详情（前台用户查看）
     */
    @GetMapping("/{goodsId}")
    public AjaxResult getDetail(@PathVariable("goodsId") Long goodsId) {
        // 增加浏览次数
        marketGoodsService.incrementViewCount(goodsId);
        GoodsMallVO goods = marketGoodsService.selectGoodsMallById(goodsId);
        if (goods == null) {
            return error("商品不存在或已下架");
        }
        return success(goods);
    }
}
