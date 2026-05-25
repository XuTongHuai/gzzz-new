import request from '@/utils/request'

export function listStudent(query) {
  return request({
    url: '/admission/student/list',
    method: 'get',
    params: query
  })
}

export function getStudent(studentId) {
  return request({
    url: '/admission/student/' + studentId,
    method: 'get'
  })
}

export function updateStudent(data) {
  return request({
    url: '/admission/student',
    method: 'put',
    data: data
  })
}

export function resetStudentPassword(studentId, password) {
  return request({
    url: '/admission/student/' + studentId + '/password',
    method: 'put',
    data: { passwordHash: password }
  })
}

export function changeStudentLoginStatus(studentId, loginStatus) {
  return request({
    url: '/admission/student/' + studentId + '/login-status/' + loginStatus,
    method: 'put'
  })
}

export function changeStudentReferrer(studentId, referrerId) {
  return request({
    url: '/admission/student/' + studentId + '/referrer',
    method: 'put',
    data: { referrerId: referrerId }
  })
}

export function exportStudent(query) {
  return request({
    url: '/admission/student/export',
    method: 'post',
    params: query
  })
}
