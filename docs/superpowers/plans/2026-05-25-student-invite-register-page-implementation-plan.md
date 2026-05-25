# Student Invite Register Page Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a dedicated H5 invite registration page for referrer promotion links, and update referrer promotion QR/link generation to use it.

**Architecture:** Keep backend APIs unchanged: the invite page uses existing `getPromoReferrer(code)` to load referrer information and existing `registerStudent(data)` to create the student and bind the referrer by promo code. Add one new H5 Vue route and page, then update the referrer promotion page to generate `/h5/#/invite/register?code=...`.

**Tech Stack:** RuoYi-Vue H5 app, Vue 2, Vue Router hash mode, Element UI, existing H5 request/auth utilities, Node static tests, `npm run build:prod`.

---

## File Structure

- Create `ruoyi-h5/src/views/student/inviteRegister.vue`
  - Dedicated invite landing page and registration form.
  - Responsible for querying referrer information, showing invite UI, submitting registration, saving student login state, and routing to the student home page.

- Modify `ruoyi-h5/src/router/index.js`
  - Add public route `/invite/register`.

- Modify `ruoyi-h5/src/views/referrer/promo.vue`
  - Generate QR/link to `/h5/#/invite/register?code=...`.
  - Adjust copy text so the referrer understands this is an invitation registration page.

- Create `ruoyi-h5/test/invite-register-ui.test.js`
  - Static regression coverage for the new route, new promotion link, hidden promo code field, and direct-login registration behavior.

- No backend code is required.
  - Existing public API `GET /h5/referrer/promo/{promoCode}` validates and returns referrer info.
  - Existing public API `POST /h5/student/auth/register` registers the student and returns token/student info.

---

### Task 1: Add Failing Static Test

**Files:**
- Create: `ruoyi-h5/test/invite-register-ui.test.js`
- Read: `ruoyi-h5/src/router/index.js`
- Read: `ruoyi-h5/src/views/referrer/promo.vue`
- Read: `ruoyi-h5/src/views/student/inviteRegister.vue`

- [ ] **Step 1: Write the failing test**

Create `ruoyi-h5/test/invite-register-ui.test.js`:

```js
const assert = require('assert')
const fs = require('fs')
const path = require('path')

const routerPath = path.resolve(__dirname, '../src/router/index.js')
const promoPath = path.resolve(__dirname, '../src/views/referrer/promo.vue')
const invitePath = path.resolve(__dirname, '../src/views/student/inviteRegister.vue')

const routerSource = fs.readFileSync(routerPath, 'utf8')
const promoSource = fs.readFileSync(promoPath, 'utf8')
const inviteSource = fs.existsSync(invitePath) ? fs.readFileSync(invitePath, 'utf8') : ''

assert(
  routerSource.includes("path: '/invite/register'") &&
    routerSource.includes("component: () => import('@/views/student/inviteRegister')"),
  'H5 路由应包含独立的 /invite/register 邀请注册页'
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

console.log('invite-register-ui tests passed')
```

- [ ] **Step 2: Run the test and verify RED**

Run:

```bash
cd ruoyi-h5
node test/invite-register-ui.test.js
```

Expected:

```text
AssertionError: H5 路由应包含独立的 /invite/register 邀请注册页
```

The failure proves the new route/page has not been implemented yet.

---

### Task 2: Add Invite Registration Route And Page

**Files:**
- Modify: `ruoyi-h5/src/router/index.js`
- Create: `ruoyi-h5/src/views/student/inviteRegister.vue`
- Test: `ruoyi-h5/test/invite-register-ui.test.js`

- [ ] **Step 1: Add the route**

In `ruoyi-h5/src/router/index.js`, add this public route after `/student/register`:

```js
{
  path: '/invite/register',
  component: () => import('@/views/student/inviteRegister')
},
```

Do not add `meta.requiresStudentAuth`; this page must be accessible from public QR links.

- [ ] **Step 2: Create the page skeleton with real data flow**

Create `ruoyi-h5/src/views/student/inviteRegister.vue` with the following structure. Keep the validators equivalent to `student/register.vue`, but do not include `form.promoCode` as an editable form field.

```vue
<template>
  <div class="student-shell student-invite-shell">
    <div class="student-page" v-loading="referrerLoading">
      <section v-if="referrerError" class="student-card invite-error-card">
        <div class="invite-error-icon"><i class="el-icon-warning-outline"></i></div>
        <h1>推广链接不可用</h1>
        <p>{{ referrerError }}</p>
        <el-button class="student-primary-button" @click="goNormalRegister">进入普通注册</el-button>
      </section>

      <template v-else>
        <section class="invite-hero-card">
          <div class="invite-brand-row">
            <div class="invite-brand">
              <span><i class="el-icon-reading"></i></span>
              <strong>赣州职专择校助手</strong>
            </div>
            <em>专属邀请</em>
          </div>
          <h1>{{ referrerName }}邀请你开启职校报名通道</h1>
          <p>填写基础资料后，系统会结合分数、区县和学校信息，为你推荐更合适的赣州职专。</p>
          <div class="invite-referrer-panel">
            <span>{{ referrerInitial }}</span>
            <div>
              <strong>{{ referrerName }}</strong>
              <p>推广码 {{ promoCode }} · 注册后自动绑定</p>
            </div>
          </div>
        </section>

        <section class="invite-trust-strip">
          <div><strong>自动绑定</strong><span>无需手动填写推荐码</span></div>
          <div><strong>自主选校</strong><span>绑定不影响学校选择</span></div>
          <div><strong>直接进入</strong><span>注册后进入学生端</span></div>
        </section>

        <section class="student-card invite-form-card">
          <div class="invite-form-head">
            <div>
              <h2>完善报名资料</h2>
              <p>先填必要信息，后面可在“我的”继续补充。</p>
            </div>
            <span>约 1 分钟</span>
          </div>

          <el-form ref="form" class="student-auth-form" :model="form" :rules="rules" label-position="top">
            <el-form-item label="姓名" prop="studentName">
              <el-input v-model.trim="form.studentName" placeholder="请输入学生姓名" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model.trim="form.phone" placeholder="请输入手机号" type="tel" inputmode="numeric" maxlength="11" />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input v-model="form.password" placeholder="请设置登录密码" show-password />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="form.confirmPassword" placeholder="请再次输入密码" show-password />
            </el-form-item>
            <el-form-item label="中考分数" prop="examScore">
              <el-input v-model.number="form.examScore" placeholder="请输入中考分数" type="number" min="0" max="900" />
            </el-form-item>
            <el-form-item label="所在区县" prop="district">
              <el-select v-model="form.district" class="student-district-select" filterable placeholder="请选择所在区县" :loading="districtLoading">
                <el-option v-for="dict in districtOptions" :key="dict.value" :label="dict.label" :value="dict.value" />
              </el-select>
            </el-form-item>
            <el-form-item label="毕业学校" prop="graduateSchool">
              <el-input v-model.trim="form.graduateSchool" placeholder="可选，请输入毕业学校" />
            </el-form-item>
            <el-form-item label="家长电话" prop="parentPhone">
              <el-input v-model.trim="form.parentPhone" placeholder="可选，请输入家长电话" type="tel" inputmode="numeric" maxlength="11" />
            </el-form-item>

            <div class="invite-binding-note">
              <i class="el-icon-success"></i>
              <span>已识别{{ referrerName }}的推广链接，注册成功后自动绑定推荐关系。</span>
            </div>

            <el-button class="student-primary-button" :loading="loading" @click="submitForm">
              注册并进入学生端
            </el-button>
            <p class="invite-login-link">已有学生账号？<button type="button" @click="goLogin">登录并绑定{{ referrerName }}</button></p>
          </el-form>
        </section>
      </template>
    </div>
  </div>
</template>

<script>
import { getH5Dicts } from '@/api/dict'
import { getPromoReferrer } from '@/api/student'
import { registerStudent } from '@/api/studentAuth'
import { setStudentInfo, setStudentToken } from '@/utils/auth'

export default {
  name: 'StudentInviteRegister',
  data() {
    const validatePhone = (rule, value, callback) => {
      if (!value) {
        callback(new Error('请输入手机号'))
        return
      }
      if (!/^1[3-9]\d{9}$/.test(value)) {
        callback(new Error('请输入正确的手机号'))
        return
      }
      callback()
    }
    const validateOptionalPhone = (rule, value, callback) => {
      if (value && !/^1[3-9]\d{9}$/.test(value)) {
        callback(new Error('请输入正确的手机号'))
        return
      }
      callback()
    }
    const validatePassword = (rule, value, callback) => {
      if (!value) {
        callback(new Error(rule.field === 'confirmPassword' ? '请再次输入密码' : '请设置登录密码'))
        return
      }
      if (value.length < 6 || value.length > 20) {
        callback(new Error('密码长度为 6-20 位'))
        return
      }
      callback()
    }
    const validateExamScore = (rule, value, callback) => {
      if (value === undefined || value === null || value === '') {
        callback(new Error('请输入中考分数'))
        return
      }
      if (Number(value) < 0 || Number(value) > 900) {
        callback(new Error('中考分数范围为 0-900'))
        return
      }
      callback()
    }

    return {
      promoCode: '',
      referrer: null,
      referrerError: '',
      referrerLoading: false,
      loading: false,
      districtLoading: false,
      districtOptions: [],
      form: {
        studentName: '',
        phone: '',
        password: '',
        confirmPassword: '',
        examScore: undefined,
        district: '',
        graduateSchool: '',
        parentPhone: ''
      },
      rules: {
        studentName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        phone: [{ validator: validatePhone, trigger: 'blur' }],
        password: [{ validator: validatePassword, trigger: 'blur' }],
        confirmPassword: [{ validator: validatePassword, trigger: 'blur' }],
        examScore: [{ validator: validateExamScore, trigger: 'blur' }],
        district: [{ required: true, message: '请选择所在区县', trigger: 'change' }],
        parentPhone: [{ validator: validateOptionalPhone, trigger: 'blur' }]
      }
    }
  },
  computed: {
    referrerName() {
      return (this.referrer && this.referrer.referrerName) || '推荐老师'
    },
    referrerInitial() {
      return this.referrerName.slice(0, 1)
    }
  },
  created() {
    this.promoCode = this.normalizePromoCode(this.$route.query.code)
    this.loadDistrictOptions()
    this.loadReferrer()
  },
  methods: {
    normalizePromoCode(value) {
      return typeof value === 'string' ? value.trim() : ''
    },
    isValidPromoCode(value) {
      return /^[A-Za-z0-9_-]{3,32}$/.test(value)
    },
    loadReferrer() {
      if (!this.promoCode || !this.isValidPromoCode(this.promoCode)) {
        this.referrerError = '推广链接缺少有效推荐码，你可以继续使用普通注册入口。'
        return
      }
      this.referrerLoading = true
      getPromoReferrer(this.promoCode).then(response => {
        this.referrer = response.data || null
        if (!this.referrer || !this.referrer.referrerName) {
          this.referrerError = '推广链接已失效，你可以继续使用普通注册入口。'
        }
      }).catch(() => {
        this.referrerError = '推广链接已失效，你可以继续使用普通注册入口。'
      }).finally(() => {
        this.referrerLoading = false
      })
    },
    loadDistrictOptions() {
      this.districtLoading = true
      getH5Dicts('adm_ganzhou_district').then(response => {
        this.districtOptions = this.normalizeDictOptions(response.data)
      }).finally(() => {
        this.districtLoading = false
      })
    },
    normalizeDictOptions(data) {
      if (!Array.isArray(data)) {
        return []
      }
      return data.map(item => ({
        label: item.dictLabel || item.label,
        value: item.dictValue || item.value
      })).filter(item => item.label && item.value)
    },
    submitForm() {
      if (this.referrerError || !this.referrer) {
        this.$message.warning('当前推广链接不可用，请使用普通注册入口')
        return
      }
      this.$refs.form.validate(valid => {
        if (!valid) {
          return
        }
        if (this.form.password !== this.form.confirmPassword) {
          this.$message.warning('两次输入的密码不一致')
          return
        }
        const data = {
          studentName: this.form.studentName,
          phone: this.form.phone,
          examScore: this.form.examScore,
          district: this.form.district,
          graduateSchool: this.form.graduateSchool,
          parentPhone: this.form.parentPhone,
          promoCode: this.promoCode,
          password: this.form.password
        }
        this.loading = true
        registerStudent(data).then(response => {
          const result = response.data || {}
          if (!result.token || !result.student) {
            this.$message.error('注册状态返回异常，请稍后重试')
            return
          }
          setStudentToken(result.token)
          setStudentInfo(result.student)
          this.$router.replace('/student/home')
        }).finally(() => {
          this.loading = false
        })
      })
    },
    goLogin() {
      this.$router.push({
        path: '/student/login',
        query: {
          code: this.promoCode,
          redirect: '/student/home'
        }
      })
    },
    goNormalRegister() {
      this.$router.push('/student/register')
    }
  }
}
</script>
```

- [ ] **Step 3: Add scoped styles to the same file**

Add the scoped styles below at the end of `inviteRegister.vue`. Keep class names page-specific so global H5 styles do not become tangled.

```vue
<style scoped>
.student-invite-shell {
  background:
    radial-gradient(circle at 16% 6%, rgba(242, 169, 59, 0.14), transparent 28%),
    linear-gradient(180deg, #f7faf9 0%, #eef4f1 58%, #f7faf9 100%);
}

.invite-hero-card {
  overflow: hidden;
  position: relative;
  padding: 20px 18px 18px;
  border-radius: 24px;
  background: linear-gradient(145deg, #10533a, #25805c);
  color: #fff;
  box-shadow: 0 16px 32px rgba(31, 124, 88, 0.2);
}

.invite-brand-row {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 18px;
}

.invite-brand {
  display: flex;
  align-items: center;
  gap: 10px;
}

.invite-brand span {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 34px;
  height: 34px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.14);
}

.invite-brand strong {
  font-size: 13px;
}

.invite-brand-row em {
  padding: 7px 10px;
  border-radius: 999px;
  background: rgba(255, 244, 221, 0.18);
  color: #fff4dd;
  font-size: 12px;
  font-style: normal;
  font-weight: 700;
}

.invite-hero-card h1 {
  position: relative;
  z-index: 1;
  margin: 0;
  font-size: 26px;
  line-height: 1.18;
}

.invite-hero-card > p {
  position: relative;
  z-index: 1;
  margin: 10px 0 0;
  color: rgba(255, 255, 255, 0.82);
  font-size: 14px;
  line-height: 1.65;
}

.invite-referrer-panel {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 18px;
  padding: 12px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.12);
}

.invite-referrer-panel > span {
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 46px;
  width: 46px;
  height: 46px;
  border-radius: 16px;
  background: #fff;
  color: #0f4f3a;
  font-size: 18px;
  font-weight: 900;
}

.invite-referrer-panel strong {
  display: block;
  font-size: 16px;
}

.invite-referrer-panel p {
  margin: 3px 0 0;
  color: rgba(255, 255, 255, 0.72);
  font-size: 12px;
}

.invite-trust-strip {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  margin: 12px 0 14px;
}

.invite-trust-strip div {
  min-height: 66px;
  padding: 10px 8px;
  border: 1px solid rgba(31, 124, 88, 0.1);
  border-radius: 16px;
  background: #fff;
  box-shadow: 0 10px 22px rgba(29, 54, 78, 0.06);
}

.invite-trust-strip strong {
  display: block;
  color: #0f4f3a;
  font-size: 15px;
}

.invite-trust-strip span {
  display: block;
  margin-top: 5px;
  color: var(--student-text-muted);
  font-size: 11px;
  line-height: 1.35;
}

.invite-form-card {
  padding: 16px;
}

.invite-form-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}

.invite-form-head h2 {
  margin: 0;
  font-size: 18px;
  line-height: 1.25;
}

.invite-form-head p {
  margin: 4px 0 0;
  color: var(--student-text-muted);
  font-size: 12px;
  line-height: 1.45;
}

.invite-form-head > span {
  flex: 0 0 auto;
  padding: 8px 11px;
  border-radius: 999px;
  background: #fff4dd;
  color: #9b5d08;
  font-size: 12px;
  font-weight: 800;
}

.invite-binding-note {
  display: flex;
  align-items: flex-start;
  gap: 9px;
  margin: 2px 0 14px;
  padding: 12px;
  border-radius: 16px;
  background: var(--student-surface-soft);
  color: var(--student-primary-strong);
  font-size: 12px;
  line-height: 1.55;
}

.invite-binding-note i {
  margin-top: 2px;
}

.invite-login-link {
  margin: 12px 0 0;
  text-align: center;
  color: var(--student-text-muted);
  font-size: 13px;
}

.invite-login-link button {
  border: 0;
  padding: 0;
  background: transparent;
  color: var(--student-primary-strong);
  font-weight: 800;
}

.invite-error-card {
  margin-top: 24px;
  text-align: center;
}

.invite-error-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 54px;
  height: 54px;
  margin: 0 auto 14px;
  border-radius: 18px;
  background: #fff4dd;
  color: #9b5d08;
  font-size: 24px;
}

.invite-error-card h1 {
  margin: 0;
  font-size: 22px;
}

.invite-error-card p {
  margin: 10px 0 18px;
  color: var(--student-text-muted);
  font-size: 14px;
  line-height: 1.7;
}
</style>
```

- [ ] **Step 4: Run the static test**

Run:

```bash
cd ruoyi-h5
node test/invite-register-ui.test.js
```

Expected:

```text
AssertionError: 介绍人端推广链接应指向邀请注册页，而不是普通学生注册页
```

This is expected because the route/page now exists, but `/referrer/promo` still generates the old link.

---

### Task 3: Update Referrer Promotion Link And Copy

**Files:**
- Modify: `ruoyi-h5/src/views/referrer/promo.vue`
- Test: `ruoyi-h5/test/invite-register-ui.test.js`

- [ ] **Step 1: Change `promoLink`**

In `ruoyi-h5/src/views/referrer/promo.vue`, replace the computed `promoLink()` return value with:

```js
return window.location.origin + '/h5/#/invite/register?code=' + encodeURIComponent(this.promoCode)
```

- [ ] **Step 2: Update visible copy in the template**

In the first card of `promo.vue`, update copy so it describes the new invite page:

```vue
<section class="student-card referrer-promo-card">
  <span>学生邀请页</span>
  <strong>{{ promoCode || '-' }}</strong>
  <p>学生打开后会看到你的介绍人信息，注册成功后自动绑定到你名下。</p>
</section>
```

In the QR section title, use:

```vue
<h2 class="student-section-title">邀请注册二维码</h2>
```

Keep the existing QR generation, copy button, loading, and bottom nav behavior.

- [ ] **Step 3: Run the static test and verify GREEN**

Run:

```bash
cd ruoyi-h5
node test/invite-register-ui.test.js
```

Expected:

```text
invite-register-ui tests passed
```

---

### Task 4: Verify Existing H5 Regression Tests

**Files:**
- Read: `ruoyi-h5/test/referrer-h5-ui.test.js`
- Read: `ruoyi-h5/test/h5-dict-api.test.js`
- Read: `ruoyi-h5/test/student-login-timeout.test.js`
- Test: `ruoyi-h5/test/invite-register-ui.test.js`

- [ ] **Step 1: Run all related H5 static tests**

Run:

```bash
cd ruoyi-h5
node test/invite-register-ui.test.js
node test/referrer-h5-ui.test.js
node test/h5-dict-api.test.js
node test/student-login-timeout.test.js
```

Expected:

```text
invite-register-ui tests passed
referrer-h5-ui tests passed
h5-dict-api tests passed
student-login-timeout tests passed
```

- [ ] **Step 2: If `student-login-timeout.test.js` fails because of `/invite/register`**

Only make this change if the failure shows the timeout helper redirects `/invite/register` incorrectly.

Modify `ruoyi-h5/src/utils/studentLoginTimeout.js` so invite route is treated as a public student auth-adjacent page:

```js
const STUDENT_AUTH_PAGES = [
  '/student/login',
  '/student/register',
  '/student/forgot-password',
  '/invite/register'
]

export function isStudentRoute(route) {
  const path = route && route.path
  return typeof path === 'string' && (path.indexOf('/student/') === 0 || path === '/invite/register')
}
```

Re-run:

```bash
cd ruoyi-h5
node test/student-login-timeout.test.js
node test/invite-register-ui.test.js
```

Expected:

```text
student-login-timeout tests passed
invite-register-ui tests passed
```

---

### Task 5: Build And Manual Smoke Check

**Files:**
- Build: `ruoyi-h5`
- Optional browser check: H5 dev URL if a dev server is already running.

- [ ] **Step 1: Run production build**

Run:

```bash
cd ruoyi-h5
npm run build:prod
```

Expected:

```text
DONE  Build complete. The dist directory is ready to be deployed.
```

Existing webpack asset-size warnings are acceptable if the command exits with code 0.

- [ ] **Step 2: Manual browser smoke check**

If a local H5 dev server is running, open:

```text
http://localhost:<h5-port>/#/invite/register?code=GZ000001
```

Verify:

- The hero says `推荐老师邀请你开启职校报名通道` before referrer data loads, then shows the real referrer name after `/h5/referrer/promo/{code}` returns.
- The page shows the referrer panel and automatic binding note.
- No editable “推广码 / 推荐码” field is visible.
- The primary button text is `注册并进入学生端`.
- Invalid code such as `#/invite/register?code=BAD` shows the `推广链接不可用` fallback.

- [ ] **Step 3: Manual referrer promotion check**

Open the referrer promo page with a logged-in referrer:

```text
http://localhost:<h5-port>/#/referrer/promo
```

Verify:

- The displayed link contains `#/invite/register?code=`.
- The QR code is generated from the new invite URL.
- Copying the link copies the new invite URL.

---

### Task 6: Commit

**Files:**
- `ruoyi-h5/src/router/index.js`
- `ruoyi-h5/src/views/student/inviteRegister.vue`
- `ruoyi-h5/src/views/referrer/promo.vue`
- `ruoyi-h5/test/invite-register-ui.test.js`

- [ ] **Step 1: Check staged diff**

Run:

```bash
git diff --check -- ruoyi-h5/src/router/index.js ruoyi-h5/src/views/student/inviteRegister.vue ruoyi-h5/src/views/referrer/promo.vue ruoyi-h5/test/invite-register-ui.test.js
git diff --stat -- ruoyi-h5/src/router/index.js ruoyi-h5/src/views/student/inviteRegister.vue ruoyi-h5/src/views/referrer/promo.vue ruoyi-h5/test/invite-register-ui.test.js
```

Expected:

```text
```

for `git diff --check`, and a stat showing only the four intended files.

- [ ] **Step 2: Commit the implementation**

Run:

```bash
git add -- ruoyi-h5/src/router/index.js ruoyi-h5/src/views/student/inviteRegister.vue ruoyi-h5/src/views/referrer/promo.vue ruoyi-h5/test/invite-register-ui.test.js
git commit -m "feat: add student invite registration page"
```

Expected:

```text
[codex/admission-platform-mvp <commit>] feat: add student invite registration page
```

---

## Self-Review

Spec coverage:

- Dedicated invite registration route: Task 2.
- Invite UI with referrer information: Task 2.
- No editable promo code field: Task 1 and Task 2.
- Registration carries promo code and enters student home: Task 1 and Task 2.
- Referrer promo link/QR updated: Task 3.
- Invalid promo fallback: Task 2 and Task 5.
- H5 build and regression verification: Task 4 and Task 5.

Placeholder scan:

- This plan contains no placeholder markers or undefined future work.

Type consistency:

- The page uses existing API names `getPromoReferrer`, `registerStudent`, `getH5Dicts`, `setStudentToken`, and `setStudentInfo`.
- The submitted registration payload uses existing field names: `studentName`, `phone`, `examScore`, `district`, `graduateSchool`, `parentPhone`, `promoCode`, and `password`.
