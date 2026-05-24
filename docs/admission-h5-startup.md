# 招生平台 H5 独立前端启动说明

## 项目说明

招生平台 H5 已从后台管理前端 `ruoyi-ui` 拆分为独立项目 `ruoyi-h5`。后台管理端和 H5 端独立构建、独立发布，共用后端 `/h5/**` 接口。

生产环境中，H5 独立项目部署到 `/h5/` 子路径；前端使用 hash 路由，生产访问路径形如 `/h5/#/...`，例如 `/h5/#/student/home`。

## 本地启动

后端服务：

```powershell
cd D:\赣州职专\gzzz\.worktrees\admission-platform-mvp
mvn -pl ruoyi-admin -am -DskipTests compile
```

编译通过后，可在 IDE 中启动 `ruoyi-admin`，或在本地 Maven 仓库已安装各模块依赖的环境下执行：

```powershell
mvn -pl ruoyi-admin spring-boot:run
```

后台管理端：

```powershell
cd D:\赣州职专\gzzz\.worktrees\admission-platform-mvp\ruoyi-ui
npm install
npm run dev
```

H5 端：

```powershell
cd D:\赣州职专\gzzz\.worktrees\admission-platform-mvp\ruoyi-h5
npm install
npm run dev
```

`ruoyi-h5` 默认启动端口为 `8081`，开发环境通过 `/dev-api` 代理访问本地后端 `http://localhost:8080`。

## 本地访问

常用本地访问地址：

```text
http://localhost:8081/#/student/home
http://localhost:8081/#/student/register?code=GZTEST001
http://localhost:8081/#/student/login
http://localhost:8081/#/student/schools
http://localhost:8081/#/student/favorites
http://localhost:8081/#/referrer/login
```

介绍人测试账号：

```text
手机号：13870009001
推广码：GZTEST001
```

本地联调如需使用固定忘记密码验证码，需要在后端配置 `admission.h5.student.dev-reset-code-enabled=true`，开启后验证码为 `123456`。该配置生产环境应保持关闭，并替换为短信验证码服务。

## 学生端测试流程

1. 打开 `http://localhost:8081/#/student/register?code=GZTEST001`，使用手机号和密码注册学生账号。
2. 打开 `http://localhost:8081/#/student/login`，使用注册手机号和密码登录。
3. 进入我的页面，编辑学生基础资料；手机号和推荐人信息不可编辑。
4. 进入 `http://localhost:8081/#/student/schools`，浏览学校列表和学校详情。
5. 在学校详情页收藏学校，再进入 `http://localhost:8081/#/student/favorites` 确认可取消收藏。
6. 在学校详情页提交报名，只需选择学校。
7. 进入我的报名页面，确认当前学生只有一个有效报名线索。

## 生产访问

H5 端生产构建的 `publicPath` 为 `/h5/`，发布后常用访问地址为：

```text
https://域名/h5/#/student/home
https://域名/h5/#/student/register?code=推广码
https://域名/h5/#/student/login
https://域名/h5/#/student/schools
https://域名/h5/#/referrer/login
```

介绍人端生成的推广链接也使用 `/h5/#/student/register?code=...` 格式。

## 构建命令

后台管理端生产构建：

```powershell
cd ruoyi-ui
npm run build:prod
```

H5 端生产构建：

```powershell
cd ruoyi-h5
npm run build:prod
```

两个前端项目需要分别构建。部署时将 `ruoyi-ui/dist` 发布到后台管理端入口，将 `ruoyi-h5/dist` 发布到站点 `/h5/` 子路径。
