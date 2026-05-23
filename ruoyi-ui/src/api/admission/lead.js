import request from '@/utils/request'

export function listLead(query) {
  return request({
    url: '/admission/lead/list',
    method: 'get',
    params: query
  })
}

export function getLead(leadId) {
  return request({
    url: '/admission/lead/' + leadId,
    method: 'get'
  })
}

export function pushLead(leadId) {
  return request({
    url: '/admission/lead/' + leadId + '/push',
    method: 'put'
  })
}

export function enrollLead(leadId) {
  return request({
    url: '/admission/lead/' + leadId + '/enroll',
    method: 'put'
  })
}

export function invalidLead(leadId) {
  return request({
    url: '/admission/lead/' + leadId + '/invalid',
    method: 'put'
  })
}

export function exportLead(query) {
  return request({
    url: '/admission/lead/export',
    method: 'post',
    params: query
  })
}
