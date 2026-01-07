package com.campusreuse.market.service.impl;

import java.util.List;
import com.campusreuse.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import com.campusreuse.market.mapper.MarketMessageMapper;
import com.campusreuse.market.domain.MarketMessage;
import com.campusreuse.market.service.IMarketMessageService;
import com.campusreuse.common.event.WebSocketPushEvent;
import com.alibaba.fastjson2.JSONObject;

/**
 * 消息通知Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-01-07
 */
@Service
public class MarketMessageServiceImpl implements IMarketMessageService {
    @Autowired
    private MarketMessageMapper marketMessageMapper;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    /**
     * 查询消息通知
     * 
     * @param messageId 消息通知主键
     * @return 消息通知
     */
    @Override
    public MarketMessage selectMarketMessageByMessageId(Long messageId) {
        return marketMessageMapper.selectMarketMessageByMessageId(messageId);
    }

    /**
     * 查询消息通知列表
     * 
     * @param marketMessage 消息通知
     * @return 消息通知
     */
    @Override
    public List<MarketMessage> selectMarketMessageList(MarketMessage marketMessage) {
        return marketMessageMapper.selectMarketMessageList(marketMessage);
    }

    /**
     * 新增消息通知
     * 
     * @param marketMessage 消息通知
     * @return 结果
     */
    @Override
    public int insertMarketMessage(MarketMessage marketMessage) {
        marketMessage.setCreateTime(DateUtils.getNowDate());
        return marketMessageMapper.insertMarketMessage(marketMessage);
    }

    /**
     * 发送通知
     */
    @Override
    public void sendNotification(Long userId, String title, String content, String type, Long targetId, Long senderId) {
        // 1. 保存到数据库
        MarketMessage message = new MarketMessage();
        message.setUserId(userId);
        message.setTitle(title);
        message.setContent(content);
        message.setMessageType(type);
        message.setTargetId(targetId);
        message.setSenderId(senderId);
        message.setIsRead("0");
        insertMarketMessage(message);

        // 2. 推送WebSocket消息
        JSONObject pushData = new JSONObject();
        pushData.put("type", "notification");
        pushData.put("data", message);
        eventPublisher.publishEvent(new WebSocketPushEvent(this, userId, pushData.toJSONString()));
    }

    /**
     * 修改消息通知
     * 
     * @param marketMessage 消息通知
     * @return 结果
     */
    @Override
    public int updateMarketMessage(MarketMessage marketMessage) {
        return marketMessageMapper.updateMarketMessage(marketMessage);
    }

    /**
     * 批量删除消息通知
     * 
     * @param messageIds 需要删除的消息通知主键
     * @return 结果
     */
    @Override
    public int deleteMarketMessageByMessageIds(Long[] messageIds) {
        return marketMessageMapper.deleteMarketMessageByMessageIds(messageIds);
    }

    /**
     * 批量标记已读
     */
    @Override
    public int readMarketMessageByMessageIds(Long[] messageIds) {
        return marketMessageMapper.readMarketMessageByMessageIds(messageIds);
    }

    /**
     * 查询未读数量
     */
    @Override
    public int countUnreadMessage(Long userId) {
        return marketMessageMapper.countUnreadMessage(userId);
    }
}
