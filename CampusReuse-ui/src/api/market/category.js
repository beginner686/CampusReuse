import request from '@/utils/request'

// 查询商品分类列表
export function listCategory(query) {
  return request({
    url: '/market/category/list',
    method: 'get',
    params: query
  })
}

// 查询分类树
export function getCategoryTree() {
  return request({
    url: '/market/category/tree',
    method: 'get'
  })
}

// 查询商品分类详细
export function getCategory(categoryId) {
  return request({
    url: '/market/category/' + categoryId,
    method: 'get'
  })
}

// 新增商品分类
export function addCategory(data) {
  return request({
    url: '/market/category',
    method: 'post',
    data: data
  })
}

// 修改商品分类
export function updateCategory(data) {
  return request({
    url: '/market/category',
    method: 'put',
    data: data
  })
}

// 删除商品分类
export function delCategory(categoryIds) {
  return request({
    url: '/market/category/' + categoryIds,
    method: 'delete'
  })
}

// 导出商品分类
export function exportCategory(query) {
  return request({
    url: '/market/category/export',
    method: 'post',
    params: query
  })
}


