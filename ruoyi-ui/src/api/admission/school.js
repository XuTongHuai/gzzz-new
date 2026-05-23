import request from '@/utils/request'

export function listSchool(query) {
  return request({
    url: '/admission/school/list',
    method: 'get',
    params: query
  })
}

export function getSchool(schoolId) {
  return request({
    url: '/admission/school/' + schoolId,
    method: 'get'
  })
}

export function addSchool(data) {
  return request({
    url: '/admission/school',
    method: 'post',
    data: data
  })
}

export function updateSchool(data) {
  return request({
    url: '/admission/school',
    method: 'put',
    data: data
  })
}

export function delSchool(schoolId) {
  return request({
    url: '/admission/school/' + schoolId,
    method: 'delete'
  })
}

export function exportSchool(query) {
  return request({
    url: '/admission/school/export',
    method: 'post',
    params: query
  })
}
