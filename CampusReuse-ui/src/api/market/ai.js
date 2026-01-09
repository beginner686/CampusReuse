import request from '@/utils/request'

/**
 * AI 生成商品文案
 * @param {Object} data - {keyword: 商品关键词, category: 商品分类}
 */
export function generateAssist(data) {
    return request({
        url: '/market/ai/generate-assist',
        method: 'post',
        data: data,
        timeout: 60000 // AI 调用需要更长时间
    })
}

/**
 * AI 智能估价
 * @param {Object} data - {keyword: 商品关键词, category: 分类, condition: 成色}
 */
export function estimatePrice(data) {
    return request({
        url: '/market/ai/estimate-price',
        method: 'post',
        data: data,
        timeout: 60000 // AI 调用需要更长时间
    })
}

/**
 * AI 内容审核
 * @param {Object} data - {title: 商品标题, description: 商品描述}
 */
export function auditContent(data) {
    return request({
        url: '/market/ai/audit-content',
        method: 'post',
        data: data,
        timeout: 30000
    })
}
