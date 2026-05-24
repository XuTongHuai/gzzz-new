const STUDENT_TOKEN_KEY = 'h5_student_token'
const STUDENT_INFO_KEY = 'h5_student_info'
const REFERRER_LOGIN_KEY = 'h5_referrer_login'

function getJsonItem(key) {
  const value = localStorage.getItem(key)
  if (!value) {
    return null
  }

  try {
    return JSON.parse(value)
  } catch (error) {
    localStorage.removeItem(key)
    return null
  }
}

function setJsonItem(key, value) {
  if (value === undefined || value === null) {
    localStorage.removeItem(key)
    return
  }
  localStorage.setItem(key, JSON.stringify(value))
}

export function getStudentToken() {
  return localStorage.getItem(STUDENT_TOKEN_KEY)
}

export function setStudentToken(token) {
  if (!token) {
    localStorage.removeItem(STUDENT_TOKEN_KEY)
    return
  }
  localStorage.setItem(STUDENT_TOKEN_KEY, token)
}

export function removeStudentToken() {
  localStorage.removeItem(STUDENT_TOKEN_KEY)
}

export function getStudentInfo() {
  return getJsonItem(STUDENT_INFO_KEY)
}

export function setStudentInfo(info) {
  setJsonItem(STUDENT_INFO_KEY, info)
}

export function clearStudentAuth() {
  removeStudentToken()
  localStorage.removeItem(STUDENT_INFO_KEY)
}

export function getReferrerLogin() {
  return getJsonItem(REFERRER_LOGIN_KEY)
}

export function setReferrerLogin(login) {
  setJsonItem(REFERRER_LOGIN_KEY, login)
}
