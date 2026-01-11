package com.campusreuse.system.service.impl;

import java.util.List;
import com.campusreuse.common.utils.DateUtils;
import com.campusreuse.common.event.WebSocketPushEvent;
import com.alibaba.fastjson2.JSONObject;
import com.campusreuse.common.core.domain.entity.SysUser;
import com.campusreuse.system.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import com.campusreuse.system.mapper.SysChatMsgMapper;
import com.campusreuse.system.domain.SysChatMsg;
import com.campusreuse.system.service.ISysChatMsgService;

/**
 * 私信消息Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-01-10
 */
@Service
public class SysChatMsgServiceImpl implements ISysChatMsgService {
    @Autowired
    private SysChatMsgMapper sysChatMsgMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Override
    public void sendMsg(SysChatMsg msg) {
        msg.setCreateTime(DateUtils.getNowDate());
        msg.setIsRead("0");
        msg.setDelFlag("0");

        // 1. 保存 DB
        sysChatMsgMapper.insertSysChatMsg(msg);

        // 2. 补充发送者信息(头像/昵称)，以便前端展示
        SysUser sender = userMapper.selectUserById(msg.getSenderId());
        if (sender != null) {
            msg.setSenderNickName(sender.getNickName());
            msg.setSenderAvatar(sender.getAvatar());
        }

        // 3. WebSocket 推送 (改为事件发布模式，解耦 Framework 依赖)
        JSONObject pushData = new JSONObject();
        pushData.put("type", "CHAT_MSG");
        pushData.put("payload", msg);

        // 发布事件，由已有的 WebSocketEventListener 监听并推送
        eventPublisher.publishEvent(new WebSocketPushEvent(this, msg.getReceiverId(), pushData.toJSONString()));
    }

    @Override
    public List<SysChatMsg> selectChatHistory(Long userId, Long friendId) {
        // 查询历史记录
        List<SysChatMsg> list = sysChatMsgMapper.selectChatHistory(userId, friendId);

        // 顺便把对方发给我的未读消息设为已读
        try {
            sysChatMsgMapper.markAsRead(userId, friendId);
        } catch (Exception e) {
            // 异步或静默处理，不影响主流程
            System.err.println("更新消息已读状态失败: " + e.getMessage());
        }

        return list;
    }

    @Override
    public List<SysChatMsg> selectContactList(Long userId) {
        return sysChatMsgMapper.selectContactList(userId);
    }

    @Override
    public int deleteConversation(Long userId, Long friendId) {
        return sysChatMsgMapper.deleteConversation(userId, friendId);
    }

    @Override
    public int insertSysChatMsg(SysChatMsg sysChatMsg) {
        sysChatMsg.setCreateTime(DateUtils.getNowDate());
        return sysChatMsgMapper.insertSysChatMsg(sysChatMsg);
    }

    @Override
    public int updateSysChatMsg(SysChatMsg sysChatMsg) {
        sysChatMsg.setUpdateTime(DateUtils.getNowDate());
        return sysChatMsgMapper.updateSysChatMsg(sysChatMsg);
    }

    @Override
    public int deleteSysChatMsgByMsgId(Long msgId) {
        return sysChatMsgMapper.deleteSysChatMsgByMsgId(msgId);
    }

    @Override
    public int markAsRead(Long userId, Long friendId) {
        return sysChatMsgMapper.markAsRead(userId, friendId);
    }

    @Override
    public int getUnreadCount(Long userId) {
        return sysChatMsgMapper.getUnreadCount(userId);
    }
}
