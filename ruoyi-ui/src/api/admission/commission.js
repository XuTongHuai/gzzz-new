import request from '@/utils/request'

export function listCommission(query) {
  return request({
    url: '/admission/commission/list',
    method: 'get',
    params: query
  })
}

export function getCommission(commissionId) {
  return request({
    url: '/admission/commission/' + commissionId,
    method: 'get'
  })
}

export function settleCommission(commissionId, data) {
  return request({
    url: '/admission/commission/' + commissionId + '/settle',
    method: 'put',
    data: data
  })
}

export function exportCommission(query) {
  return request({
    url: '/admission/commission/export',
    method: 'post',
    params: query
  })
}
