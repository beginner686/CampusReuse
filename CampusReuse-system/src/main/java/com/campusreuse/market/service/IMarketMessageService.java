package com.campusreuse.market.service;

import java.util.List;
import com.campusreuse.market.domain.MarketMessage;

/**
 * 消息通知Service接口
 * 
 * @author ruoyi
 * @date 2025-01-07
 */
public interface IMarketMessageService {
    /**
     * 查询消息通知
     * 
     * @param messageId 消息通知主键
     * @return 消息通知
     */
    public MarketMessage selectMarketMessageByMessageId(Long messageId);

    /**
     * 查询消息通知列表
     * 
     * @param marketMessage 消息通知
     * @return 消息通知集合
     */
    public List<MarketMessage> selectMarketMessageList(MarketMessage marketMessage);

    /**
     * 新增消息通知
     * 
     * @param marketMessage 消息通知
     * @return 结果
     */
    public int insertMarketMessage(MarketMessage marketMessage);

    /**
     * 发送通知
     * 
     * @param userId   接收者用户ID
     * @param title    标题
     * @param content  内容
     * @param type     类型
     * @param targetId 目标ID
     */
    public void sendNotification(Long userId, String title, String content, String type, Long targetId, Long senderId);

    /**
     * 修改消息通知
     * 
     * @param marketMessage 消息通知
     * @return 结果
     */
    public int updateMarketMessage(MarketMessage marketMessage);

    /**
     * 批量删除消息通知
     * 
     * @param messageIds 需要删除的消息通知主键集合
     * @return 结果
     */
    public int deleteMarketMessageByMessageIds(Long[] messageIds);

    /**
     * 批量标记已读
     * 
     * @param messageIds
     * @return
     */
    public int readMarketMessageByMessageIds(Long[] messageIds);

    /**
     * 查询未读数量
     * 
     * @param userId
     * @return
     */
    public int countUnreadMessage(Long userId);
}
