package com.campusreuse.system.service;

import java.util.List;
import com.campusreuse.system.domain.SysChatMsg;

/**
 * 私信消息Service接口
 * 
 * @author ruoyi
 * @date 2025-01-10
 */
public interface ISysChatMsgService {
    /**
     * 发送私信
     * 
     * @param sysChatMsg
     */
    public void sendMsg(SysChatMsg sysChatMsg);

    /**
     * 查询两人历史消息
     */
    public List<SysChatMsg> selectChatHistory(Long userId, Long friendId);

    /**
     * 查询联系人列表
     */
    public List<SysChatMsg> selectContactList(Long userId);

    public int deleteConversation(Long userId, Long friendId);

    public int insertSysChatMsg(SysChatMsg sysChatMsg);

    public int updateSysChatMsg(SysChatMsg sysChatMsg);

    public int deleteSysChatMsgByMsgId(Long msgId);

    public int markAsRead(Long userId, Long friendId);

    /**
     * 获取私聊未读消息数
     */
    public int getUnreadCount(Long userId);
}
