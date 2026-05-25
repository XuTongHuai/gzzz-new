import request from '@/utils/request'

export function getH5Dicts(dictType) {
  return request({
    url: '/h5/admission/dicts/' + dictType,
    method: 'get',
    headers: { isToken: false }
  })
}
