import request from '@/utils/request'

// 查询计件明细列表
export function listPieceRecord(query) {
  return request({
    url: '/mes/pay/record/list',
    method: 'get',
    params: query
  })
}

// 导出
export function exportPieceRecord(query) {
  return request({
    url: '/mes/pay/record/export',
    method: 'post',
    data: query,
    responseType: 'blob'
  })
}

