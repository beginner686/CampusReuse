package com.campusreuse.web.controller.system;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.campusreuse.common.annotation.Log;
import com.campusreuse.common.core.controller.BaseController;
import com.campusreuse.common.core.domain.AjaxResult;
import com.campusreuse.common.enums.BusinessType;
import com.campusreuse.system.domain.SysChatMsg;
import com.campusreuse.system.service.ISysChatMsgService;
import com.campusreuse.common.utils.SecurityUtils;

/**
 * 私信聊天 Controller
 */
@RestController
@RequestMapping("/system/chat")
public class ChatController extends BaseController {
    @Autowired
    private ISysChatMsgService chatService;

    /**
     * 发送消息
     */
    @Log(title = "私信消息", businessType = BusinessType.INSERT)
    @PostMapping("/send")
    public AjaxResult send(@RequestBody SysChatMsg msg) {
        msg.setSenderId(SecurityUtils.getUserId());
        chatService.sendMsg(msg);
        return success(msg); // 返回完整的msg(含ID)
    }

    /**
     * 获取联系人列表
     */
    @GetMapping("/contacts")
    public AjaxResult contacts() {
        List<SysChatMsg> list = chatService.selectContactList(SecurityUtils.getUserId());
        return success(list);
    }

    /**
     * 获取聊天记录
     */
    @GetMapping("/history")
    public AjaxResult history(@RequestParam Long friendId) {
        List<SysChatMsg> list = chatService.selectChatHistory(SecurityUtils.getUserId(), friendId);
        return success(list);
    }

    /**
     * 删除对话
     */
    @Log(title = "删除对话", businessType = BusinessType.DELETE)
    @GetMapping("/deleteConversation")
    public AjaxResult deleteConversation(@RequestParam Long friendId) {
        chatService.deleteConversation(SecurityUtils.getUserId(), friendId);
        return success();
    }

    /**
     * 标记消息已读
     */
    @GetMapping("/markAsRead")
    public AjaxResult markAsRead(@RequestParam Long friendId) {
        chatService.markAsRead(SecurityUtils.getUserId(), friendId);
        return success();
    }

    /**
     * 获取私聊未读消息数
     */
    @GetMapping("/unreadCount")
    public AjaxResult unreadCount() {
        int count = chatService.getUnreadCount(SecurityUtils.getUserId());
        return success(count);
    }
}
