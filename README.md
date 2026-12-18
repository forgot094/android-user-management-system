# Android 账号管理系统（User Management System）

一个基于 **Kotlin + Jetpack Compose** 的安卓账号管理应用，后端采用 **Node.js + Express + MySQL 8**。支持用户注册、登录、按角色分流页面，管理员可查看账号列表、新增账号、删除账号（含二次确认）、修改密码；账号数据持久化存储在 MySQL，重启 App 后数据仍然保留。

## 技术栈

| 层 | 技术 / 依赖 |
|---|---|
| 前端 UI | Kotlin、Jetpack Compose、Material3 |
| 网络层 | Retrofit 2、Gson、Kotlin Coroutines |
| 后端 | Node.js、Express 5、mysql2、dotenv |
| 数据库 | MySQL 8.0 |

### 主要依赖版本

**安卓端（`app/build.gradle.kts`、`gradle/libs.versions.toml`）**

| 依赖 | 版本 |
|---|---|
| Compose BOM | 2026.02.01 |
| Material3 | 随 Compose BOM |
| activity-compose | 1.8.0 |
| lifecycle-runtime-ktx | 2.6.1 |
| Retrofit | 2.11.0 |
| converter-gson | 2.11.0 |
| kotlinx-coroutines-android | 1.8.1 |

**后端（`server/package.json`）**

| 依赖 | 版本 |
|---|---|
| express | 5.3.0 |
| mysql2 | 3.26.6 |
| dotenv | 16.4.x |

## 功能

- 用户注册、登录，前后端双重校验
- 按角色分流：`admin` 进入管理后台，普通用户进入首页
- 管理员后台：账号分组列表、新增账号、删除账号（二次确认）、修改密码
- 登录失败区分「账号不存在」与「密码错误」
- 账号唯一性校验、最后一个管理员保护

## 界面预览

| 登录页 | 注册页 |
| --- | --- |
| ![登录页](docs/screenshots/login.png) | ![注册页](docs/screenshots/register.png) |

| 管理后台（管理员） | 用户首页（普通用户） |
| --- | --- |
| ![管理后台](docs/screenshots/admin.png) | ![用户首页](docs/screenshots/home.png) |

## 项目结构

```
android-user-management-system/
├── app/src/main/java/com/example/myfirstapp/
│   ├── MainActivity.kt        主界面，持有页面状态与当前账号
│   ├── LoginScreen.kt          登录页
│   ├── RegisterScreen.kt       注册页
│   ├── HomeScreen.kt           普通用户首页
│   ├── AdminScreen.kt          管理后台（列表、新增、删除、改密码）
│   ├── User.kt                  用户数据类
│   ├── ApiService.kt            接口声明与响应数据类
│   ├── Network.kt               Retrofit 实例（基址配置）
│   ├── Validation.kt            账号与密码校验规则
│   └── ui/theme/                Compose 主题（颜色、样式、字体）
├── app/src/main/AndroidManifest.xml
├── server/
│   ├── index.js                后端服务与全部接口
│   ├── package.json
│   ├── .env.example            数据库连接变量模板
│   └── 启动服务.bat             双击启动后端服务
└── gradle/libs.versions.toml   依赖版本统一声明
```

## 运行步骤

### 1. 准备数据库

数据库名 `android_kaohe`，端口 3306，字符集 `utf8mb4`。建库建表语句：

```sql
CREATE DATABASE IF NOT EXISTS android_kaohe DEFAULT CHARACTER SET utf8mb4;

USE android_kaohe;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    account VARCHAR(32) UNIQUE NOT NULL,
    password VARCHAR(64) NOT NULL,
    role VARCHAR(16) DEFAULT 'user',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

首次运行前，在 `users` 表中预置一个管理员账号（密码自行设置，不要写进仓库）。

### 2. 启动后端

```bash
cd server
npm install
```

复制 `server/.env.example` 为 `server/.env`，填入本地数据库连接信息：

```
DB_HOST=127.0.0.1
DB_PORT=3306
DB_USER=root
DB_PASSWORD=your_password
DB_NAME=android_kaohe
```

启动服务：

```bash
node index.js
```

也可以双击 `server/启动服务.bat`。启动成功后控制台输出 `服务已启动`，服务地址 `http://localhost:3000`。

验证服务是否正常：

```bash
curl http://127.0.0.1:3000/users
```

返回账号数组即表示数据库连通、接口可用。

### 3. 编译运行安卓端

1. 用 Android Studio 打开项目根目录，等待 Gradle 同步完成；
2. 首次打开需自行配置 `local.properties` 中的 SDK 路径（该文件未纳入版本库）；
3. 启动模拟器（API 24 及以上）或连接开启 USB 调试的真机；
4. 点击运行按钮，安装并启动 App。

> **注意**：`Network.kt` 中的 `BASE_URL` 为 `http://10.0.2.2:3000/`。`10.0.2.2` 是模拟器访问宿主机服务的固定地址；若改用真机调试，需改成电脑的局域网 IP，并保证手机与电脑在同一网络。

## 接口清单

服务基址：`http://<主机>:3000`，请求与响应均为 JSON。

| 方法 | 路径 | 请求体 | 成功响应 | 说明 |
|---|---|---|---|---|
| GET | `/users` | 无 | `[{id, account, role}]` | 查询全部账号（不返回密码） |
| POST | `/register` | `{account, password}` | `{success, message}` | 用户自助注册，角色固定为 user |
| POST | `/users` | `{account, password, role}` | `{success, message}` | 管理员新增账号，可指定 role |
| POST | `/login` | `{account, password}` | `{success, account, role}` | 登录，区分账号不存在与密码错误 |
| PUT | `/users/{id}/password` | `{password}` | `{success, message}` | 修改指定账号密码 |
| DELETE | `/users/{id}` | 无 | `{success, message}` | 删除指定账号，含管理员数量保护 |

失败响应统一为 `{success: false, message: "错误原因"}`。

## 已知局限

- 密码为明文存储，真实项目应改为哈希（如 bcrypt）并加盐；演示环境为便于核对做了简化。
- 未做登录态鉴权，接口仅凭账号密码访问。
- 未做分页与搜索，账号数量多时列表会变长。
- 未接入自动化测试，测试以手工用例覆盖。

## 作者

forgot094 · 独立完成全部开发。
