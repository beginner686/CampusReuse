import request from '@/utils/request'

// 查询订单列表
export function listOrder(query) {
  return request({
    url: '/market/order/list',
    method: 'get',
    params: query
  })
}

// 查询订单详细
export function getOrder(orderId) {
  return request({
    url: '/market/order/' + orderId,
    method: 'get'
  })
}

// 新增订单（创建订单）
export function createOrder(data) {
  return request({
    url: '/market/order',
    method: 'post',
    data: data
  })
}

// 修改订单
export function updateOrder(data) {
  return request({
    url: '/market/order',
    method: 'put',
    data: data
  })
}

// 删除订单
export function delOrder(orderIds) {
  return request({
    url: '/market/order/' + orderIds,
    method: 'delete'
  })
}

// 支付订单
export function payOrder(orderId, payWay) {
  return request({
    url: '/market/order/pay/' + orderId,
    method: 'post',
    data: {
      payWay
    }
  })
}

// 取消订单
export function cancelOrder(orderId, cancelReason) {
  return request({
    url: '/market/order/cancel/' + orderId,
    method: 'post',
    data: {
      cancelReason
    }
  })
}

// 发货
export function shipOrder(orderId) {
  return request({
    url: '/market/order/ship/' + orderId,
    method: 'post'
  })
}

// 确认收货
export function confirmReceive(orderId) {
  return request({
    url: '/market/order/receive/' + orderId,
    method: 'post'
  })
}

// 申请退款
export function applyRefund(orderId, refundReason) {
  return request({
    url: '/market/order/refund/' + orderId,
    method: 'post',
    data: {
      refundReason
    }
  })
}

// 处理退款
export function processRefund(orderId, isAgree) {
  return request({
    url: '/market/order/refund/process/' + orderId,
    method: 'post',
    data: {
      orderStatus: isAgree ? '1' : '0'
    }
  })
}

// 导出订单
export function exportOrder(query) {
  return request({
    url: '/market/order/export',
    method: 'post',
    params: query
  })
}

// 查询订单交易趋势统计
export function getOrderTrend() {
  return request({
    url: '/market/order/trend',
    method: 'get'
  })
}


