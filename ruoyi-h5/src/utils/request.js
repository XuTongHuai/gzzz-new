import axios from 'axios'
import { Message } from 'element-ui'
import router from '@/router'
import { getStudentToken, clearStudentAuth } from '@/utils/auth'
import { buildStudentLoginQuery, shouldRedirectStudentLogin } from '@/utils/studentLoginTimeout'

const LOGIN_EXPIRED_MESSAGE = '登录状态已过期，请重新登录'
let studentReloginRedirecting = false

const service = axios.create({
  baseURL: process.env.VUE_APP_BASE_API,
  timeout: 10000
})

function isUnauthorized(code) {
  return code === 401 || code === '401'
}

function resetStudentReloginFlag() {
  setTimeout(() => {
    studentReloginRedirecting = false
  }, 800)
}

function redirectToStudentLogin(message) {
  clearStudentAuth()

  const route = router.currentRoute || {}
  if (!shouldRedirectStudentLogin(route)) {
    return false
  }

  if (studentReloginRedirecting) {
    return true
  }

  studentReloginRedirecting = true
  Message({
    message: message || LOGIN_EXPIRED_MESSAGE,
    type: 'error',
    duration: 3 * 1000
  })

  const navigation = router.replace({
    path: '/student/login',
    query: buildStudentLoginQuery(route)
  })

  if (navigation && navigation.then) {
    navigation.then(resetStudentReloginFlag, resetStudentReloginFlag)
  } else {
    resetStudentReloginFlag()
  }

  return true
}

service.interceptors.request.use(config => {
  const token = getStudentToken()
  config.headers = config.headers || {}
  const isToken = config.headers.isToken !== false
  if (isToken && token && !config.headers.Authorization && !config.headers.authorization) {
    config.headers.Authorization = 'Bearer ' + token
  }
  return config
}, error => {
  return Promise.reject(error)
})

service.interceptors.response.use(response => {
  const data = response.data || {}
  const code = data.code || 200
  const msg = data.msg || '系统异常'
  if (code !== 200) {
    const handled = isUnauthorized(code) && redirectToStudentLogin(LOGIN_EXPIRED_MESSAGE)
    if (!handled) {
      Message({ message: msg, type: 'error', duration: 5 * 1000 })
    }
    return Promise.reject(new Error(msg))
  }
  return data
}, error => {
  if (error.response && error.response.status === 401) {
    const message = LOGIN_EXPIRED_MESSAGE
    const handled = redirectToStudentLogin(message)
    if (!handled) {
      Message({ message, type: 'error', duration: 5 * 1000 })
    }
    return Promise.reject(error)
  }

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
