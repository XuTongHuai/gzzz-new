import request from '@/utils/request'

export function getStudentHome(query) {
  return request({
    url: '/h5/student/home',
    method: 'get',
    params: query
  })
}

export function getStudentProfile() {
  return request({
    url: '/h5/student/profile',
    method: 'get'
  })
}

export function updateStudentProfile(data) {
  return request({
    url: '/h5/student/profile',
    method: 'put',
    data
  })
}

export function bindStudentReferrer(data) {
  return request({
    url: '/h5/student/referrer/bind',
    method: 'post',
    data
  })
}

export function listStudentFavorites(query) {
  return request({
    url: '/h5/student/favorites',
    method: 'get',
    params: query
  })
}

export function favoriteSchool(schoolId) {
  return request({
    url: '/h5/student/favorites/' + schoolId,
    method: 'post'
  })
}

export function cancelFavoriteSchool(schoolId) {
  return request({
    url: '/h5/student/favorites/' + schoolId,
    method: 'delete'
  })
}

export function getStudentLead() {
  return request({
    url: '/h5/student/lead',
    method: 'get'
  })
}

export function applyStudentSchool(data) {
  return request({
    url: '/h5/student/apply',
    method: 'post',
    data
  })
}

export function getPromoReferrer(code) {
  return request({
    url: '/h5/student/promo/referrer',
    method: 'get',
    params: { code },
    headers: { isToken: false }
  })
}
