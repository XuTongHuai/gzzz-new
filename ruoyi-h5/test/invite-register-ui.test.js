const assert = require('assert')
const fs = require('fs')
const path = require('path')

const routerPath = path.resolve(__dirname, '../src/router/index.js')
const promoPath = path.resolve(__dirname, '../src/views/referrer/promo.vue')
const invitePath = path.resolve(__dirname, '../src/views/student/inviteRegister.vue')

const routerSource = fs.readFileSync(routerPath, 'utf8')
const promoSource = fs.readFileSync(promoPath, 'utf8')
const inviteSource = fs.existsSync(invitePath) ? fs.readFileSync(invitePath, 'utf8') : ''
const inviteRouteMatch = routerSource.match(/\{\s*path: '\/invite\/register'[\s\S]*?component: \(\) => import\('@\/views\/student\/inviteRegister'\)[\s\S]*?\}/)
const inviteRouteBlock = inviteRouteMatch ? inviteRouteMatch[0] : ''

assert(
  inviteRouteBlock,
  'H5 路由应包含独立的 /invite/register 邀请注册页'
)

assert(
  !inviteRouteBlock.includes('requiresStudentAuth'),
  '/invite/register 应保持公开访问，不应配置 requiresStudentAuth'
)

assert(
  promoSource.includes("'/h5/#/invite/register?code='") &&
    !promoSource.includes("'/h5/#/student/register?code='"),
  '介绍人端推广链接应指向邀请注册页，而不是普通学生注册页'
)

assert(
  inviteSource.includes('getPromoReferrer') &&
    inviteSource.includes('registerStudent') &&
    inviteSource.includes('setStudentToken') &&
    inviteSource.includes('setStudentInfo') &&
    inviteSource.includes("this.$router.replace('/student/home')"),
  '邀请注册页应查询介绍人、注册学生、保存登录态并进入学生首页'
)

assert(
  inviteSource.includes('this.promoCode = this.normalizePromoCode(this.$route.query.code)') &&
    inviteSource.includes('getPromoReferrer(this.promoCode)'),
  '邀请注册页应从 this.$route.query.code 初始化 promoCode，并用该 promoCode 查询介绍人'
)

assert(
  inviteSource.includes('{{ referrerName }}') &&
    inviteSource.includes('{{ promoCode }}') &&
    inviteSource.includes('注册后自动绑定') &&
    (inviteSource.includes('专属邀请') || inviteSource.includes('邀请你开启职校报名通道')),
  '邀请注册页应展示介绍人、推广码、自动绑定说明和邀请页核心文案'
)

assert(
  !inviteSource.includes('label="推广码 / 推荐码"') &&
    !inviteSource.includes('v-model.trim="form.promoCode"') &&
    inviteSource.includes('promoCode: this.promoCode'),
  '邀请注册页不应展示可编辑推广码输入框，但提交注册时应携带推广码'
)

assert(
  inviteSource.includes('推广链接不可用') &&
    inviteSource.includes('goNormalRegister'),
  '邀请注册页应提供推广链接异常时的兜底入口'
)

assert(
  inviteSource.includes('if (!this.promoCode || !this.isValidPromoCode(this.promoCode))') &&
    inviteSource.includes('isValidPromoCode(value)') &&
    inviteSource.includes('!this.referrer || !this.referrer.referrerName') &&
    inviteSource.includes('}).catch(() => {') &&
    inviteSource.includes("this.$router.push('/student/register')"),
  '邀请注册页应覆盖缺失/非法 code、无效介绍人、查询失败和普通注册兜底分支'
)

assert(
  inviteSource.includes("path: '/student/login'") &&
    inviteSource.includes('redirect') &&
    inviteSource.includes('code: this.promoCode'),
  '邀请注册页应提供带 code 和 redirect 的已有账号登录入口'
)

console.log('invite-register-ui tests passed')
