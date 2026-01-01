# 个人运动健康管理系统 - Nginx 配置指南

## 项目概述
这是一个基于 Vue3 + ElementPlus 的个人运动健康管理系统，已构建完成并生成 dist 目录。

## Nginx 服务器配置

### 1. 安装 Nginx
根据您的操作系统安装 Nginx：

**Windows:**
- 下载地址：https://nginx.org/en/download.html
- 解压到指定目录

**Linux (Ubuntu/Debian):**
```bash
sudo apt update
sudo apt install nginx
```

**Linux (CentOS/RHEL):**
```bash
sudo yum install epel-release
sudo yum install nginx
```

### 2. 配置 Nginx

1. 将项目中的 `nginx.conf` 文件复制到 Nginx 的配置目录：
   - Windows: 解压目录下的 `conf` 文件夹
   - Linux: `/etc/nginx/` 或 `/usr/local/nginx/conf/`

2. 确保 `dist` 目录位于 Nginx 配置中指定的路径

### 3. 启动 Nginx

**Windows:**
```cmd
cd nginx目录
start nginx
```

**Linux:**
```bash
sudo systemctl start nginx
# 或
sudo service nginx start
```

### 4. 验证配置

```bash
# 检查配置语法
nginx -t

# 重新加载配置（修改配置后）
nginx -s reload
```

### 5. 访问应用
打开浏览器访问：http://localhost

## 配置说明

- 监听端口：80
- 根目录：dist（Vue构建产物）
- 支持 Vue Router 的 history 模式
- 启用 gzip 压缩优化性能
- 静态资源设置长期缓存

## 注意事项

1. 确保 dist 目录存在且包含构建后的文件
2. 如果端口80被占用，可以修改 nginx.conf 中的 listen 端口
3. 如果需要连接后端API，请取消注释并配置 API 代理部分
4. 生产环境建议配置 HTTPS 和域名

