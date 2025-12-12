import request from '@/utils/request'

// 查询计价规则列表
export function listPieceRule(query) {
  return request({
    url: '/mes/pay/rule/list',
    method: 'get',
    params: query
  })
}

// 获取计价规则
export function getPieceRule(id) {
  return request({
    url: '/mes/pay/rule/' + id,
    method: 'get'
  })
}

// 新增计价规则
export function addPieceRule(data) {
  return request({
    url: '/mes/pay/rule',
    method: 'post',
    data: data
  })
}

// 修改计价规则
export function updatePieceRule(data) {
  return request({
    url: '/mes/pay/rule',
    method: 'put',
    data: data
  })
}

// 删除计价规则
export function delPieceRule(id) {
  return request({
    url: '/mes/pay/rule/' + id,
    method: 'delete'
  })
}

