import request from '@/utils/request'

export function listMajor(query) {
  return request({
    url: '/admission/major/list',
    method: 'get',
    params: query
  })
}

export function getMajor(majorId) {
  return request({
    url: '/admission/major/' + majorId,
    method: 'get'
  })
}

export function addMajor(data) {
  return request({
    url: '/admission/major',
    method: 'post',
    data: data
  })
}

export function updateMajor(data) {
  return request({
    url: '/admission/major',
    method: 'put',
    data: data
  })
}

export function delMajor(majorId) {
  return request({
    url: '/admission/major/' + majorId,
    method: 'delete'
  })
}

export function exportMajor(query) {
  return request({
    url: '/admission/major/export',
    method: 'post',
    params: query
  })
}
