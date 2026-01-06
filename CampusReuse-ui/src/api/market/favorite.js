import request from '@/utils/request'

// 查询收藏列表
export function listFavorite(query) {
  return request({
    url: '/market/favorite/list',
    method: 'get',
    params: query
  })
}

// 查询收藏详细
export function getFavorite(favoriteId) {
  return request({
    url: '/market/favorite/' + favoriteId,
    method: 'get'
  })
}

// 添加或取消收藏
export function toggleFavorite(data) {
  return request({
    url: '/market/favorite',
    method: 'post',
    data: data
  })
}

// 检查是否已收藏
export function checkFavorite(goodsId) {
  return request({
    url: '/market/favorite/check/' + goodsId,
    method: 'get'
  })
}

// 删除收藏
export function delFavorite(favoriteIds) {
  return request({
    url: '/market/favorite/' + favoriteIds,
    method: 'delete'
  })
}

// 导出收藏
export function exportFavorite(query) {
  return request({
    url: '/market/favorite/export',
    method: 'post',
    params: query
  })
}


