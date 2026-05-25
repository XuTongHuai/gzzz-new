const assert = require('assert')
const fs = require('fs')
const path = require('path')

const referrerDir = path.resolve(__dirname, '../src/views/referrer')
const loginSource = fs.readFileSync(path.join(referrerDir, 'login.vue'), 'utf8')
const dashboardSource = fs.readFileSync(path.join(referrerDir, 'dashboard.vue'), 'utf8')
const promoSource = fs.readFileSync(path.join(referrerDir, 'promo.vue'), 'utf8')
const studentsSource = fs.readFileSync(path.join(referrerDir, 'students.vue'), 'utf8')
const h5StyleSource = fs.readFileSync(path.resolve(__dirname, '../src/assets/styles/admission-h5.scss'), 'utf8')

assert(
  loginSource.includes('student-auth-shell') && loginSource.includes('student-auth-card'),
  '介绍人登录页应复用学生端 H5 登录视觉结构'
)
assert(
  loginSource.includes('prop="account"') && loginSource.includes('v-model.trim="form.account"'),
  '介绍人登录页应使用账号字段'
)
assert(
  loginSource.includes('prop="password"') && loginSource.includes('show-password'),
  '介绍人登录页应使用密码字段'
)
assert(
  !loginSource.includes('prop="promoCode"') && !loginSource.includes('form.promoCode'),
  '介绍人登录页不应再把推广码作为登录表单字段'
)
assert(
  dashboardSource.includes('ReferrerBottomNav') &&
    promoSource.includes('ReferrerBottomNav') &&
    studentsSource.includes('ReferrerBottomNav'),
  '介绍人端主要页面应使用介绍人底部导航'
)
assert(
  promoSource.includes('StudentAppHeader') && studentsSource.includes('StudentAppHeader'),
  '介绍人端二级页面应提供返回头部'
)
assert(
  h5StyleSource.includes('.student-menu-list') && h5StyleSource.includes('.student-menu-list button'),
  '学生端菜单列表样式应是全局 H5 样式，供介绍人工作台复用'
)
assert(
  studentsSource.includes('student.enrollTime') &&
    studentsSource.includes('student.commissionAmount') &&
    studentsSource.includes('入学时间') &&
    studentsSource.includes('佣金'),
  '介绍人学生线索页应展示入学时间和佣金信息'
)
assert(
  !studentsSource.includes("String(student.studentStatus) === '2'"),
  '介绍人学生线索 tab 不应使用学生状态兜底筛选入学，应只按真实线索状态筛选'
)

console.log('referrer-h5-ui tests passed')
