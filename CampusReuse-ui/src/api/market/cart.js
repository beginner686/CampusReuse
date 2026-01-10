import request from '@/utils/request'

// 查询购物车列表
export function listCart(query) {
  return request({
    url: '/market/cart/list',
    method: 'get',
    params: query
  })
}

// 查询购物车详细
export function getCart(cartId) {
  return request({
    url: '/market/cart/' + cartId,
    method: 'get'
  })
}

// 添加到购物车
export function addCart(data) {
  return request({
    url: '/market/cart',
    method: 'post',
    data: data
  })
}

// 修改购物车
export function updateCart(data) {
  return request({
    url: '/market/cart',
    method: 'put',
    data: data
  })
}

// 更新购物车数量
export function updateCartQuantity(cartId, quantity) {
  return request({
    url: '/market/cart/quantity/' + cartId,
    method: 'put',
    data: {
      quantity
    }
  })
}

// 删除购物车
export function delCart(cartIds) {
  return request({
    url: '/market/cart/' + cartIds,
    method: 'delete'
  })
}

// 清空购物车
export function clearCart() {
  return request({
    url: '/market/cart/clear',
    method: 'post'
  })
}

// 导出购物车
export function exportCart(query) {
  return request({
    url: '/market/cart/export',
    method: 'post',
    params: query
  })
}

// 检查商品是否在购物车中
export function checkCart(goodsId) {
  return request({
    url: '/market/cart/check/' + goodsId,
    method: 'get'
  })
}
