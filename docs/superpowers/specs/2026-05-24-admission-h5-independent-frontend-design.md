# 招生平台 H5 独立前端拆分设计

## 背景

当前招生平台 MVP 的学生端和介绍人端 H5 页面位于 `ruoyi-ui` 内：

- H5 页面：`ruoyi-ui/src/views/h5/admission/**`
- H5 API：`ruoyi-ui/src/api/h5/admission.js`
- H5 样式：`ruoyi-ui/src/assets/styles/admission-h5.scss`
- H5 路由：`ruoyi-ui/src/router/index.js`
- H5 白名单：`ruoyi-ui/src/permission.js`

这种实现适合 MVP 快速验证，但后台管理端和 H5 端会共用依赖、构建产物、发布节奏和路由体系。后续后台管理功能更新时，可能迫使 H5 一起构建发布；H5 活动或视觉迭代时，也会影响后台管理端发布风险。

## 目标

在同一个 Git 仓库中新增独立 H5 前端项目 `ruoyi-h5`，让后台管理端和 H5 端实现独立开发、独立构建、独立部署。

保留当前 H5 业务能力：

- 学生端：二维码注册、学校列表、推荐排序、学校详情、选校报名、成功页。
- 介绍人端：手机号加推广码登录、数据看板、推广链接、学生列表。

保留当前后端接口：

- `/h5/admission/**`
- `/h5/referrer/**`
- `/admission/**`

## 非目标

本次拆分不做以下事情：

- 不升级 Vue3。
- 不引入 Vant 或新的移动端 UI 框架。
- 不重写 H5 视觉设计。
- 不改变后端业务接口路径。
- 不实现新的认证体系、小程序、学校端或在线结算。

## 技术选型

H5 独立项目继续使用：

- Vue 2
- Vue Router 3
- Vue CLI 4
- Element UI 2
- Axios
- Sass

选择该方案的原因：

- 可以低风险迁移现有 H5 页面和样式。
- 避免把“前端拆分”和“技术栈升级”叠在同一次变更中。
- 与当前 RuoYi-Vue 依赖生态兼容，便于团队快速接手。

## 项目结构

新增：

```text
ruoyi-h5/
  package.json
  vue.config.js
  babel.config.js
  public/
    index.html
  src/
    main.js
    App.vue
    router/
      index.js
    api/
      admission.js
    utils/
      request.js
    assets/
      styles/
        admission-h5.scss
    views/
      student/
        register.vue
        schools.vue
        schoolDetail.vue
        success.vue
      referrer/
        login.vue
        dashboard.vue
        promo.vue
        students.vue
```

后台 `ruoyi-ui` 清理 H5 相关内容：

- 删除 `src/views/h5/**`
- 删除 `src/api/h5/**`
- 删除 `src/assets/styles/admission-h5.scss`
- 移除 `src/main.js` 中的 H5 样式引入
- 移除 `src/router/index.js` 中的 H5 路由
- 移除 `src/permission.js` 中的 `/h5/**` 白名单

后台管理端仍然保留招生管理页面：

- `src/views/admission/**`
- `src/api/admission/**`

## 路由设计

H5 独立项目使用 hash 路由，降低部署复杂度和刷新 404 风险。

访问路径：

```text
/h5/#/student/register?code=GZTEST001
/h5/#/student/schools
/h5/#/student/school/9001
/h5/#/student/success
/h5/#/referrer/login
/h5/#/referrer/dashboard
/h5/#/referrer/promo
/h5/#/referrer/students
```

推广链接生成规则调整为：

```text
${origin}/h5/#/student/register?code=${promoCode}
```

## 接口与请求设计

H5 项目新增独立 `request.js`：

- `baseURL` 使用环境变量 `VUE_APP_BASE_API`。
- 开发环境默认代理到 `http://localhost:8080`。
- 保留 RuoYi 后端返回格式处理：`code === 200` 视为成功。
- 使用 Element UI 的 `Message` 做错误提示。
- H5 请求不依赖后台登录 token。

H5 API 文件保留当前方法：

- `registerStudent`
- `listH5Schools`
- `getH5School`
- `recommendSchools`
- `applySchool`
- `loginReferrer`
- `getReferrerStats`
- `listReferrerStudents`

## 部署设计

生产环境推荐同域名不同路径：

```text
/          -> ruoyi-ui/dist
/h5/       -> ruoyi-h5/dist
/prod-api/ -> ruoyi-admin:8080
```

`ruoyi-h5/vue.config.js`：

```js
publicPath: process.env.NODE_ENV === 'production' ? '/h5/' : '/'
```

H5 使用 hash 路由，因此 Nginx 只需要将 `/h5/` 指向 `ruoyi-h5/dist`，不需要为每个 H5 路由配置 history fallback。

## 开发命令

后台管理端：

```powershell
cd ruoyi-ui
npm run dev
```

H5 端：

```powershell
cd ruoyi-h5
npm install
npm run dev
```

后端：

```powershell
mvn -pl ruoyi-admin spring-boot:run
```

## 迁移步骤

1. 新建 `ruoyi-h5` 项目骨架。
2. 迁移 H5 API、样式、页面和路由。
3. 创建 H5 独立请求工具和环境变量。
4. 调整推广链接为 `/h5/#/student/register?code=...`。
5. 从 `ruoyi-ui` 删除 H5 页面、路由、API、样式引入和白名单。
6. 分别验证 `ruoyi-ui` 与 `ruoyi-h5` 构建。
7. 更新验收清单和启动说明。

## 验收标准

- `ruoyi-ui` 不再包含 H5 页面、H5 API、H5 路由和 H5 样式引入。
- `ruoyi-ui` 后台招生管理页面可正常构建。
- `ruoyi-h5` 可独立启动并访问学生端和介绍人端页面。
- `ruoyi-h5` 可独立构建生成 `dist`。
- 学生端二维码注册、学校列表、学校详情、报名流程可用。
- 介绍人端手机号加推广码登录、看板、推广链接、学生列表可用。
- 推广链接使用 `/h5/#/student/register?code=推广码`。
- 后端接口路径保持不变。

## 风险与处理

- Node 版本偏新可能触发 Vue CLI 4 依赖 warning。当前项目已在 Node 24 下完成过后台前端构建，但建议后续固定 Node 16 或 18 作为团队开发版本。
- Element UI 并非移动端框架，但本次重点是发布解耦，不在同一轮做 UI 框架迁移。
- `ruoyi-ui` 清理 H5 白名单后，后台登录权限逻辑会更纯粹；H5 匿名访问由独立项目直接承担。

