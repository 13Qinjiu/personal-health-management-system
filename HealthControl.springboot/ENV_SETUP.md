# 环境变量配置说明

本项目已配置为使用环境变量来管理敏感信息。**推荐使用 `application-env.yml` 文件方式**（最简单，无需额外依赖）。

## 推荐方式：使用 application-env.yml 文件 ⭐

Spring Boot 原生支持通过 `application-env.yml` 文件来管理环境配置。

### 使用步骤

1. **复制示例文件**：
   ```bash
   # 复制 application-env.example.yml 为 application-env.yml
   cp src/main/resources/application-env.example.yml src/main/resources/application-env.yml
   ```

2. **编辑 `application-env.yml` 文件**，填入实际的配置值：
   ```yaml
   spring:
     mail:
       password: 你的邮箱密码
     datasource:
       password: 你的数据库密码
   os:
     code: 你的授权码
   ```

3. **启动应用**，`application-env.yml` 文件会自动加载（已在 `application.yml` 中配置导入）。

### 配置文件说明

- **`application.yml`**: 主配置文件，包含所有配置项和环境变量占位符
- **`application-env.yml`**: 环境配置文件，包含实际的敏感信息值
- **`application-env.example.yml`**: 示例文件，可提交到代码仓库

### 配置优先级（从高到低）

1. **系统环境变量** - 优先级最高
2. **`application-env.yml`** - 覆盖 `application.yml` 中的默认值
3. **`application.yml`** - 默认配置文件

### 注意事项

- `application-env.yml` 文件包含敏感信息，**不要提交到代码仓库**
- 如果 `application-env.yml` 文件不存在，应用会使用 `application.yml` 中的默认值
- 可以同时使用环境变量和 `application-env.yml`，环境变量优先级更高
- 文件位置：`src/main/resources/application-env.yml`

---

## 其他方式

## 方法一：设置系统环境变量（推荐）

### Windows 系统

#### 临时设置（当前命令行窗口有效）
```cmd
set SERVER_PORT=7245
set MAIL_USERNAME=your-email@qq.com
set MAIL_PASSWORD=your-password
set DB_USERNAME=root
set DB_PASSWORD=your-db-password
set OS_CODE=your-code
```

#### 永久设置（通过系统设置）
1. 右键点击"此电脑" → "属性"
2. 点击"高级系统设置"
3. 点击"环境变量"
4. 在"用户变量"或"系统变量"中点击"新建"
5. 添加以下变量：
   - `SERVER_PORT`: 服务器端口（默认：7245）
   - `SERVER_IP`: 服务器地址（默认：http://localhost:7245）
   - `MAIL_USERNAME`: 邮箱用户名
   - `MAIL_PASSWORD`: 邮箱密码
   - `MAIL_HOST`: 邮箱服务器（默认：smtp.qq.com）
   - `DB_USERNAME`: 数据库用户名（默认：root）
   - `DB_PASSWORD`: 数据库密码
   - `DB_URL`: 数据库连接地址
   - `OS_CODE`: 系统授权码

### Linux/Mac 系统

#### 临时设置（当前终端窗口有效）
```bash
export SERVER_PORT=7245
export MAIL_USERNAME=your-email@qq.com
export MAIL_PASSWORD=your-password
export DB_USERNAME=root
export DB_PASSWORD=your-db-password
export OS_CODE=your-code
```

#### 永久设置
编辑 `~/.bashrc` 或 `~/.zshrc` 文件，添加：
```bash
export SERVER_PORT=7245
export MAIL_USERNAME=your-email@qq.com
export MAIL_PASSWORD=your-password
export DB_USERNAME=root
export DB_PASSWORD=your-db-password
export OS_CODE=your-code
```

然后执行：`source ~/.bashrc` 或 `source ~/.zshrc`

## 方法二：使用 IDE 运行配置

### IntelliJ IDEA
1. 打开 "Run" → "Edit Configurations"
2. 选择你的 Spring Boot 运行配置
3. 在 "Environment variables" 中添加变量，格式：`KEY1=value1;KEY2=value2`

### Eclipse
1. 右键项目 → "Run As" → "Run Configurations"
2. 选择你的配置 → "Environment" 标签
3. 添加环境变量

### VS Code
在 `.vscode/launch.json` 中配置：
```json
{
  "type": "java",
  "request": "launch",
  "mainClass": "com.example.web.WebApplication",
  "env": {
    "SERVER_PORT": "7245",
    "MAIL_USERNAME": "your-email@qq.com",
    "MAIL_PASSWORD": "your-password",
    "DB_USERNAME": "root",
    "DB_PASSWORD": "your-db-password",
    "OS_CODE": "your-code"
  }
}
```

## 方法三：使用 .env 文件（需要额外插件支持）

如果需要使用 `.env` 文件，需要引入 `spring-dotenv` 依赖。

## 环境变量列表

| 变量名 | 说明 | 默认值 | 是否必填 |
|--------|------|--------|----------|
| SERVER_IP | 服务器地址 | http://localhost:7245 | 否 |
| SERVER_PORT | 服务器端口 | 7245 | 否 |
| MAIL_USERNAME | 邮箱用户名 | 3186181452@qq.com | 是 |
| MAIL_PASSWORD | 邮箱密码 | - | 是 |
| MAIL_HOST | 邮箱服务器 | smtp.qq.com | 否 |
| DB_USERNAME | 数据库用户名 | root | 是 |
| DB_PASSWORD | 数据库密码 | - | 是 |
| DB_URL | 数据库连接地址 | jdbc:mysql://localhost:3306/healthymanagement... | 是 |
| UPLOAD_MAX_REQUEST_SIZE | 最大请求大小 | 10000MB | 否 |
| UPLOAD_MAX_FILE_SIZE | 最大文件大小 | 10024MB | 否 |
| OS_CODE | 系统授权码 | - | 是 |

## 注意事项

1. **安全性**：请勿将包含敏感信息的 `.env` 文件提交到代码仓库
2. **默认值**：如果环境变量未设置，系统会使用配置文件中的默认值
3. **必需变量**：数据库密码、邮箱密码等敏感信息必须设置，否则应用可能无法正常启动
4. **重启应用**：修改环境变量后需要重启 Spring Boot 应用才能生效

