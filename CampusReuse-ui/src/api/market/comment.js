import request from '@/utils/request'

// 查询评论列表
export function listComment(query) {
  return request({
    url: '/market/comment/list',
    method: 'get',
    params: query
  })
}

// 查询商品评论列表
export function getCommentsByGoodsId(goodsId) {
  return request({
    url: '/market/comment/goods/' + goodsId,
    method: 'get'
  })
}

// 查询评论详细
export function getComment(commentId) {
  return request({
    url: '/market/comment/' + commentId,
    method: 'get'
  })
}

// 新增评论
export function addComment(data) {
  return request({
    url: '/market/comment',
    method: 'post',
    data: data
  })
}

// 修改评论
export function updateComment(data) {
  return request({
    url: '/market/comment',
    method: 'put',
    data: data
  })
}

// 删除评论
export function delComment(commentIds) {
  return request({
    url: '/market/comment/' + commentIds,
    method: 'delete'
  })
}

// 导出评论
export function exportComment(query) {
  return request({
    url: '/market/comment/export',
    method: 'post',
    params: query
  })
}


