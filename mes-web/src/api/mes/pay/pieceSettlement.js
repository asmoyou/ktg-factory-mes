import request from '@/utils/request'

// 查询结算列表
export function listPieceSettlement(query) {
  return request({
    url: '/mes/pay/settlement/list',
    method: 'get',
    params: query
  })
}

// 获取详情
export function getPieceSettlement(id) {
  return request({
    url: '/mes/pay/settlement/' + id,
    method: 'get'
  })
}

// 生成结算单
export function generateSettlement(params) {
  return request({
    url: '/mes/pay/settlement',
    method: 'post',
    params
  })
}

// 确认
export function confirmSettlement(id) {
  return request({
    url: `/mes/pay/settlement/${id}/confirm`,
    method: 'put'
  })
}

// 作废
export function voidSettlement(id) {
  return request({
    url: `/mes/pay/settlement/${id}/void`,
    method: 'put'
  })
}

// 导出
export function exportSettlement(query) {
  return request({
    url: '/mes/pay/settlement/export',
    method: 'post',
    data: query,
    responseType: 'blob'
  })
}

