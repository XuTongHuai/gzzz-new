const assert = require('assert')
const fs = require('fs')
const path = require('path')

const viewPath = path.resolve(__dirname, '../src/views/admission/referrer/index.vue')
const apiPath = path.resolve(__dirname, '../src/api/admission/referrer.js')
const viewSource = fs.readFileSync(viewPath, 'utf8')
const apiSource = fs.readFileSync(apiPath, 'utf8')

assert(
  apiSource.includes('export function resetReferrerPassword') &&
    apiSource.includes("url: '/admission/referrer/' + referrerId + '/password'") &&
    apiSource.includes('data: { passwordHash: password }'),
  '介绍人 API 应提供重置密码接口，并提交 passwordHash'
)

assert(
  viewSource.includes('resetReferrerPassword') &&
    viewSource.includes('handleResetPassword(scope.row)') &&
    viewSource.includes('重置密码'),
  '介绍人列表操作列应提供重置密码入口'
)

assert(
  viewSource.includes('title="重置介绍人密码"') &&
    viewSource.includes('passwordOpen') &&
    viewSource.includes('show-password') &&
    viewSource.includes('submitPassword'),
  '介绍人管理应提供重置密码弹窗和提交方法'
)

console.log('referrer-reset-password tests passed')
