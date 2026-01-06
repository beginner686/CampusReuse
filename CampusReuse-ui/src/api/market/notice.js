import request from '@/utils/request'

// 查询公告列表
export function listNotice(query) {
  return request({
    url: '/market/notice/list',
    method: 'get',
    params: query
  })
}

// 查询置顶公告列表
export function getTopNotices() {
  return request({
    url: '/market/notice/top',
    method: 'get'
  })
}

// 查询公告详细
export function getNotice(noticeId) {
  return request({
    url: '/market/notice/' + noticeId,
    method: 'get'
  })
}

// 新增公告
export function addNotice(data) {
  return request({
    url: '/market/notice',
    method: 'post',
    data: data
  })
}

// 修改公告
export function updateNotice(data) {
  return request({
    url: '/market/notice',
    method: 'put',
    data: data
  })
}

// 删除公告
export function delNotice(noticeIds) {
  return request({
    url: '/market/notice/' + noticeIds,
    method: 'delete'
  })
}

// 导出公告
export function exportNotice(query) {
  return request({
    url: '/market/notice/export',
    method: 'post',
    params: query
  })
}


