import request from '@/utils/request'

// 查询测试列表
export function listDemo(query) {
  return request({
    url: '/test/demo/list',
    method: 'get',
    params: query
  })
}

// 查询测试详细
export function getDemo(id) {
  return request({
    url: '/test/demo/' + id,
    method: 'get'
  })
}

// 新增测试
export function addDemo(data) {
  return request({
    url: '/test/demo',
    method: 'post',
    data: data
  })
}

// 修改测试
export function updateDemo(data) {
  return request({
    url: '/test/demo',
    method: 'put',
    data: data
  })
}

// 删除测试
export function delDemo(id) {
  return request({
    url: '/test/demo/' + id,
    method: 'delete'
  })
}

// 导出测试
export function exportDemo(query) {
  return request({
    url: '/test/demo/export',
    method: 'get',
    params: query
  })
}
