import request from '@/utils/request'

export function registerStudent(data) {
  return request({
    url: '/h5/student/auth/register',
    method: 'post',
    data,
    headers: { isToken: false }
  })
}

export function loginStudent(data) {
  return request({
    url: '/h5/student/auth/login',
    method: 'post',
    data,
    headers: { isToken: false }
  })
}

export function logoutStudent() {
  return request({
    url: '/h5/student/auth/logout',
    method: 'post'
  })
}

export function sendResetCode(data) {
  return request({
    url: '/h5/student/auth/send-reset-code',
    method: 'post',
    data,
    headers: { isToken: false }
  })
}

export function resetPassword(data) {
  return request({
    url: '/h5/student/auth/reset-password',
    method: 'post',
    data,
    headers: { isToken: false }
  })
}
