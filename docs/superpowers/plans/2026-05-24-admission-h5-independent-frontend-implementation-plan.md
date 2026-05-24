# Admission H5 Independent Frontend Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Split the student/referrer H5 frontend out of `ruoyi-ui` into an independently built and deployed `ruoyi-h5` project while preserving all current H5 behavior.

**Architecture:** Create a new Vue 2 + Vue CLI H5 app under `ruoyi-h5`, migrate the existing H5 API client, styles, router, and pages into it, and configure production deployment under `/h5/` with hash routing. Then remove H5 routes, views, API files, styles, and auth whitelist entries from `ruoyi-ui` so the admin frontend and H5 frontend build independently against the same backend `/h5/**` APIs.

**Tech Stack:** Vue 2.6, Vue Router 3, Vue CLI 4, Element UI 2, Axios, Sass, RuoYi-Vue backend APIs.

---

## Source References

- Design spec: `docs/superpowers/specs/2026-05-24-admission-h5-independent-frontend-design.md`
- Existing H5 pages: `ruoyi-ui/src/views/h5/admission/**`
- Existing H5 API client: `ruoyi-ui/src/api/h5/admission.js`
- Existing H5 styles: `ruoyi-ui/src/assets/styles/admission-h5.scss`
- Existing admin router: `ruoyi-ui/src/router/index.js`
- Existing admin permission guard: `ruoyi-ui/src/permission.js`
- Existing backend H5 controllers: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/h5/H5AdmissionController.java`, `ruoyi-admin/src/main/java/com/ruoyi/web/controller/h5/H5ReferrerController.java`

## Scope Check

This plan covers only frontend separation and related documentation. It does not change backend API paths, database schema, admin admission pages, or business rules.

Important workspace note: `sql/admission_test_data_20260524.sql` may be present as an untracked testing helper. Do not stage or commit it as part of this H5 split unless the human explicitly asks.

## File Structure

### Create `ruoyi-h5`

- `ruoyi-h5/package.json`: independent H5 scripts and dependencies.
- `ruoyi-h5/babel.config.js`: Vue CLI Babel config.
- `ruoyi-h5/vue.config.js`: `/h5/` production `publicPath`, dev proxy, and build output.
- `ruoyi-h5/.env.development`: H5 dev API base.
- `ruoyi-h5/.env.production`: H5 production API base.
- `ruoyi-h5/public/index.html`: H5 HTML shell.
- `ruoyi-h5/src/main.js`: app entry, Element UI registration, H5 styles.
- `ruoyi-h5/src/App.vue`: root router view.
- `ruoyi-h5/src/router/index.js`: hash routes for student/referrer H5 pages.
- `ruoyi-h5/src/utils/request.js`: lightweight anonymous request wrapper.
- `ruoyi-h5/src/api/admission.js`: H5 API methods.
- `ruoyi-h5/src/assets/styles/admission-h5.scss`: H5 visual system.
- `ruoyi-h5/src/views/student/*.vue`: student H5 pages.
- `ruoyi-h5/src/views/referrer/*.vue`: referrer H5 pages.

### Modify `ruoyi-ui`

- `ruoyi-ui/src/router/index.js`: remove H5 constant routes.
- `ruoyi-ui/src/main.js`: remove `admission-h5.scss` import.
- `ruoyi-ui/src/permission.js`: remove `/h5/**` whitelist entry.
- Delete `ruoyi-ui/src/api/h5/admission.js`.
- Delete `ruoyi-ui/src/views/h5/admission/**`.
- Delete `ruoyi-ui/src/assets/styles/admission-h5.scss`.

### Documentation

- Modify `docs/admission-acceptance-checklist.md`: update H5 URL, startup, and build checks.
- Create or modify `docs/admission-h5-startup.md`: concise startup and deployment notes for the independent H5 frontend.

---

## Task 1: Scaffold Independent `ruoyi-h5` Project

**Files:**
- Create: `ruoyi-h5/package.json`
- Create: `ruoyi-h5/babel.config.js`
- Create: `ruoyi-h5/vue.config.js`
- Create: `ruoyi-h5/.env.development`
- Create: `ruoyi-h5/.env.production`
- Create: `ruoyi-h5/public/index.html`
- Create: `ruoyi-h5/src/main.js`
- Create: `ruoyi-h5/src/App.vue`
- Create: `ruoyi-h5/src/router/index.js`
- Create: `ruoyi-h5/src/utils/request.js`

- [ ] **Step 1: Create H5 package metadata**

Create `ruoyi-h5/package.json`:

```json
{
  "name": "ruoyi-admission-h5",
  "version": "1.0.0",
  "description": "赣州职专招生推荐平台 H5",
  "private": true,
  "scripts": {
    "dev": "vue-cli-service serve",
    "build:prod": "vue-cli-service build",
    "preview": "npx serve dist"
  },
  "dependencies": {
    "axios": "0.30.3",
    "core-js": "3.37.1",
    "element-ui": "2.15.14",
    "vue": "2.6.12",
    "vue-router": "3.4.9"
  },
  "devDependencies": {
    "@vue/cli-plugin-babel": "4.4.6",
    "@vue/cli-service": "4.4.6",
    "sass": "1.32.13",
    "sass-loader": "10.1.1",
    "vue-template-compiler": "2.6.12"
  },
  "engines": {
    "node": ">=8.9",
    "npm": ">= 3.0.0"
  },
  "browserslist": [
    "> 1%",
    "last 2 versions"
  ]
}
```

- [ ] **Step 2: Add Vue CLI config files**

Create `ruoyi-h5/babel.config.js`:

```js
module.exports = {
  presets: [
    '@vue/cli-plugin-babel/preset'
  ]
}
```

Create `ruoyi-h5/.env.development`:

```properties
VUE_APP_TITLE=赣州职专招生推荐
VUE_APP_BASE_API=/dev-api
```

Create `ruoyi-h5/.env.production`:

```properties
VUE_APP_TITLE=赣州职专招生推荐
VUE_APP_BASE_API=/prod-api
```

- [ ] **Step 3: Add H5 `vue.config.js`**

Create `ruoyi-h5/vue.config.js`:

```js
'use strict'
const path = require('path')

function resolve(dir) {
  return path.join(__dirname, dir)
}

const name = process.env.VUE_APP_TITLE || '赣州职专招生推荐'
const baseUrl = 'http://localhost:8080'
const port = process.env.port || process.env.npm_config_port || 8081

module.exports = {
  publicPath: process.env.NODE_ENV === 'production' ? '/h5/' : '/',
  outputDir: 'dist',
  assetsDir: 'static',
  productionSourceMap: false,
  devServer: {
    host: '0.0.0.0',
    port: port,
    open: true,
    proxy: {
      [process.env.VUE_APP_BASE_API]: {
        target: baseUrl,
        changeOrigin: true,
        pathRewrite: {
          ['^' + process.env.VUE_APP_BASE_API]: ''
        }
      }
    },
    disableHostCheck: true
  },
  css: {
    loaderOptions: {
      sass: {
        sassOptions: { outputStyle: 'expanded' }
      }
    }
  },
  configureWebpack: {
    name: name,
    resolve: {
      alias: {
        '@': resolve('src')
      }
    }
  }
}
```

- [ ] **Step 4: Add public HTML shell**

Create `ruoyi-h5/public/index.html`:

```html
<!DOCTYPE html>
<html lang="zh-CN">
  <head>
    <meta charset="utf-8">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta name="viewport" content="width=device-width,initial-scale=1.0,maximum-scale=1.0,user-scalable=no">
    <title><%= htmlWebpackPlugin.options.title %></title>
  </head>
  <body>
    <noscript>
      <strong>请启用 JavaScript 后继续访问招生推荐平台。</strong>
    </noscript>
    <div id="app"></div>
  </body>
</html>
```

- [ ] **Step 5: Add app entry and root component**

Create `ruoyi-h5/src/main.js`:

```js
import Vue from 'vue'
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
import '@/assets/styles/admission-h5.scss'
import App from './App.vue'
import router from './router'

Vue.use(ElementUI)
Vue.config.productionTip = false

new Vue({
  router,
  render: h => h(App)
}).$mount('#app')
```

Create `ruoyi-h5/src/App.vue`:

```vue
<template>
  <router-view />
</template>

<script>
export default {
  name: 'AdmissionH5App'
}
</script>
```

- [ ] **Step 6: Add placeholder router**

Create `ruoyi-h5/src/router/index.js`:

```js
import Vue from 'vue'
import Router from 'vue-router'

Vue.use(Router)

export default new Router({
  mode: 'hash',
  routes: [
    {
      path: '/',
      redirect: '/student/register'
    }
  ]
})
```

- [ ] **Step 7: Add lightweight request wrapper**

Create `ruoyi-h5/src/utils/request.js`:

```js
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
```

- [ ] **Step 8: Verify scaffold builds far enough to resolve config**

Run:

```powershell
cd ruoyi-h5
npm install
npm run build:prod
```

Expected: build completes with a small Vue app.

- [ ] **Step 9: Commit scaffold**

```bash
git add ruoyi-h5
git commit -m "feat: scaffold admission h5 frontend"
```

---

## Task 2: Migrate H5 API, Styles, And Pages

**Files:**
- Create: `ruoyi-h5/src/api/admission.js`
- Create: `ruoyi-h5/src/assets/styles/admission-h5.scss`
- Create: `ruoyi-h5/src/views/student/register.vue`
- Create: `ruoyi-h5/src/views/student/schools.vue`
- Create: `ruoyi-h5/src/views/student/schoolDetail.vue`
- Create: `ruoyi-h5/src/views/student/success.vue`
- Create: `ruoyi-h5/src/views/referrer/login.vue`
- Create: `ruoyi-h5/src/views/referrer/dashboard.vue`
- Create: `ruoyi-h5/src/views/referrer/promo.vue`
- Create: `ruoyi-h5/src/views/referrer/students.vue`
- Modify: `ruoyi-h5/src/router/index.js`

- [ ] **Step 1: Copy H5 API client**

Create `ruoyi-h5/src/api/admission.js` from `ruoyi-ui/src/api/h5/admission.js`, changing only the import:

```js
import request from '@/utils/request'

export function registerStudent(data) {
  return request({
    url: '/h5/admission/student/register',
    method: 'post',
    data
  })
}

export function listH5Schools(query) {
  return request({
    url: '/h5/admission/schools',
    method: 'get',
    params: query
  })
}

export function getH5School(schoolId) {
  return request({
    url: '/h5/admission/schools/' + schoolId,
    method: 'get'
  })
}

export function recommendSchools(data) {
  return request({
    url: '/h5/admission/schools/recommend',
    method: 'post',
    data
  })
}

export function applySchool(data) {
  return request({
    url: '/h5/admission/apply',
    method: 'post',
    data
  })
}

export function loginReferrer(data) {
  return request({
    url: '/h5/referrer/login',
    method: 'post',
    data
  })
}

export function getReferrerStats(referrerId, promoCode) {
  return request({
    url: '/h5/referrer/' + referrerId + '/stats',
    method: 'get',
    params: { promoCode }
  })
}

export function listReferrerStudents(referrerId, promoCode) {
  return request({
    url: '/h5/referrer/' + referrerId + '/students',
    method: 'get',
    params: { promoCode }
  })
}
```

- [ ] **Step 2: Copy H5 styles**

Copy the full contents of `ruoyi-ui/src/assets/styles/admission-h5.scss` to `ruoyi-h5/src/assets/styles/admission-h5.scss`.

Do not change selectors. The root namespace remains `.admission-h5`.

- [ ] **Step 3: Copy student pages and update imports**

Copy:

```text
ruoyi-ui/src/views/h5/admission/student/register.vue     -> ruoyi-h5/src/views/student/register.vue
ruoyi-ui/src/views/h5/admission/student/schools.vue      -> ruoyi-h5/src/views/student/schools.vue
ruoyi-ui/src/views/h5/admission/student/schoolDetail.vue -> ruoyi-h5/src/views/student/schoolDetail.vue
ruoyi-ui/src/views/h5/admission/student/success.vue      -> ruoyi-h5/src/views/student/success.vue
```

In each copied file, replace:

```js
from '@/api/h5/admission'
```

with:

```js
from '@/api/admission'
```

Update student route pushes:

```js
this.$router.push('/h5/student/schools')
this.$router.push('/h5/student/register')
this.$router.push('/h5/student/school/' + school.schoolId)
this.$router.push('/h5/student/success')
```

to:

```js
this.$router.push('/student/schools')
this.$router.push('/student/register')
this.$router.push('/student/school/' + school.schoolId)
this.$router.push('/student/success')
```

- [ ] **Step 4: Copy referrer pages and update imports/routes**

Copy:

```text
ruoyi-ui/src/views/h5/admission/referrer/login.vue     -> ruoyi-h5/src/views/referrer/login.vue
ruoyi-ui/src/views/h5/admission/referrer/dashboard.vue -> ruoyi-h5/src/views/referrer/dashboard.vue
ruoyi-ui/src/views/h5/admission/referrer/promo.vue     -> ruoyi-h5/src/views/referrer/promo.vue
ruoyi-ui/src/views/h5/admission/referrer/students.vue  -> ruoyi-h5/src/views/referrer/students.vue
```

In each copied file, replace:

```js
from '@/api/h5/admission'
```

with:

```js
from '@/api/admission'
```

Update referrer route pushes/replaces:

```js
'/h5/referrer/login'
'/h5/referrer/dashboard'
'/h5/referrer/promo'
'/h5/referrer/students'
```

to:

```js
'/referrer/login'
'/referrer/dashboard'
'/referrer/promo'
'/referrer/students'
```

- [ ] **Step 5: Update promo link generation**

In `ruoyi-h5/src/views/referrer/promo.vue`, set:

```js
return window.location.origin + '/h5/#/student/register?code=' + encodeURIComponent(this.promoCode)
```

Expected copied-link example:

```text
http://localhost:8081/h5/#/student/register?code=GZTEST001
```

For local dev on port 8081, the path still contains `/h5/`; this intentionally previews the production URL format.

- [ ] **Step 6: Add full H5 routes**

Replace `ruoyi-h5/src/router/index.js` with:

```js
import Vue from 'vue'
import Router from 'vue-router'

Vue.use(Router)

export default new Router({
  mode: 'hash',
  routes: [
    {
      path: '/',
      redirect: '/student/register'
    },
    {
      path: '/student/register',
      component: () => import('@/views/student/register')
    },
    {
      path: '/student/schools',
      component: () => import('@/views/student/schools')
    },
    {
      path: '/student/school/:schoolId',
      component: () => import('@/views/student/schoolDetail')
    },
    {
      path: '/student/success',
      component: () => import('@/views/student/success')
    },
    {
      path: '/referrer/login',
      component: () => import('@/views/referrer/login')
    },
    {
      path: '/referrer/dashboard',
      component: () => import('@/views/referrer/dashboard')
    },
    {
      path: '/referrer/promo',
      component: () => import('@/views/referrer/promo')
    },
    {
      path: '/referrer/students',
      component: () => import('@/views/referrer/students')
    }
  ]
})
```

- [ ] **Step 7: Run H5 static source checks**

Run:

```powershell
node -e "const fs=require('fs'); const files=['src/views/student/register.vue','src/views/student/schools.vue','src/views/student/schoolDetail.vue','src/views/student/success.vue','src/views/referrer/login.vue','src/views/referrer/dashboard.vue','src/views/referrer/promo.vue','src/views/referrer/students.vue']; for (const f of files) { const s=fs.readFileSync(f,'utf8'); if(!s.includes('<template>')||!s.includes('<script>')) throw new Error(f+' missing SFC blocks'); } console.log('h5 pages ok')"
```

Expected:

```text
h5 pages ok
```

- [ ] **Step 8: Build H5 app**

Run:

```powershell
cd ruoyi-h5
npm run build:prod
```

Expected: build completes and writes `ruoyi-h5/dist`.

- [ ] **Step 9: Commit migrated H5 app**

```bash
git add ruoyi-h5
git commit -m "feat: migrate admission h5 app"
```

---

## Task 3: Remove H5 Coupling From `ruoyi-ui`

**Files:**
- Modify: `ruoyi-ui/src/router/index.js`
- Modify: `ruoyi-ui/src/main.js`
- Modify: `ruoyi-ui/src/permission.js`
- Delete: `ruoyi-ui/src/api/h5/admission.js`
- Delete: `ruoyi-ui/src/views/h5/admission/referrer/dashboard.vue`
- Delete: `ruoyi-ui/src/views/h5/admission/referrer/login.vue`
- Delete: `ruoyi-ui/src/views/h5/admission/referrer/promo.vue`
- Delete: `ruoyi-ui/src/views/h5/admission/referrer/students.vue`
- Delete: `ruoyi-ui/src/views/h5/admission/student/register.vue`
- Delete: `ruoyi-ui/src/views/h5/admission/student/schools.vue`
- Delete: `ruoyi-ui/src/views/h5/admission/student/schoolDetail.vue`
- Delete: `ruoyi-ui/src/views/h5/admission/student/success.vue`
- Delete: `ruoyi-ui/src/assets/styles/admission-h5.scss`

- [ ] **Step 1: Remove H5 routes from admin router**

In `ruoyi-ui/src/router/index.js`, delete the 8 route objects whose paths are:

```text
/h5/student/register
/h5/student/schools
/h5/student/school/:schoolId
/h5/student/success
/h5/referrer/login
/h5/referrer/dashboard
/h5/referrer/promo
/h5/referrer/students
```

Keep `/login`, `/register`, `/404`, `/401`, and admin routes unchanged.

- [ ] **Step 2: Remove H5 style import from admin entry**

In `ruoyi-ui/src/main.js`, remove exactly this line:

```js
import '@/assets/styles/admission-h5.scss' // admission h5 css
```

Do not remove RuoYi global style imports:

```js
import '@/assets/styles/index.scss'
import '@/assets/styles/ruoyi.scss'
```

- [ ] **Step 3: Remove H5 auth whitelist from admin permission guard**

In `ruoyi-ui/src/permission.js`, change:

```js
const whiteList = ['/login', '/register', '/h5/**']
```

to:

```js
const whiteList = ['/login', '/register']
```

- [ ] **Step 4: Delete old embedded H5 files**

Delete:

```text
ruoyi-ui/src/api/h5/admission.js
ruoyi-ui/src/views/h5/admission/referrer/dashboard.vue
ruoyi-ui/src/views/h5/admission/referrer/login.vue
ruoyi-ui/src/views/h5/admission/referrer/promo.vue
ruoyi-ui/src/views/h5/admission/referrer/students.vue
ruoyi-ui/src/views/h5/admission/student/register.vue
ruoyi-ui/src/views/h5/admission/student/schools.vue
ruoyi-ui/src/views/h5/admission/student/schoolDetail.vue
ruoyi-ui/src/views/h5/admission/student/success.vue
ruoyi-ui/src/assets/styles/admission-h5.scss
```

Remove now-empty directories under `ruoyi-ui/src/views/h5` and `ruoyi-ui/src/api/h5` if they are empty.

- [ ] **Step 5: Verify admin no longer references embedded H5**

Run:

```powershell
rg -n "views/h5|api/h5|admission-h5|/h5/student|/h5/referrer|/h5/\\*\\*" ruoyi-ui/src
```

Expected: no matches.

- [ ] **Step 6: Build admin frontend**

Run:

```powershell
cd ruoyi-ui
npm run build:prod
```

Expected: build completes. Existing asset-size warnings are acceptable.

- [ ] **Step 7: Commit admin cleanup**

```bash
git add ruoyi-ui/src/router/index.js ruoyi-ui/src/main.js ruoyi-ui/src/permission.js ruoyi-ui/src/api/h5 ruoyi-ui/src/views/h5 ruoyi-ui/src/assets/styles/admission-h5.scss
git commit -m "refactor: remove embedded admission h5 from admin ui"
```

---

## Task 4: Verify Backend Compatibility And H5 Runtime URLs

**Files:**
- Review: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/h5/H5AdmissionController.java`
- Review: `ruoyi-admin/src/main/java/com/ruoyi/web/controller/h5/H5ReferrerController.java`
- Review: `ruoyi-h5/src/api/admission.js`
- Review: `ruoyi-h5/src/views/referrer/promo.vue`

- [ ] **Step 1: Compile backend**

Run:

```powershell
& "C:\Program Files\Apache\maven\apache-maven-3.9.16\bin\mvn.cmd" -pl ruoyi-admin -am -DskipTests compile
```

If `mvn` is on PATH, this equivalent command is fine:

```powershell
mvn -pl ruoyi-admin -am -DskipTests compile
```

Expected:

```text
BUILD SUCCESS
```

- [ ] **Step 2: Verify H5 API paths remain unchanged**

Run:

```powershell
rg -n "url: '/h5/admission|url: '/h5/referrer|@RequestMapping\\(\"/h5" ruoyi-h5/src/api/admission.js ruoyi-admin/src/main/java/com/ruoyi/web/controller/h5
```

Expected: API client and backend controllers still use `/h5/admission/**` and `/h5/referrer/**`.

- [ ] **Step 3: Verify promo link uses `/h5/#/`**

Run:

```powershell
rg -n "/h5/#/student/register" ruoyi-h5/src/views/referrer/promo.vue
```

Expected: one match in `promoLink()`.

- [ ] **Step 4: Verify both frontends build independently**

Run:

```powershell
cd ruoyi-ui
npm run build:prod
```

Expected: admin frontend build completes.

Run:

```powershell
cd ..\ruoyi-h5
npm run build:prod
```

Expected: H5 frontend build completes.

- [ ] **Step 5: Commit verification-only adjustments if needed**

If no files changed, skip commit. If minor config/document fixes were needed:

```bash
git add ruoyi-h5 ruoyi-ui docs
git commit -m "fix: align admission h5 runtime config"
```

---

## Task 5: Update Documentation And Acceptance Checklist

**Files:**
- Create: `docs/admission-h5-startup.md`
- Modify: `docs/admission-acceptance-checklist.md`

- [ ] **Step 1: Add independent H5 startup document**

Create `docs/admission-h5-startup.md`:

```markdown
# 招生平台 H5 独立前端启动说明

## 本地启动

后端：

```powershell
cd D:\赣州职专\gzzz\.worktrees\admission-platform-mvp
mvn -pl ruoyi-admin spring-boot:run
```

后台管理端：

```powershell
cd D:\赣州职专\gzzz\.worktrees\admission-platform-mvp\ruoyi-ui
npm run dev
```

H5 端：

```powershell
cd D:\赣州职专\gzzz\.worktrees\admission-platform-mvp\ruoyi-h5
npm install
npm run dev
```

## 本地访问

学生端：

```text
http://localhost:8081/#/student/register?code=GZTEST001
```

介绍人端：

```text
http://localhost:8081/#/referrer/login
```

介绍人测试账号：

```text
手机号：13870009001
推广码：GZTEST001
```

## 生产访问

H5 部署到 `/h5/` 子路径：

```text
https://域名/h5/#/student/register?code=推广码
https://域名/h5/#/referrer/login
```

后台管理端和 H5 端独立构建、独立发布。

## 构建

后台管理端：

```powershell
cd ruoyi-ui
npm run build:prod
```

H5 端：

```powershell
cd ruoyi-h5
npm run build:prod
```
```

- [ ] **Step 2: Update acceptance checklist H5 paths**

In `docs/admission-acceptance-checklist.md`, update H5 validation items to mention:

```text
学生端 H5 独立项目：ruoyi-h5
学生注册地址：/h5/#/student/register?code=推广码
介绍人登录地址：/h5/#/referrer/login
H5 构建命令：cd ruoyi-h5 && npm run build:prod
后台构建命令：cd ruoyi-ui && npm run build:prod
```

Keep existing business acceptance items unchanged.

- [ ] **Step 3: Verify docs contain the new H5 URLs**

Run:

```powershell
rg -n "/h5/#/student/register|ruoyi-h5|/h5/#/referrer/login" docs/admission-h5-startup.md docs/admission-acceptance-checklist.md
```

Expected: matches in both documents.

- [ ] **Step 4: Commit docs**

```bash
git add docs/admission-h5-startup.md docs/admission-acceptance-checklist.md
git commit -m "docs: update admission h5 startup instructions"
```

---

## Task 6: Final Integration Review

**Files:**
- Review: `ruoyi-h5/**`
- Review: `ruoyi-ui/src/router/index.js`
- Review: `ruoyi-ui/src/main.js`
- Review: `ruoyi-ui/src/permission.js`
- Review: `docs/admission-h5-startup.md`
- Review: `docs/admission-acceptance-checklist.md`

- [ ] **Step 1: Confirm no accidental test data staging**

Run:

```powershell
git status --short
```

Expected: no staged or unstaged files except intentionally untracked `sql/admission_test_data_20260524.sql` if the human has not asked to commit it.

- [ ] **Step 2: Run backend compile**

Run:

```powershell
& "C:\Program Files\Apache\maven\apache-maven-3.9.16\bin\mvn.cmd" -pl ruoyi-admin -am -DskipTests compile
```

Expected: `BUILD SUCCESS`.

- [ ] **Step 3: Run admin frontend build**

Run:

```powershell
cd ruoyi-ui
npm run build:prod
```

Expected: build completes.

- [ ] **Step 4: Run H5 frontend build**

Run:

```powershell
cd ruoyi-h5
npm run build:prod
```

Expected: build completes.

- [ ] **Step 5: Run source reference checks**

Run from repo root:

```powershell
rg -n "views/h5|api/h5|admission-h5|/h5/student|/h5/referrer|/h5/\\*\\*" ruoyi-ui/src
```

Expected: no matches.

Run:

```powershell
rg -n "/h5/#/student/register|mode: 'hash'|publicPath: process.env.NODE_ENV === 'production' \\? '/h5/'" ruoyi-h5
```

Expected: matches for promo link, hash router, and production public path.

- [ ] **Step 6: Request final code review**

Ask a code reviewer to verify:

- H5 app is independent and builds separately.
- `ruoyi-ui` no longer embeds H5.
- H5 routes and promo links match `/h5/#/...`.
- Backend API paths remain unchanged.
- No sensitive admin/H5 coupling remains.

- [ ] **Step 7: Commit final fixes if reviewer requests changes**

If changes are needed:

```bash
git add ruoyi-h5 ruoyi-ui docs
git commit -m "fix: polish independent admission h5 frontend"
```

If no changes are needed, do not create an empty commit.
