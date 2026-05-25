const STUDENT_AUTH_PAGES = [
  '/student/login',
  '/student/register',
  '/student/forgot-password'
]

export function isStudentRoute(route) {
  const path = route && route.path
  return typeof path === 'string' && path.indexOf('/student/') === 0
}

export function isStudentAuthPage(route) {
  const path = route && route.path
  return STUDENT_AUTH_PAGES.indexOf(path) !== -1
}

export function shouldRedirectStudentLogin(route) {
  return isStudentRoute(route) && !isStudentAuthPage(route)
}

export function buildStudentLoginQuery(route) {
  const query = {}
  if (route && route.fullPath) {
    query.redirect = route.fullPath
  }
  if (route && route.query && route.query.code) {
    query.code = route.query.code
  }
  return query
}
