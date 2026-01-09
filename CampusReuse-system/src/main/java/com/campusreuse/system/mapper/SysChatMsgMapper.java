package com.campusreuse.system.mapper;

import java.util.List;
import com.campusreuse.system.domain.SysChatMsg;
import org.apache.ibatis.annotations.Param;

/**
 * 私信消息Mapper接口
 * 
 * @author ruoyi
 * @date 2025-01-10
 */
public interface SysChatMsgMapper {
    /**
     * 查询私信消息
     * 
     * @param msgId 私信消息主键
     * @return 私信消息
     */
    public SysChatMsg selectSysChatMsgByMsgId(Long msgId);

    /**
     * 查询私信消息列表
     * 
     * @param sysChatMsg 私信消息
     * @return 私信消息集合
     */
    public List<SysChatMsg> selectSysChatMsgList(SysChatMsg sysChatMsg);

    /**
     * 新增私信消息
     * 
     * @param sysChatMsg 私信消息
     * @return 结果
     */
    public int insertSysChatMsg(SysChatMsg sysChatMsg);

    /**
     * 修改私信消息
     * 
     * @param sysChatMsg 私信消息
     * @return 结果
     */
    public int updateSysChatMsg(SysChatMsg sysChatMsg);

    /**
     * 删除私信消息
     * 
     * @param msgId 私信消息主键
     * @return 结果
     */
    public int deleteSysChatMsgByMsgId(Long msgId);

    /**
     * 批量删除私信消息
     * 
     * @param msgIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSysChatMsgByMsgIds(Long[] msgIds);

    /**
     * 查询两人之间的聊天记录
     * 
     * @param userId   当前用户ID
     * @param friendId 好友ID
     * @return 聊天记录
     */
    public List<SysChatMsg> selectChatHistory(@Param("userId") Long userId, @Param("friendId") Long friendId);

    /**
     * 查询最近联系人列表
     * 
     * @param userId 当前用户ID
     * @return 联系人列表（SysChatMsg封装，借用sender/receiver字段存储对方信息）
     */
    /**
     * 查询最近联系人列表
     * 
     * @param userId 当前用户ID
     * @return 联系人列表
     */
    public List<SysChatMsg> selectContactList(@Param("userId") Long userId);

    /**
     * 删除对话
     */
    public int deleteConversation(@Param("userId") Long userId, @Param("friendId") Long friendId);

    /**
     * 标记消息已读
     */
    public int markAsRead(@Param("userId") Long userId, @Param("friendId") Long friendId);

    /**
     * 获取私聊未读消息数
     */
    public int getUnreadCount(@Param("userId") Long userId);
}
