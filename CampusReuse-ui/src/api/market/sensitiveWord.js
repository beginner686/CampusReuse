import request from '@/utils/request'

// 查询敏感词列表
export function listSensitiveWord(query) {
    return request({
        url: '/market/sensitiveWord/list',
        method: 'get',
        params: query
    })
}

// 查询敏感词详细
export function getSensitiveWord(wordId) {
    return request({
        url: '/market/sensitiveWord/' + wordId,
        method: 'get'
    })
}

// 新增敏感词
export function addSensitiveWord(data) {
    return request({
        url: '/market/sensitiveWord',
        method: 'post',
        data: data
    })
}

// 修改敏感词
export function updateSensitiveWord(data) {
    return request({
        url: '/market/sensitiveWord',
        method: 'put',
        data: data
    })
}

// 删除敏感词
export function delSensitiveWord(wordIds) {
    return request({
        url: '/market/sensitiveWord/' + wordIds,
        method: 'delete'
    })
}

// 刷新敏感词缓存
export function refreshSensitiveWordCache() {
    return request({
        url: '/market/sensitiveWord/refreshCache',
        method: 'post'
    })
}

// 测试敏感词检测
export function testSensitiveWord(text) {
    return request({
        url: '/market/sensitiveWord/test',
        method: 'post',
        data: text,
        headers: { 'Content-Type': 'text/plain' }
    })
}
