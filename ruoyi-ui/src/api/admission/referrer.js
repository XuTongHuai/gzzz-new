import request from '@/utils/request'

export function listReferrer(query) {
  return request({
    url: '/admission/referrer/list',
    method: 'get',
    params: query
  })
}

export function getReferrer(referrerId) {
  return request({
    url: '/admission/referrer/' + referrerId,
    method: 'get'
  })
}

export function addReferrer(data) {
  return request({
    url: '/admission/referrer',
    method: 'post',
    data: data
  })
}

export function updateReferrer(data) {
  return request({
    url: '/admission/referrer',
    method: 'put',
    data: data
  })
}

export function resetReferrerPassword(referrerId, password) {
  return request({
    url: '/admission/referrer/' + referrerId + '/password',
    method: 'put',
    data: { passwordHash: password }
  })
}

export function delReferrer(referrerId) {
  return request({
    url: '/admission/referrer/' + referrerId,
    method: 'delete'
  })
}

export function exportReferrer(query) {
  return request({
    url: '/admission/referrer/export',
    method: 'post',
    params: query
  })
}
