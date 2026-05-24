# 招生平台 H5 独立前端启动说明

## 项目说明

招生平台 H5 已从后台管理前端 `ruoyi-ui` 拆分为独立项目 `ruoyi-h5`。后台管理端和 H5 端独立构建、独立发布，共用后端 `/h5/**` 接口。

生产环境 H5 部署在 `/h5/` 子路径下，前端路由使用 hash 模式，访问地址形如 `/h5/#/...`。

## 本地启动

后端服务：

```powershell
cd D:\赣州职专\gzzz\.worktrees\admission-platform-mvp
mvn -pl ruoyi-admin -am -DskipTests compile
```

编译通过后，可在 IDE 中启动 `ruoyi-admin`，或在本地 Maven 仓库已安装各模块依赖的环境下执行 `mvn -pl ruoyi-admin spring-boot:run`。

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

学生注册页：

```text
http://localhost:8081/#/student/register?code=GZTEST001
```

介绍人登录页：

```text
http://localhost:8081/#/referrer/login
```

介绍人测试账号：

```text
手机号：13870009001
推广码：GZTEST001
```

## 生产访问

H5 端生产构建的 `publicPath` 为 `/h5/`，发布后访问地址为：

```text
https://域名/h5/#/student/register?code=推广码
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
