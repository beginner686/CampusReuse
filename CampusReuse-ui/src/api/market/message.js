import request from '@/utils/request'

// 查询消息列表
export function listMessage(query) {
    return request({
        url: '/market/message/list',
        method: 'get',
        params: query
    })
}

// 获取未读数量
export function getUnreadCount() {
    return request({
        url: '/market/message/unreadCount',
        method: 'get'
    })
}

// 标记已读
export function readMessage(messageIds) {
    return request({
        url: '/market/message/read/' + messageIds,
        method: 'put'
    })
}

// 删除消息
export function delMessage(messageIds) {
    return request({
        url: '/market/message/' + messageIds,
        method: 'delete'
    })
}
