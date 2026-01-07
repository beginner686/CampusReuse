import request from '@/utils/request'

// 查询浏览记录列表
export function listHistory(query) {
    return request({
        url: '/market/history/list',
        method: 'get',
        params: query
    })
}

// 记录浏览行为
export function recordHistory(goodsId) {
    return request({
        url: '/market/history/record/' + goodsId,
        method: 'post'
    })
}

// 删除浏览记录
export function delHistory(historyIds) {
    return request({
        url: '/market/history/' + historyIds,
        method: 'delete'
    })
}

// 清空浏览记录
export function cleanHistory() {
    return request({
        url: '/market/history/clean',
        method: 'delete'
    })
}
