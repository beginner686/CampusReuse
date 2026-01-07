import request from '@/utils/request'

// 查询求购信息列表
export function listDemand(query) {
    return request({
        url: '/market/demand/list',
        method: 'get',
        params: query
    })
}

// 查询我的求购列表
export function listMyDemand(query) {
    return request({
        url: '/market/demand/myList',
        method: 'get',
        params: query
    })
}

// 查询求购信息详细
export function getDemand(demandId) {
    return request({
        url: '/market/demand/' + demandId,
        method: 'get'
    })
}

// 新增求购信息
export function addDemand(data) {
    return request({
        url: '/market/demand',
        method: 'post',
        data: data
    })
}

// 修改求购信息
export function updateDemand(data) {
    return request({
        url: '/market/demand',
        method: 'put',
        data: data
    })
}

// 删除求购信息
export function delDemand(demandId) {
    return request({
        url: '/market/demand/' + demandId,
        method: 'delete'
    })
}
