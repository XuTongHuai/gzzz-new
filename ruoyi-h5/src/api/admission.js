import request from '@/utils/request'

export function listH5Schools(query) {
  return request({
    url: '/h5/admission/schools',
    method: 'get',
    params: query,
    headers: { isToken: false }
  })
}

export function getH5School(schoolId) {
  return request({
    url: '/h5/admission/schools/' + schoolId,
    method: 'get',
    headers: { isToken: false }
  })
}

export function recommendSchools(data) {
  return request({
    url: '/h5/admission/schools/recommend',
    method: 'post',
    data,
    headers: { isToken: false }
  })
}

export function loginReferrer(data) {
  return request({
    url: '/h5/referrer/login',
    method: 'post',
    data,
    headers: { isToken: false }
  })
}

export function getReferrerStats(referrerId, promoCode) {
  return request({
    url: '/h5/referrer/' + referrerId + '/stats',
    method: 'get',
    params: { promoCode },
    headers: { isToken: false }
  })
}

export function listReferrerStudents(referrerId, promoCode) {
  return request({
    url: '/h5/referrer/' + referrerId + '/students',
    method: 'get',
    params: { promoCode },
    headers: { isToken: false }
  })
}
