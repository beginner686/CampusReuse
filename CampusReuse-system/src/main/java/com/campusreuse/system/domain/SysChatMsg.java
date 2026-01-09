package com.campusreuse.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.campusreuse.common.annotation.Excel;
import com.campusreuse.common.core.domain.BaseEntity;

/**
 * 私信消息对象 sys_chat_msg
 * 
 * @author ruoyi
 * @date 2025-01-10
 */
public class SysChatMsg extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 消息ID */
    private Long msgId;

    /** 发送者ID */
    @Excel(name = "发送者ID")
    private Long senderId;

    /** 接收者ID */
    @Excel(name = "接收者ID")
    private Long receiverId;

    /** 消息内容 */
    @Excel(name = "消息内容")
    private String content;

    /** 消息类型(text/image) */
    @Excel(name = "消息类型")
    private String msgType;

    /** 是否已读(0未读 1已读) */
    @Excel(name = "是否已读(0未读 1已读)")
    private String isRead;

    /** 删除标志(0代表存在 2代表删除) */
    private String delFlag;

    // --- 辅助字段 ---
    /** 发送者头像 */
    private String senderAvatar;
    /** 发送者昵称 */
    private String senderNickName;

    /** 接收者头像 */
    private String receiverAvatar;
    /** 接收者昵称 */
    private String receiverNickName;

    /** 未读数（用于联系人列表） */
    private Integer unreadCount;

    public void setMsgId(Long msgId) {
        this.msgId = msgId;
    }

    public Long getMsgId() {
        return msgId;
    }

    public void setSenderId(Long senderId) {
        this.senderId = senderId;
    }

    public Long getSenderId() {
        return senderId;
    }

    public void setReceiverId(Long receiverId) {
        this.receiverId = receiverId;
    }

    public Long getReceiverId() {
        return receiverId;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getContent() {
        return content;
    }

    public void setMsgType(String msgType) {
        this.msgType = msgType;
    }

    public String getMsgType() {
        return msgType;
    }

    public void setIsRead(String isRead) {
        this.isRead = isRead;
    }

    public String getIsRead() {
        return isRead;
    }

    public void setDelFlag(String delFlag) {
        this.delFlag = delFlag;
    }

    public String getDelFlag() {
        return delFlag;
    }

    public String getSenderAvatar() {
        return senderAvatar;
    }

    public void setSenderAvatar(String senderAvatar) {
        this.senderAvatar = senderAvatar;
    }

    public String getSenderNickName() {
        return senderNickName;
    }

    public void setSenderNickName(String senderNickName) {
        this.senderNickName = senderNickName;
    }

    public String getReceiverAvatar() {
        return receiverAvatar;
    }

    public void setReceiverAvatar(String receiverAvatar) {
        this.receiverAvatar = receiverAvatar;
    }

    public String getReceiverNickName() {
        return receiverNickName;
    }

    public void setReceiverNickName(String receiverNickName) {
        this.receiverNickName = receiverNickName;
    }

    public Integer getUnreadCount() {
        return unreadCount;
    }

    public void setUnreadCount(Integer unreadCount) {
        this.unreadCount = unreadCount;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("msgId", getMsgId())
                .append("senderId", getSenderId())
                .append("receiverId", getReceiverId())
                .append("content", getContent())
                .append("msgType", getMsgType())
                .append("isRead", getIsRead())
                .append("delFlag", getDelFlag())
                .append("createTime", getCreateTime())
                .toString();
    }
}
