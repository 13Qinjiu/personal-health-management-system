# 个人运动健康管理系统

## 项目简介

这是一个基于Spring Boot + Vue 3 + uni-app开发的个人运动健康管理系统，提供饮食管理、运动管理、健康指标管理等功能。

## 项目结构

```
个人运动健康管理系统/
├── HealthControl.elementui/    # Web前端管理端（Vue 3 + Element Plus）
├── HealthControl.springboot/   # 后端服务（Spring Boot 3.3.1）
├── HealthControl.uniapp/       # 移动端小程序（uni-app）
├── HealthWeiXin/              # 微信小程序原生版本
├── PlantUML图表/               # 系统架构和设计文档
├── 图片/                       # 项目相关图片资源
└── 测试文档.md                 # 系统测试文档
```

## 技术栈

### 后端
- Java 17
- Spring Boot 3.3.1
- MySQL 8.0.33
- Redis
- MyBatis-Plus
- Jackson

### 前端
- Vue 3
- Element Plus
- Pinia
- Axios

### 移动端
- uni-app
- 微信小程序
- 支付宝沙盒测试环境

## 功能模块

- 用户管理：登录注册、用户信息管理
- 饮食管理：食物管理、食谱管理、饮食记录
- 运动管理：运动管理、运动记录、运动统计
- 健康管理：健康指标管理、健康记录、健康提醒
- 健康知识：文章管理、文章推荐
- 支付功能：支付宝沙盒测试环境

## 部署环境

### 云端测试环境
- 操作系统：CentOS 7
- 数据库：MySQL 8.0.33
- 缓存：Redis
- 应用服务器：Spring Boot 3.3.1（内嵌Tomcat）

### 本地测试环境
- 操作系统：Windows 10/11
- 数据库：MySQL 8.0.33
- 缓存：Redis
- 应用服务器：Spring Boot 3.3.1（内嵌Tomcat）

## 快速开始

### 后端启动
```bash
cd HealthControl.springboot
mvn spring-boot:run
```

### 前端启动
```bash
cd HealthControl.elementui
npm install
npm run dev
```

### 小程序启动
```bash
cd HealthControl.uniapp
npm install
# 使用HBuilderX运行到微信开发者工具
```

## 版本管理

本项目使用Git进行版本管理，主要分支：
- main：主分支，稳定版本
- develop：开发分支

## 联系方式

如有问题，请联系开发者。
