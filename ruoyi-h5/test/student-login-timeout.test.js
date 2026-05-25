const assert = require('assert')
const fs = require('fs')
const path = require('path')
const vm = require('vm')
const babel = require('@babel/core')

const helperPath = path.resolve(__dirname, '../src/utils/studentLoginTimeout.js')
const source = fs.readFileSync(helperPath, 'utf8')
const transformed = babel.transformSync(source, {
  filename: helperPath,
  presets: ['@vue/cli-plugin-babel/preset'],
  plugins: ['@babel/plugin-transform-modules-commonjs']
})

const moduleScope = { exports: {} }
vm.runInNewContext(transformed.code, {
  module: moduleScope,
  exports: moduleScope.exports,
  require
})

const {
  shouldRedirectStudentLogin,
  buildStudentLoginQuery
} = moduleScope.exports

assert.strictEqual(
  shouldRedirectStudentLogin({ path: '/student/profile' }),
  true,
  '学生端受保护页面登录超时后应跳转登录页'
)

assert.strictEqual(
  shouldRedirectStudentLogin({ path: '/student/login' }),
  false,
  '登录页不应重复触发登录超时跳转'
)

assert.strictEqual(
  shouldRedirectStudentLogin({ path: '/referrer/dashboard' }),
  false,
  '介绍人端页面不应被学生端登录超时逻辑重定向'
)

const loginQuery = buildStudentLoginQuery({
  fullPath: '/student/profile?tab=account',
  query: { code: 'T001' }
})
assert.strictEqual(loginQuery.redirect, '/student/profile?tab=account', '登录跳转应保留当前页面')
assert.strictEqual(loginQuery.code, 'T001', '登录跳转应保留推广码')

console.log('student-login-timeout tests passed')
