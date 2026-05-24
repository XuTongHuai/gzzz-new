import axios from 'axios'
import { Message } from 'element-ui'

const service = axios.create({
  baseURL: process.env.VUE_APP_BASE_API,
  timeout: 10000
})

service.interceptors.request.use(config => {
  return config
}, error => {
  return Promise.reject(error)
})

service.interceptors.response.use(response => {
  const data = response.data || {}
  const code = data.code || 200
  const msg = data.msg || '系统异常'
  if (code !== 200) {
    Message({ message: msg, type: 'error', duration: 5 * 1000 })
    return Promise.reject(new Error(msg))
  }
  return data
}, error => {
  let message = error.message || '请求异常'
  if (message === 'Network Error') {
    message = '后端接口连接异常'
  } else if (message.indexOf('timeout') !== -1) {
    message = '系统接口请求超时'
  } else if (message.indexOf('Request failed with status code') !== -1) {
    message = '系统接口' + message.slice(-3) + '异常'
  }
  Message({ message, type: 'error', duration: 5 * 1000 })
  return Promise.reject(error)
})

export default service
