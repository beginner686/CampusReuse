package com.campusreuse.market.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.campusreuse.common.annotation.Log;
import com.campusreuse.common.core.controller.BaseController;
import com.campusreuse.common.core.domain.AjaxResult;
import com.campusreuse.common.enums.BusinessType;
import com.campusreuse.market.domain.MarketMessage;
import com.campusreuse.market.service.IMarketMessageService;
import com.campusreuse.common.core.page.TableDataInfo;

/**
 * 消息通知Controller
 * 
 * @author ruoyi
 * @date 2025-01-07
 */
@RestController
@RequestMapping("/market/message")
public class MarketMessageController extends BaseController {
    @Autowired
    private IMarketMessageService marketMessageService;

    /**
     * 查询消息通知列表
     */
    @GetMapping("/list")
    public TableDataInfo list(MarketMessage marketMessage) {
        startPage();
        marketMessage.setUserId(getUserId());
        List<MarketMessage> list = marketMessageService.selectMarketMessageList(marketMessage);
        return getDataTable(list);
    }

    /**
     * 获取未读数量
     */
    @GetMapping("/unreadCount")
    public AjaxResult getUnreadCount() {
        return success(marketMessageService.countUnreadMessage(getUserId()));
    }

    /**
     * 标记已读
     */
    @Log(title = "消息通知", businessType = BusinessType.UPDATE)
    @PutMapping("/read/{messageIds}")
    public AjaxResult read(@PathVariable Long[] messageIds) {
        return toAjax(marketMessageService.readMarketMessageByMessageIds(messageIds));
    }

    /**
     * 删除消息通知
     */
    @Log(title = "消息通知", businessType = BusinessType.DELETE)
    @DeleteMapping("/{messageIds}")
    public AjaxResult remove(@PathVariable Long[] messageIds) {
        return toAjax(marketMessageService.deleteMarketMessageByMessageIds(messageIds));
    }
}
