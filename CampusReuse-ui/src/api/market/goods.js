import request from '@/utils/request'

// 查询商品列表
export function listGoods(query) {
  return request({
    url: '/market/goods/list',
    method: 'get',
    params: query
  })
}

// 查询我的商品列表（个人中心专用）
export function listMyGoods(query) {
  return request({
    url: '/market/goods/myList',
    method: 'get',
    params: query
  })
}

// 查询商品详细
export function getGoods(goodsId) {
  return request({
    url: '/market/goods/' + goodsId,
    method: 'get'
  })
}

// 新增商品
export function addGoods(data) {
  return request({
    url: '/market/goods',
    method: 'post',
    data: data
  })
}

// 修改商品
export function updateGoods(data) {
  return request({
    url: '/market/goods',
    method: 'put',
    data: data
  })
}

// 删除商品
export function delGoods(goodsIds) {
  return request({
    url: '/market/goods/' + goodsIds,
    method: 'delete'
  })
}

// 更新商品状态
export function updateGoodsStatus(goodsId, goodsStatus) {
  return request({
    url: '/market/goods/status',
    method: 'put',
    data: {
      goodsId,
      goodsStatus
    }
  })
}

// 审核商品
export function auditGoods(goodsId, auditStatus, auditRemark) {
  return request({
    url: '/market/goods/audit',
    method: 'put',
    data: {
      goodsId,
      auditStatus,
      auditRemark
    }
  })
}

// 导出商品
export function exportGoods(query) {
  return request({
    url: '/market/goods/export',
    method: 'post',
    params: query
  })
}

// 批量 AI 审核
export function batchAuditGoods(goodsIds) {
  return request({
    url: '/market/ai/audit/batch',
    method: 'post',
    data: goodsIds
  })
}

// ============ 商品大厅接口（面向学生用户） ============

// 查询商品大厅列表（仅已上架已审核的商品）
export function listMallGoods(query) {
  return request({
    url: '/mall/goods/list',
    method: 'get',
    params: query
  })
}

// 查询商品大厅详情
export function getMallGoodsDetail(goodsId) {
  return request({
    url: '/mall/goods/' + goodsId,
    method: 'get'
  })
}

// 查询商品统计数据
export function getGoodsStatistical() {
  return request({
    url: '/market/goods/statistical',
    method: 'get'
  })
}

// 查询待审核商品列表
export function listAuditGoods(query) {
  return request({
    url: '/market/goods/list',
    method: 'get',
    params: { ...query, auditStatus: '0' }
  })
}
