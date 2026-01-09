import request from '@/utils/request'

// 发送消息
export function sendMsg(data) {
    return request({
        url: '/system/chat/send',
        method: 'post',
        data: data
    })
}

// 获取联系人列表
export function getContactList() {
    return request({
        url: '/system/chat/contacts',
        method: 'get'
    })
}

// 获取聊天记录
export function getChatHistory(friendId) {
    return request({
        url: '/system/chat/history',
        method: 'get',
        params: { friendId }
    })
}

// 删除对话
export function delConversation(friendId) {
    return request({
        url: '/system/chat/deleteConversation',
        method: 'get',
        params: { friendId }
    })
}

// 标记消息已读
export function markAsRead(friendId) {
    return request({
        url: '/system/chat/markAsRead',
        method: 'get',
        params: { friendId }
    })
}

// 获取私聊未读消息数
export function getUnreadChatCount() {
    return request({
        url: '/system/chat/unreadCount',
        method: 'get'
    })
}
