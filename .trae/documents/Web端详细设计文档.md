# Web端管理系统详细设计文档

## 文档信息

| 项目 | 内容 |
|------|------|
| 文档名称 | Web端管理系统详细设计文档 |
| 版本 | v2.0 |
| 编写日期 | 2024年 |
| 项目名称 | 个人运动健康管理系统 |
| 前端框架 | Vue 3.5.13 + Element Plus 2.5.1 |
| 后端框架 | Spring Boot 3.3.1 + MyBatis Plus 3.5.7 |

---

## 一、系统架构设计

### 1.1 整体架构

系统采用前后端分离架构，具体如下：

```
┌──────────────────────────────────────────────────┐
│                   Web管理端                          │
│            (Vue 3 + Element Plus)                    │
└──────────────────────────────────────────────────┘
                          │
                          │ HTTP/HTTPS
                          │
┌──────────────────────────────────────────────────┐
│                 后端服务层                           │
│            (Spring Boot 3.3.1)                       │
│  ┌──────────┬──────────┬──────────┬──────────┐      │
│  │Controller│ Service  │  Mapper  │  Entity  │      │
│  └──────────┴──────────┴──────────┴──────────┘      │
└──────────────────────────────────────────────────┘
                          │
                          │ JDBC
                          │
┌──────────────────────────────────────────────────┐
│              MySQL 8.0 数据库                          │
│          (healthymanagement)                             │
└──────────────────────────────────────────────────┘
```

### 1.2 技术栈

#### 1.2.1 前端技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue | 3.5.13 | 前端框架 |
| Element Plus | 2.5.1 | UI组件库 |
| Vite | 5.0.0 | 构建工具 |
| Pinia | 2.1.7 | 状态管理 |
| Vue Router | 4.2.5 | 路由管理 |
| Axios | 1.6.2 | HTTP客户端 |
| ECharts | 5.5.1 | 图表库 |
| AI Editor | 1.3.3 | 富文本编辑器 |
| Sass | 1.77.5 | CSS预处理器 |

#### 1.2.2 后端技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 3.3.1 | 应用框架 |
| MyBatis Plus | 3.5.7 | ORM框架 |
| MySQL | 8.0.33 | 数据库 |
| Lombok | - | 简化代码 |
| Java JWT | 3.19.2 | Token认证 |
| Apache POI | 4.1.0 | Excel操作 |
| HttpClient | 4.5.3 | HTTP请求 |
| Spring Mail | - | 邮件发送 |
| Fastjson2 | 2.0.43 | JSON处理 |
| HanLP | portable-1.8.4 | 中文分词 |
| Alipay SDK | 2.2.3 | 支付宝支付 |

### 1.3 项目结构

#### 1.3.1 前端项目结构

```
HealthControl.elementui/
├── public/                      # 静态资源
├── src/
│   ├── api/                    # API接口封装
│   │   └── http.js            # HTTP请求封装
│   ├── assets/                 # 静态资源
│   │   ├── logo.png
│   │   └── 默认头像.png
│   ├── components/             # 公共组件
│   │   ├── Form/              # 表单组件
│   │   │   ├── AIRichText.vue
│   │   │   ├── InputTag.vue
│   │   │   ├── LabelSelect.vue
│   │   │   ├── LogLatSelectToast.vue
│   │   │   ├── SingleSelect.vue
│   │   │   ├── UploadFiles.vue
│   │   │   ├── UploadImages.vue
│   │   │   └── UploadVideo.vue
│   │   ├── Pagination/        # 分页组件
│   │   │   └── PaginationBox.vue
│   │   ├── Select/            # 选择组件
│   │   │   └── LogLatSelectToast.vue
│   │   ├── Tables/            # 表格组件
│   │   │   ├── AudioButton.vue
│   │   │   ├── columnTypes.js
│   │   │   ├── ExportButton.vue
│   │   │   ├── FilesLinkButton.vue
│   │   │   ├── PaginationTable.vue
│   │   │   ├── RichButton.vue
│   │   │   └── VideoButton.vue
│   │   └── Verifyingcode/  # 验证码组件
│   │       └── ImageCode.vue
│   ├── router/                 # 路由配置
│   │   └── index.js           # 路由定义
│   ├── store/                  # 状态管理
│   │   └── index.js           # Pinia store
│   ├── styles/                 # 全局样式
│   │   ├── element/           # Element Plus样式
│   │   │   └── index.scss
│   │   └── index.scss        # 全局样式
│   ├── utils/                  # 工具函数
│   │   ├── axios.js           # Axios配置
│   │   └── comm.js            # 公共函数
│   ├── views/                  # 页面组件
│   │   ├── Admin/             # 管理端页面
│   │   │   ├── Layout/        # 布局组件
│   │   │   │   └── Index.vue # 主布局
│   │   │   ├── CollectRecordList.vue      # 收藏记录
│   │   │   ├── DietRecordList.vue         # 饮食记录
│   │   │   ├── FoodList.vue              # 食物管理
│   │   │   ├── FoodTypeList.vue          # 食物分类
│   │   │   ├── FoodUnitList.vue          # 食物单位
│   │   │   ├── HealthArticleList.vue      # 健康知识
│   │   │   ├── HealthArticleTypeList.vue  # 知识分类
│   │   │   ├── HealthIndicatorList.vue    # 健康指标
│   │   │   ├── HealthIndicatorRecordList.vue # 指标记录
│   │   │   ├── HealthIndicatorTypeList.vue # 指标分类
│   │   │   ├── HealthNoticeList.vue      # 健康提醒
│   │   │   ├── Home.vue                  # 控制台首页
│   │   │   ├── LikeRecordList.vue        # 点赞记录
│   │   │   ├── PasswordEdit.vue          # 修改密码
│   │   │   ├── PaymentList.vue           # 支付订单
│   │   │   ├── RecipeList.vue            # 食谱管理
│   │   │   ├── SportList.vue             # 运动参考
│   │   │   ├── SportRecordList.vue       # 运动记录
│   │   │   ├── SportUnitList.vue         # 运动单位
│   │   │   ├── UserList.vue              # 用户列表
│   │   │   └── UserPerson.vue            # 个人信息
│   │   └── Front/             # 前台页面
│   │       ├── Layout/        # 前台布局
│   │       ├── Home.vue       # 前台首页
│   │       ├── PasswordEdit.vue
│   │       └── UserInfoEdit.vue
│   ├── App.vue                 # 根组件
│   └── main.js                 # 入口文件
├── .env                        # 环境变量
├── env.config.js               # 环境配置
├── index.html                  # HTML模板
├── nginx.conf                  # Nginx配置
├── package.json                # 项目配置
└── vite.config.js              # Vite配置
```

#### 1.3.2 后端项目结构

```
HealthControl.springboot/
├── src/main/java/com/example/web/
│   ├── controller/             # 控制器层
│   │   ├── AppUserController.java
│   │   ├── AiAnalyseController.java
│   │   ├── CollectRecordController.java
│   │   ├── DataAnalysisController.java
│   │   ├── DietRecordController.java
│   │   ├── FileController.java
│   │   ├── FoodController.java
│   │   ├── FoodTypeController.java
│   │   ├── FoodUnitController.java
│   │   ├── HealthArticleController.java
│   │   ├── HealthArticleTypeController.java
│   │   ├── HealthIndicatorController.java
│   │   ├── HealthIndicatorRecordController.java
│   │   ├── HealthIndicatorTypeController.java
│   │   ├── HealthNoticeController.java
│   │   ├── LikeRecordController.java
│   │   ├── MessageNoticeController.java
│   │   ├── PaymentController.java
│   │   ├── RecipeController.java
│   │   ├── SelectController.java
│   │   ├── SportController.java
│   │   ├── SportRecordController.java
│   │   └── SportUnitController.java
│   ├── service/                # 服务层
│   │   ├── IAppUserService.java
│   │   ├── IAiAnalyseService.java
│   │   ├── ICollectRecordService.java
│   │   ├── IDataAnalysisService.java
│   │   ├── IDietRecordService.java
│   │   ├── IFileService.java
│   │   ├── IFoodService.java
│   │   ├── IFoodTypeService.java
│   │   ├── IFoodUnitService.java
│   │   ├── IHealthArticleService.java
│   │   ├── IHealthArticleTypeService.java
│   │   ├── IHealthIndicatorService.java
│   │   ├── IHealthIndicatorRecordService.java
│   │   ├── IHealthIndicatorTypeService.java
│   │   ├── IHealthNoticeService.java
│   │   ├── ILikeRecordService.java
│   │   ├── IMessageNoticeService.java
│   │   ├── IPaymentService.java
│   │   ├── IRecipeService.java
│   │   ├── ISelectService.java
│   │   ├── ISportService.java
│   │   ├── ISportRecordService.java
│   │   └── ISportUnitService.java
│   ├── entity/                 # 实体类
│   │   ├── AppUser.java
│   │   ├── CollectRecord.java
│   │   ├── DietRecord.java
│   │   ├── Food.java
│   │   ├── FoodType.java
│   │   ├── FoodUnit.java
│   │   ├── HealthArticle.java
│   │   ├── HealthArticleType.java
│   │   ├── HealthIndicator.java
│   │   ├── HealthIndicatorRecord.java
│   │   ├── HealthIndicatorType.java
│   │   ├── HealthNotice.java
│   │   ├── LikeRecord.java
│   │   ├── MessageNotice.java
│   │   ├── Payment.java
│   │   ├── Recipe.java
│   │   ├── Sport.java
│   │   ├── SportRecord.java
│   │   └── SportUnit.java
│   ├── mapper/                 # 数据访问层
│   │   ├── AppUserMapper.java
│   │   ├── CollectRecordMapper.java
│   │   ├── DietRecordMapper.java
│   │   ├── FoodMapper.java
│   │   ├── FoodTypeMapper.java
│   │   ├── FoodUnitMapper.java
│   │   ├── HealthArticleMapper.java
│   │   ├── HealthArticleTypeMapper.java
│   │   ├── HealthIndicatorMapper.java
│   │   ├── HealthIndicatorRecordMapper.java
│   │   ├── HealthIndicatorTypeMapper.java
│   │   ├── HealthNoticeMapper.java
│   │   ├── LikeRecordMapper.java
│   │   ├── MessageNoticeMapper.java
│   │   ├── PaymentMapper.java
│   │   ├── RecipeMapper.java
│   │   ├── SportMapper.java
│   │   ├── SportRecordMapper.java
│   │   └── SportUnitMapper.java
│   ├── dto/                    # 数据传输对象
│   ├── config/                 # 配置类
│   ├── common/                 # 公共类
│   │   ├── Result.java          # 统一响应结果
│   │   ├── PageParam.java        # 分页参数
│   │   └── PageResult.java       # 分页结果
│   ├── utils/                  # 工具类
│   └── Application.java          # 启动类
├── src/main/resources/
│   ├── mapper/                 # MyBatis映射文件
│   ├── application.yml          # 应用配置
│   └── application-dev.yml     # 开发环境配置
└── pom.xml                    # Maven配置
```

---

## 二、数据库设计

### 2.1 数据库ER图

```
┌─────────────┐         ┌──────────────┐         ┌──────────────┐
│  AppUser    │         │  Food        │         │  Sport        │
│  (用户表)   │         │  (食物表)     │         │  (运动表)      │
└──────┬──────┘         └──────┬───────┘         └──────┬───────┘
       │                       │                         │
       │                       │                         │
       │                       │                         │
       │                       │                         │
       │                       │                         │
       │                       │                         │
       ▼                       ▼                         ▼
┌─────────────────────────────────────────────────────────────────┐
│              DietRecord (饮食记录表)                          │
└─────────────────────────────────────────────────────────────────┘

┌─────────────┐         ┌──────────────┐         ┌──────────────┐
│  AppUser    │         │ HealthIndicator│         │ HealthArticle │
│  (用户表)   │         │  (健康指标表)  │         │  (健康知识表)  │
└──────┬──────┘         └──────┬───────┘         └──────┬───────┘
       │                       │                         │
       │                       │                         │
       │                       │                         │
       │                       │                         │
       │                       │                         │
       │                       │                         │
       ▼                       ▼                         ▼
┌─────────────────────────────────────────────────────────────────┐
│        HealthIndicatorRecord (健康指标记录表)                  │
└─────────────────────────────────────────────────────────────────┘

┌─────────────┐         ┌──────────────┐         ┌──────────────┐
│  AppUser    │         │  Food        │         │ HealthArticle │
│  (用户表)   │         │  (食物表)     │         │  (健康知识表)  │
└──────┬──────┘         └──────┬───────┘         └──────┬───────┘
       │                       │                         │
       │                       │                         │
       │                       │                         │
       │                       │                         │
       │                       │                         │
       │                       │                         │
       ▼                       ▼                         ▼
┌─────────────────────────────────────────────────────────────────┐
│              CollectRecord (收藏记录表)                        │
└─────────────────────────────────────────────────────────────────┘

┌─────────────┐         ┌──────────────┐         ┌──────────────┐
│  AppUser    │         │  Food        │         │ HealthArticle │
│  (用户表)   │         │  (食物表)     │         │  (健康知识表)  │
└──────┬──────┘         └──────┬───────┘         └──────┬───────┘
       │                       │                         │
       │                       │                         │
       │                       │                         │
       │                       │                         │
       │                       │                         │
       │                       │                         │
       ▼                       ▼                         ▼
┌─────────────────────────────────────────────────────────────────┐
│               LikeRecord (点赞记录表)                         │
└─────────────────────────────────────────────────────────────────┘

┌─────────────┐         ┌──────────────┐         ┌──────────────┐
│  AppUser    │         │ HealthIndicator│         │  Recipe       │
│  (用户表)   │         │  (健康指标表)  │         │  (食谱表)      │
└──────┬──────┘         └──────┬───────┘         └──────┬───────┘
       │                       │                         │
       │                       │                         │
       │                       │                         │
       │                       │                         │
       │                       │                         │
       │                       │                         │
       ▼                       ▼                         ▼
┌─────────────────────────────────────────────────────────────────┐
│              HealthNotice (健康提醒表)                          │
└─────────────────────────────────────────────────────────────────┘

┌─────────────┐         ┌──────────────┐
│  AppUser    │         │  Recipe       │
│  (用户表)   │         │  (食谱表)      │
└──────┬──────┘         └──────┬───────┘
       │                       │
       │                       │
       │                       │
       │                       │
       │                       │
       │                       │
       ▼                       ▼
┌─────────────────────────────────────────────────────────────────┐
│                Payment (支付订单表)                            │
└─────────────────────────────────────────────────────────────────┘
```

### 2.2 数据表设计

#### 2.2.1 用户表 (app_user)

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|--------|--------|--------|------|
| Id | varchar | 50 | 否 | | 主键 |
| UserName | varchar | 50 | 否 | | 用户名 |
| Password | varchar | 200 | 否 | | 密码 |
| RoleType | int | 11 | 否 | 0 | 角色类型：0-普通用户，1-管理员 |
| Email | varchar | 100 | 是 | | 邮箱 |
| PhoneNumber | varchar | 20 | 是 | | 手机号 |
| Name | varchar | 50 | 否 | | 姓名 |
| Birth | datetime | - | 是 | | 出生日期 |
| ImageUrls | varchar | 500 | 是 | | 头像URL |
| Gender | int | 11 | 否 | 0 | 性别：0-女，1-男 |
| OpenId | varchar | 100 | 是 | | 微信OpenId |
| CreationTime | datetime | - | 否 | CURRENT_TIMESTAMP | 创建时间 |
| LastModifyTime | datetime | - | 否 | CURRENT_TIMESTAMP | 最后修改时间 |

#### 2.2.2 食物表 (food)

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|--------|--------|--------|------|
| Id | varchar | 50 | 否 | | 主键 |
| Name | varchar | 100 | 否 | | 食物名称 |
| FoodTypeId | varchar | 50 | 是 | | 食物类型ID |
| Cover | varchar | 500 | 是 | | 封面图片 |
| Calories | decimal | 10,2 | 否 | 0 | 热量（千卡） |
| Protein | decimal | 10,2 | 否 | 0 | 蛋白质（克） |
| Carbohydrates | decimal | 10,2 | 否 | 0 | 碳水化合物（克） |
| Fat | decimal | 10,2 | 否 | 0 | 脂肪（克） |
| Content | text | - | 是 | | 食物说明 |
| CreationTime | datetime | - | 否 | CURRENT_TIMESTAMP | 创建时间 |
| LastModifyTime | datetime | - | 否 | CURRENT_TIMESTAMP | 最后修改时间 |

#### 2.2.3 食物类型表 (food_type)

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|--------|--------|--------|------|
| Id | varchar | 50 | 否 | | 主键 |
| Name | varchar | 50 | 否 | | 类型名称 |
| Sort | int | 11 | 否 | 0 | 排序号 |
| CreationTime | datetime | - | 否 | CURRENT_TIMESTAMP | 创建时间 |
| LastModifyTime | datetime | - | 否 | CURRENT_TIMESTAMP | 最后修改时间 |

#### 2.2.4 食物单位表 (food_unit)

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|--------|--------|--------|------|
| Id | varchar | 50 | 否 | | 主键 |
| Name | varchar | 50 | 否 | | 单位名称 |
| Sort | int | 11 | 否 | 0 | 排序号 |
| CreationTime | datetime | - | 否 | CURRENT_TIMESTAMP | 创建时间 |
| LastModifyTime | datetime | - | 否 | CURRENT_TIMESTAMP | 最后修改时间 |

#### 2.2.5 饮食记录表 (diet_record)

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|--------|--------|--------|------|
| Id | varchar | 50 | 否 | | 主键 |
| FoodId | varchar | 50 | 否 | | 食物ID |
| FoodUnitId | varchar | 50 | 否 | | 食物单位ID |
| RecordUserId | varchar | 50 | 否 | | 记录用户ID |
| RecordValue | decimal | 10,2 | 否 | 0 | 记录值 |
| RecordTime | datetime | - | 否 | | 记录时间 |
| DateType | varchar | 50 | 是 | | 用餐时段 |
| CreationTime | datetime | - | 否 | CURRENT_TIMESTAMP | 创建时间 |
| LastModifyTime | datetime | - | 否 | CURRENT_TIMESTAMP | 最后修改时间 |

#### 2.2.6 运动表 (sport)

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|--------|--------|--------|------|
| Id | varchar | 50 | 否 | | 主键 |
| Name | varchar | 100 | 否 | | 运动名称 |
| Cover | varchar | 500 | 是 | | 封面图片 |
| CaloriesPerUnit | decimal | 10,2 | 否 | 0 | 单位热量消耗 |
| Description | text | - | 是 | | 运动描述 |
| CreationTime | datetime | - | 否 | CURRENT_TIMESTAMP | 创建时间 |
| LastModifyTime | datetime | - | 否 | CURRENT_TIMESTAMP | 最后修改时间 |

#### 2.2.7 运动单位表 (sport_unit)

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|--------|--------|--------|------|
| Id | varchar | 50 | 否 | | 主键 |
| Name | varchar | 50 | 否 | | 单位名称 |
| Sort | int | 11 | 否 | 0 | 排序号 |
| CreationTime | datetime | - | 否 | CURRENT_TIMESTAMP | 创建时间 |
| LastModifyTime | datetime | - | 否 | CURRENT_TIMESTAMP | 最后修改时间 |

#### 2.2.8 运动记录表 (sport_record)

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|--------|--------|--------|------|
| Id | varchar | 50 | 否 | | 主键 |
| SportId | varchar | 50 | 否 | | 运动ID |
| SportUnitId | varchar | 50 | 否 | | 运动单位ID |
| RecordUserId | varchar | 50 | 否 | | 记录用户ID |
| RecordValue | decimal | 10,2 | 否 | 0 | 记录值 |
| Calories | decimal | 10,2 | 否 | 0 | 消耗热量 |
| RecordTime | datetime | - | 否 | | 记录时间 |
| CreationTime | datetime | - | 否 | CURRENT_TIMESTAMP | 创建时间 |
| LastModifyTime | datetime | - | 否 | CURRENT_TIMESTAMP | 最后修改时间 |

#### 2.2.9 健康指标表 (health_indicator)

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|--------|--------|--------|------|
| Id | varchar | 50 | 否 | | 主键 |
| Name | varchar | 100 | 否 | | 指标名称 |
| HealthIndicatorTypeId | varchar | 50 | 否 | | 指标类型ID |
| Cover | varchar | 500 | 是 | | 封面图 |
| Unit | varchar | 20 | 否 | | 单位 |
| NormalMin | decimal | 10,2 | 是 | | 正常值下限 |
| NormalMax | decimal | 10,2 | 是 | | 正常值上限 |
| Description | text | - | 是 | | 指标说明 |
| CreationTime | datetime | - | 否 | CURRENT_TIMESTAMP | 创建时间 |
| LastModifyTime | datetime | - | 否 | CURRENT_TIMESTAMP | 最后修改时间 |

#### 2.2.10 健康指标类型表 (health_indicator_type)

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|--------|--------|--------|------|
| Id | varchar | 50 | 否 | | 主键 |
| Name | varchar | 50 | 否 | | 类型名称 |
| Sort | int | 11 | 否 | 0 | 排序号 |
| CreationTime | datetime | - | 否 | CURRENT_TIMESTAMP | 创建时间 |
| LastModifyTime | datetime | - | 否 | CURRENT_TIMESTAMP | 最后修改时间 |

#### 2.2.11 健康指标记录表 (health_indicator_record)

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|--------|--------|--------|------|
| Id | varchar | 50 | 否 | | 主键 |
| HealthIndicatorId | varchar | 50 | 否 | | 健康指标ID |
| RecordUserId | varchar | 50 | 否 | | 记录用户ID |
| RecordValue | decimal | 10,2 | 否 | 0 | 记录值 |
| RecordTime | datetime | - | 否 | | 记录时间 |
| IsAbnormity | varchar | 1 | 否 | N | 是否异常：Y-是，N-否 |
| CreationTime | datetime | - | 否 | CURRENT_TIMESTAMP | 创建时间 |
| LastModifyTime | datetime | - | 否 | CURRENT_TIMESTAMP | 最后修改时间 |

#### 2.2.12 健康提醒表 (health_notice)

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|--------|--------|--------|------|
| Id | varchar | 50 | 否 | | 主键 |
| UserId | varchar | 50 | 否 | | 用户ID |
| Title | varchar | 200 | 否 | | 提醒标题 |
| Content | text | - | 否 | | 提醒内容 |
| NoticeTime | datetime | - | 否 | | 提醒时间 |
| NoticeType | varchar | 50 | 是 | | 提醒类型 |
| Status | int | 11 | 否 | 0 | 提醒状态：0-未提醒，1-已提醒 |
| CreationTime | datetime | - | 否 | CURRENT_TIMESTAMP | 创建时间 |
| LastModifyTime | datetime | - | 否 | CURRENT_TIMESTAMP | 最后修改时间 |

#### 2.2.13 健康知识表 (health_article)

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|--------|--------|--------|------|
| Id | varchar | 50 | 否 | | 主键 |
| Title | varchar | 200 | 否 | | 文章标题 |
| HealthArticleTypeId | varchar | 50 | 否 | | 文章类型ID |
| Cover | varchar | 500 | 是 | | 封面图片 |
| Content | longtext | - | 否 | | 文章内容 |
| PublishUserId | varchar | 50 | 否 | | 发布用户ID |
| AuditStatus | int | 11 | 否 | 1 | 审核状态：1-待审核，2-已通过，3-已拒绝 |
| ViewCount | int | 11 | 否 | 0 | 浏览量 |
| CreationTime | datetime | - | 否 | CURRENT_TIMESTAMP | 创建时间 |
| LastModifyTime | datetime | - | 否 | CURRENT_TIMESTAMP | 最后修改时间 |

#### 2.2.14 健康知识类型表 (health_article_type)

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|--------|--------|--------|------|
| Id | varchar | 50 | 否 | | 主键 |
| Name | varchar | 50 | 否 | | 类型名称 |
| Sort | int | 11 | 否 | 0 | 排序号 |
| CreationTime | datetime | - | 否 | CURRENT_TIMESTAMP | 创建时间 |
| LastModifyTime | datetime | - | 否 | CURRENT_TIMESTAMP | 最后修改时间 |

#### 2.2.15 食谱表 (recipe)

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|--------|--------|--------|------|
| Id | varchar | 50 | 否 | | 主键 |
| Title | varchar | 200 | 否 | | 食谱标题 |
| Cover | varchar | 500 | 是 | | 封面图片 |
| Content | longtext | - | 否 | | 食谱内容 |
| PublishUserId | varchar | 50 | 否 | | 发布用户ID |
| LikeCount | int | 11 | 否 | 0 | 点赞数 |
| CollectCount | int | 11 | 否 | 0 | 收藏数 |
| CreationTime | datetime | - | 否 | CURRENT_TIMESTAMP | 创建时间 |
| LastModifyTime | datetime | - | 否 | CURRENT_TIMESTAMP | 最后修改时间 |

#### 2.2.16 收藏记录表 (collect_record)

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|--------|--------|--------|------|
| Id | varchar | 50 | 否 | | 主键 |
| TargetId | varchar | 50 | 否 | | 目标ID |
| TargetType | varchar | 50 | 否 | | 目标类型：HealthArticle-健康知识，Recipe-食谱 |
| UserId | varchar | 50 | 否 | | 用户ID |
| CreationTime | datetime | - | 否 | CURRENT_TIMESTAMP | 收藏时间 |

#### 2.2.17 点赞记录表 (like_record)

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|--------|--------|--------|------|
| Id | varchar | 50 | 否 | | 主键 |
| TargetId | varchar | 50 | 否 | | 目标ID |
| TargetType | varchar | 50 | 否 | | 目标类型：HealthArticle-健康知识，Recipe-食谱 |
| UserId | varchar | 50 | 否 | | 用户ID |
| CreationTime | datetime | - | 否 | CURRENT_TIMESTAMP | 点赞时间 |

#### 2.2.18 支付订单表 (payment)

| 字段名 | 类型 | 长度 | 允许空 | 默认值 | 说明 |
|--------|------|--------|--------|--------|------|
| Id | varchar | 50 | 否 | | 主键 |
| UserId | varchar | 50 | 否 | | 用户ID |
| PaymentType | varchar | 50 | 否 | | 支付类型：AiAnalysis-AI分析 |
| Amount | decimal | 10,2 | 否 | 0 | 支付金额 |
| PaymentStatus | varchar | 20 | 否 | Failed | 支付状态：Success-成功，Failed-失败 |
| PaymentTime | datetime | - | 是 | | 支付时间 |
| CreationTime | datetime | - | 否 | CURRENT_TIMESTAMP | 创建时间 |
| LastModifyTime | datetime | - | 否 | CURRENT_TIMESTAMP | 最后修改时间 |

---

## 三、接口设计

### 3.1 用户管理接口

#### 3.1.1 用户登录

**接口路径**: `POST /User/SignIn`

**请求参数**:
```json
{
  "UserName": "string",
  "Password": "string"
}
```

**响应数据**:
```json
{
  "Success": true,
  "Message": "登录成功",
  "Data": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "Code": 200
}
```

#### 3.1.2 用户注册

**接口路径**: `POST /User/SignUp`

**请求参数**:
```json
{
  "UserName": "string",
  "Password": "string",
  "Name": "string",
  "PhoneNumber": "string"
}
```

**响应数据**:
```json
{
  "Success": true,
  "Message": "注册成功",
  "Data": null,
  "Code": 200
}
```

#### 3.1.3 获取用户列表

**接口路径**: `POST /User/List`

**请求参数**:
```json
{
  "Page": 1,
  "Limit": 10,
  "UserName": "string",
  "Name": "string",
  "Email": "string",
  "PhoneNumber": "string",
  "RoleType": 0
}
```

**响应数据**:
```json
{
  "Success": true,
  "Message": "查询成功",
  "Data": {
    "Items": [...],
    "Total": 100,
    "Page": 1,
    "Limit": 10,
    "TotalPage": 10
  },
  "Code": 200
}
```

#### 3.1.4 创建或编辑用户

**接口路径**: `POST /User/CreateOrEdit`

**请求参数**:
```json
{
  "Id": "string",
  "UserName": "string",
  "Password": "string",
  "RoleType": 0,
  "Email": "string",
  "PhoneNumber": "string",
  "Name": "string",
  "Birth": "2024-01-01",
  "ImageUrls": "string"
}
```

**响应数据**:
```json
{
  "Success": true,
  "Message": "保存成功",
  "Data": null,
  "Code": 200
}
```

#### 3.1.5 删除用户

**接口路径**: `POST /User/Delete`

**请求参数**:
```json
{
  "Id": "string"
}
```

**响应数据**:
```json
{
  "Success": true,
  "Message": "删除成功",
  "Data": null,
  "Code": 200
}
```

#### 3.1.6 重置密码

**接口路径**: `POST /User/ResetPassword`

**请求参数**:
```json
{
  "Id": "string"
}
```

**响应数据**:
```json
{
  "Success": true,
  "Message": "密码重置成功",
  "Data": null,
  "Code": 200
}
```

#### 3.1.7 导出用户数据

**接口路径**: `POST /User/Export`

**请求参数**:
```json
{
  "UserName": "string",
  "Name": "string",
  "Email": "string",
  "PhoneNumber": "string",
  "RoleType": 0
}
```

**响应数据**: Excel文件流

### 3.2 饮食管理接口

#### 3.2.1 获取食物列表

**接口路径**: `POST /Food/List`

**请求参数**:
```json
{
  "Page": 1,
  "Limit": 10,
  "Name": "string",
  "FoodTypeId": "string"
}
```

**响应数据**:
```json
{
  "Success": true,
  "Message": "查询成功",
  "Data": {
    "Items": [...],
    "Total": 100
  },
  "Code": 200
}
```

#### 3.2.2 创建或编辑食物

**接口路径**: `POST /Food/CreateOrEdit`

**请求参数**:
```json
{
  "Id": "string",
  "Name": "string",
  "FoodTypeId": "string",
  "Cover": "string",
  "Calories": 100.5,
  "Protein": 20.5,
  "Carbohydrates": 30.5,
  "Fat": 10.5,
  "Content": "string"
}
```

**响应数据**:
```json
{
  "Success": true,
  "Message": "保存成功",
  "Data": null,
  "Code": 200
}
```

#### 3.2.3 删除食物

**接口路径**: `POST /Food/Delete`

**请求参数**:
```json
{
  "Id": "string"
}
```

**响应数据**:
```json
{
  "Success": true,
  "Message": "删除成功",
  "Data": null,
  "Code": 200
}
```

#### 3.2.4 批量删除食物

**接口路径**: `POST /Food/BatchDelete`

**请求参数**:
```json
{
  "Ids": ["id1", "id2", "id3"]
}
```

**响应数据**:
```json
{
  "Success": true,
  "Message": "批量删除成功",
  "Data": null,
  "Code": 200
}
```

### 3.3 运动管理接口

#### 3.3.1 获取运动列表

**接口路径**: `POST /Sport/List`

**请求参数**:
```json
{
  "Page": 1,
  "Limit": 10,
  "Name": "string"
}
```

**响应数据**:
```json
{
  "Success": true,
  "Message": "查询成功",
  "Data": {
    "Items": [...],
    "Total": 100
  },
  "Code": 200
}
```

#### 3.3.2 创建或编辑运动

**接口路径**: `POST /Sport/CreateOrEdit`

**请求参数**:
```json
{
  "Id": "string",
  "Name": "string",
  "Cover": "string",
  "CaloriesPerUnit": 100.5,
  "Description": "string"
}
```

**响应数据**:
```json
{
  "Success": true,
  "Message": "保存成功",
  "Data": null,
  "Code": 200
}
```

### 3.4 健康管理接口

#### 3.4.1 获取健康指标列表

**接口路径**: `POST /HealthIndicator/List`

**请求参数**:
```json
{
  "Page": 1,
  "Limit": 10,
  "Name": "string",
  "HealthIndicatorTypeId": "string"
}
```

**响应数据**:
```json
{
  "Success": true,
  "Message": "查询成功",
  "Data": {
    "Items": [...],
    "Total": 100
  },
  "Code": 200
}
```

#### 3.4.2 获取健康指标记录列表

**接口路径**: `POST /HealthIndicatorRecord/List`

**请求参数**:
```json
{
  "Page": 1,
  "Limit": 10,
  "RecordUserId": "string",
  "RecordTimeRange": ["2024-01-01", "2024-12-31"],
  "HealthIndicatorId": "string"
}
```

**响应数据**:
```json
{
  "Success": true,
  "Message": "查询成功",
  "Data": {
    "Items": [...],
    "Total": 100
  },
  "Code": 200
}
```

### 3.5 知识管理接口

#### 3.5.1 获取健康知识列表

**接口路径**: `POST /HealthArticle/List`

**请求参数**:
```json
{
  "Page": 1,
  "Limit": 10,
  "Title": "string",
  "HealthArticleTypeId": "string",
  "AuditStatus": 2
}
```

**响应数据**:
```json
{
  "Success": true,
  "Message": "查询成功",
  "Data": {
    "Items": [...],
    "Total": 100
  },
  "Code": 200
}
```

#### 3.5.2 创建或编辑健康知识

**接口路径**: `POST /HealthArticle/CreateOrEdit`

**请求参数**:
```json
{
  "Id": "string",
  "Title": "string",
  "HealthArticleTypeId": "string",
  "Cover": "string",
  "Content": "string"
}
```

**响应数据**:
```json
{
  "Success": true,
  "Message": "保存成功",
  "Data": null,
  "Code": 200
}
```

### 3.6 互动管理接口

#### 3.6.1 获取收藏记录列表

**接口路径**: `POST /CollectRecord/List`

**请求参数**:
```json
{
  "Page": 1,
  "Limit": 10,
  "UserName": "string",
  "TargetType": "HealthArticle",
  "StartTime": "2024-01-01",
  "EndTime": "2024-12-31"
}
```

**响应数据**:
```json
{
  "Success": true,
  "Message": "查询成功",
  "Data": {
    "Items": [...],
    "Total": 100
  },
  "Code": 200
}
```

#### 3.6.2 删除收藏记录

**接口路径**: `POST /CollectRecord/Delete`

**请求参数**:
```json
{
  "Id": "string"
}
```

**响应数据**:
```json
{
  "Success": true,
  "Message": "删除成功",
  "Data": null,
  "Code": 200
}
```

---

## 四、功能模块详细设计

### 4.1 登录注册模块

#### 4.1.1 模块概述

提供管理员登录注册功能，确保系统安全性。

#### 4.1.2 功能列表

| 功能编号 | 功能名称 | 功能描述 |
| ---- | ---- | ---- |
| F001 | 管理员登录 | 支持账号密码登录，包含验证码验证 |
| F002 | 管理员注册 | 新管理员账号注册，需填写完整信息 |
| F003 | 忘记密码 | 通过邮箱或手机号找回密码 |
| F004 | 退出登录 | 安全退出系统，清除登录状态 |

#### 4.1.3 业务流程

**登录流程**:
```
用户输入账号密码
       ↓
前端验证（账号格式、密码格式）
       ↓
调用 POST /User/SignIn
       ↓
后端验证账号密码
       ↓
生成JWT Token
       ↓
返回Token给前端
       ↓
前端存储Token到localStorage
       ↓
跳转到首页
```

**注册流程**:
```
用户填写注册信息
       ↓
前端验证（所有字段格式）
       ↓
调用 POST /User/SignUp
       ↓
后端验证账号唯一性
       ↓
创建用户记录
       ↓
返回注册成功
       ↓
跳转到登录页
```

#### 4.1.4 数据验证

**登录表单验证规则**:
- 账号：必填，6-16位字母或数字，必须以字母开头
- 密码：必填，8-16位，必须包含字母和数字
- 验证码：必填，4位字符

**注册表单验证规则**:
- 账号：必填，6-16位字母或数字，必须以字母开头
- 密码：必填，8-16位，必须包含字母和数字
- 邮箱：必填，邮箱格式
- 手机号：必填，11位数字，以1开头
- 姓名：必填
- 出生日期：必填
- 头像：必填

#### 4.1.5 接口说明

- `POST /User/SignIn` - 用户登录
- `POST /User/SignUp` - 用户注册
- `POST /User/ForgetPassword` - 忘记密码

### 4.2 用户管理模块

#### 4.2.1 模块概述

对系统用户进行统一管理，包括账号的增删改查、导出等功能。

#### 4.2.2 功能列表

| 功能编号 | 功能名称 | 功能描述 |
| ---- | ---- | ---- |
| F201 | 账号列表 | 分页展示所有用户账号信息 |
| F202 | 账号查询 | 支持按账号、姓名、邮箱、手机号、角色等多条件查询 |
| F203 | 新增账号 | 添加新用户账号，设置角色权限 |
| F204 | 修改账号 | 编辑用户基本信息和角色 |
| F205 | 删除账号 | 删除指定用户账号（需二次确认） |
| F206 | 重置密码 | 将用户密码重置为账号名 |
| F207 | 导出账号 | 将账号数据导出为Excel文件 |

#### 4.2.3 表格列配置

- 账号
- 邮箱（脱敏显示）
- 姓名（脱敏显示）
- 头像
- 手机号（脱敏显示）
- 出生年月
- 所属角色
- 操作（修改、重置密码、删除）

#### 4.2.4 业务流程

**新增账号流程**:
```
点击新增按钮
       ↓
打开新增对话框
       ↓
填写账号信息
       ↓
前端验证
       ↓
调用 POST /User/CreateOrEdit
       ↓
后端保存数据
       ↓
刷新列表
```

**删除账号流程**:
```
点击删除按钮
       ↓
弹出确认对话框
       ↓
用户确认
       ↓
调用 POST /User/Delete
       ↓
后端删除数据
       ↓
刷新列表
```

#### 4.2.5 接口说明

- `POST /User/List` - 获取用户列表
- `POST /User/Get` - 获取用户详情
- `POST /User/CreateOrEdit` - 创建或编辑用户
- `POST /User/Delete` - 删除用户
- `POST /User/ResetPassword` - 重置密码
- `POST /User/Export` - 导出用户数据

### 4.3 饮食管理模块

#### 4.3.1 模块概述

管理饮食相关的所有数据，包括食物信息、分类、单位、食谱及用户饮食记录。

#### 4.3.2 功能列表

| 功能编号 | 功能名称 | 功能描述 |
| ---- | ---- | ---- |
| F301 | 食物管理 | 管理食物基础信息，包括热量、蛋白质等营养成分 |
| F302 | 食物分类管理 | 管理食物的分类信息 |
| F303 | 食物单位管理 | 管理食物的计量单位 |
| F304 | 食谱管理 | 管理健康食谱信息 |
| F305 | 饮食记录管理 | 查看和管理用户的饮食记录 |

#### 4.3.3 食物管理

**数据字段**:
- Id: 食物ID
- Name: 食物名称（必填）
- FoodTypeId: 食物类型（必填）
- Cover: 封面图片（必填）
- Calories: 热量（必填，单位：千卡）
- Protein: 蛋白质（必填，单位：克）
- Carbohydrates: 碳水化合物（必填，单位：克）
- Fat: 脂肪（必填，单位：克）

**查询条件**:
- Name: 食物名称
- FoodTypeId: 食物类型

**表格列配置**:
- 食物名称
- 封面
- 分类名称
- 热量
- 蛋白质
- 碳水化合物
- 脂肪
- 操作（修改、删除）

**接口说明**:
- `POST /Food/List` - 获取食物列表
- `POST /Food/Get` - 获取食物详情
- `POST /Food/CreateOrEdit` - 创建或编辑食物
- `POST /Food/Delete` - 删除食物
- `POST /Food/BatchDelete` - 批量删除食物

#### 4.3.4 食物分类管理

**数据字段**:
- Id: 分类ID
- Name: 分类名称（必填）
- Sort: 排序号

**表格列配置**:
- 分类名称
- 排序号
- 操作（修改、删除）

**接口说明**:
- `POST /FoodType/List` - 获取分类列表
- `POST /FoodType/Get` - 获取分类详情
- `POST /FoodType/CreateOrEdit` - 创建或编辑分类
- `POST /FoodType/Delete` - 删除分类

#### 4.3.5 食物单位管理

**数据字段**:
- Id: 单位ID
- Name: 单位名称（必填）
- Sort: 排序号

**表格列配置**:
- 单位名称
- 排序号
- 操作（修改、删除）

**接口说明**:
- `POST /FoodUnit/List` - 获取单位列表
- `POST /FoodUnit/Get` - 获取单位详情
- `POST /FoodUnit/CreateOrEdit` - 创建或编辑单位
- `POST /FoodUnit/Delete` - 删除单位

#### 4.3.6 食谱管理

**数据字段**:
- Id: 食谱ID
- Title: 食谱名称（必填）
- Cover: 封面图片（必填）
- Content: 食谱内容（必填，富文本）
- FoodIds: 包含的食物ID列表

**表格列配置**:
- 食谱名称
- 封面
- 内容（预览）
- 操作（修改、删除）

**接口说明**:
- `POST /Recipe/List` - 获取食谱列表
- `POST /Recipe/Get` - 获取食谱详情
- `POST /Recipe/CreateOrEdit` - 创建或编辑食谱
- `POST /Recipe/Delete` - 删除食谱

#### 4.3.7 饮食记录管理

**数据字段**:
- Id: 记录ID
- UserId: 用户ID
- FoodId: 食物ID
- Amount: 食用数量
- FoodUnitId: 食物单位ID
- RecordTime: 记录时间

**查询条件**:
- UserName: 用户名
- FoodName: 食物名称
- StartTime: 开始时间
- EndTime: 结束时间

**表格列配置**:
- 用户名
- 食物名称
- 食用数量
- 食物单位
- 记录时间
- 操作（删除）

**接口说明**:
- `POST /DietRecord/List` - 获取饮食记录列表
- `POST /DietRecord/Delete` - 删除饮食记录

### 4.4 运动管理模块

#### 4.4.1 模块概述

管理运动相关的数据，包括运动参考、运动单位和用户运动记录。

#### 4.4.2 功能列表

| 功能编号 | 功能名称 | 功能描述 |
| ---- | ---- | ---- |
| F401 | 运动参考管理 | 管理运动类型和基础信息 |
| F402 | 运动单位管理 | 管理运动的计量单位 |
| F403 | 运动记录管理 | 查看和管理用户的运动记录 |

#### 4.4.3 运动参考管理

**数据字段**:
- Id: 运动ID
- Name: 运动名称（必填）
- Cover: 封面图片（必填）
- CaloriesPerUnit: 单位热量消耗（必填）
- Description: 运动描述

**查询条件**:
- Name: 运动名称

**表格列配置**:
- 运动名称
- 封面
- 单位热量消耗
- 运动描述
- 操作（修改、删除）

**接口说明**:
- `POST /Sport/List` - 获取运动列表
- `POST /Sport/Get` - 获取运动详情
- `POST /Sport/CreateOrEdit` - 创建或编辑运动
- `POST /Sport/Delete` - 删除运动

#### 4.4.4 运动单位管理

**数据字段**:
- Id: 单位ID
- Name: 单位名称（必填）
- Sort: 排序号

**表格列配置**:
- 单位名称
- 排序号
- 操作（修改、删除）

**接口说明**:
- `POST /SportUnit/List` - 获取单位列表
- `POST /SportUnit/Get` - 获取单位详情
- `POST /SportUnit/CreateOrEdit` - 创建或编辑单位
- `POST /SportUnit/Delete` - 删除单位

#### 4.4.5 运动记录管理

**数据字段**:
- Id: 记录ID
- UserId: 用户ID
- SportId: 运动ID
- Duration: 运动时长
- SportUnitId: 运动单位ID
- Calories: 消耗热量
- RecordTime: 记录时间

**查询条件**:
- UserName: 用户名
- SportName: 运动名称
- StartTime: 开始时间
- EndTime: 结束时间

**表格列配置**:
- 用户名
- 运动名称
- 运动时长
- 运动单位
- 消耗热量
- 记录时间
- 操作（删除）

**接口说明**:
- `POST /SportRecord/List` - 获取运动记录列表
- `POST /SportRecord/Delete` - 删除运动记录

### 4.5 健康管理模块

#### 4.5.1 模块概述

管理健康指标、指标分类、用户健康指标记录和健康提醒。

#### 4.5.2 功能列表

| 功能编号 | 功能名称 | 功能描述 |
| ---- | ---- | ---- |
| F501 | 健康指标管理 | 管理健康指标类型和参考值 |
| F502 | 指标分类管理 | 管理健康指标的分类信息 |
| F503 | 指标记录管理 | 查看和管理用户的健康指标记录 |
| F504 | 健康提醒管理 | 管理健康提醒信息 |

#### 4.5.3 健康指标管理

**数据字段**:
- Id: 指标ID
- Name: 指标名称（必填）
- HealthIndicatorTypeId: 指标分类（必填）
- Unit: 单位（必填）
- NormalMin: 正常值下限
- NormalMax: 正值上限
- Description: 指标说明

**查询条件**:
- Name: 指标名称
- HealthIndicatorTypeId: 指标分类

**表格列配置**:
- 指标名称
- 指标分类
- 单位
- 正常值范围
- 指标说明
- 操作（修改、删除）

**接口说明**:
- `POST /HealthIndicator/List` - 获取指标列表
- `POST /HealthIndicator/Get` - 获取指标详情
- `POST /HealthIndicator/CreateOrEdit` - 创建或编辑指标
- `POST /HealthIndicator/Delete` - 删除指标

#### 4.5.4 指标分类管理

**数据字段**:
- Id: 分类ID
- Name: 分类名称（必填）
- Sort: 排序号

**表格列配置**:
- 分类名称
- 排序号
- 操作（修改、删除）

**接口说明**:
- `POST /HealthIndicatorType/List` - 获取分类列表
- `POST /HealthIndicatorType/Get` - 获取分类详情
- `POST /HealthIndicatorType/CreateOrEdit` - 创建或编辑分类
- `POST /HealthIndicatorType/Delete` - 删除分类

#### 4.5.5 指标记录管理

**数据字段**:
- Id: 记录ID
- UserId: 用户ID
- HealthIndicatorId: 健康指标ID
- Value: 指标值
- RecordTime: 记录时间

**查询条件**:
- UserName: 用户名
- HealthIndicatorName: 指标名称
- StartTime: 开始时间
- EndTime: 结束时间

**表格列配置**:
- 用户名
- 指标名称
- 指标值
- 单位
- 记录时间
- 操作（删除）

**接口说明**:
- `POST /HealthIndicatorRecord/List` - 获取指标记录列表
- `POST /HealthIndicatorRecord/Delete` - 删除指标记录

#### 4.5.6 健康提醒管理

**数据字段**:
- Id: 提醒ID
- UserId: 用户ID
- Title: 提醒标题（必填）
- Content: 提醒内容（必填）
- RemindTime: 提醒时间（必填）
- Status: 提醒状态（未提醒/已提醒）

**查询条件**:
- UserName: 用户名
- Title: 提醒标题
- Status: 提醒状态
- StartTime: 开始时间
- EndTime: 结束时间

**表格列配置**:
- 用户名
- 提醒标题
- 提醒内容
- 提醒时间
- 提醒状态
- 操作（修改、删除）

**接口说明**:
- `POST /HealthNotice/List` - 获取提醒列表
- `POST /HealthNotice/Get` - 获取提醒详情
- `POST /HealthNotice/CreateOrEdit` - 创建或编辑提醒
- `POST /HealthNotice/Delete` - 删除提醒

### 4.6 知识管理模块

#### 4.6.1 模块概述

管理健康知识和知识分类，为用户提供健康资讯。

#### 4.6.2 功能列表

| 功能编号 | 功能名称 | 功能描述 |
| ---- | ---- | ---- |
| F601 | 健康知识管理 | 管理健康知识文章 |
| F602 | 知识分类管理 | 管理健康知识的分类信息 |

#### 4.6.3 健康知识管理

**数据字段**:
- Id: 文章ID
- Title: 文章标题（必填）
- Cover: 封面图片（必填）
- Content: 文章内容（必填，富文本）
- HealthArticleTypeId: 知识分类（必填）
- ViewCount: 浏览次数
- LikeCount: 点赞次数
- CollectCount: 收藏次数

**查询条件**:
- Title: 文章标题
- HealthArticleTypeId: 知识分类

**表格列配置**:
- 文章标题
- 封面
- 知识分类
- 浏览次数
- 点赞次数
- 收藏次数
- 操作（修改、删除）

**接口说明**:
- `POST /HealthArticle/List` - 获取文章列表
- `POST /HealthArticle/Get` - 获取文章详情
- `POST /HealthArticle/CreateOrEdit` - 创建或编辑文章
- `POST /HealthArticle/Delete` - 删除文章

#### 4.6.4 知识分类管理

**数据字段**:
- Id: 分类ID
- Name: 分类名称（必填）
- Sort: 排序号

**表格列配置**:
- 分类名称
- 排序号
- 操作（修改、删除）

**接口说明**:
- `POST /HealthArticleType/List` - 获取分类列表
- `POST /HealthArticleType/Get` - 获取分类详情
- `POST /HealthArticleType/CreateOrEdit` - 创建或编辑分类
- `POST /HealthArticleType/Delete` - 删除分类

### 4.7 互动管理模块

#### 4.7.1 模块概述

管理用户的收藏和点赞记录，了解用户对内容的互动情况。

#### 4.7.2 功能列表

| 功能编号 | 功能名称 | 功能描述 |
| ---- | ---- | ---- |
| F701 | 收藏记录管理 | 查看和管理用户的收藏记录 |
| F702 | 点赞记录管理 | 查看和管理用户的点赞记录 |

#### 4.7.3 收藏记录管理

**数据字段**:
- Id: 记录ID
- UserId: 用户ID
- TargetType: 收藏类型（健康知识/食谱）
- TargetId: 目标ID
- CollectTime: 收藏时间

**查询条件**:
- UserName: 用户名
- TargetType: 收藏类型
- StartTime: 开始时间
- EndTime: 结束时间

**表格列配置**:
- 用户名
- 收藏类型
- 目标名称
- 收藏时间
- 操作（删除）

**接口说明**:
- `POST /CollectRecord/List` - 获取收藏记录列表
- `POST /CollectRecord/Delete` - 删除收藏记录

#### 4.7.4 点赞记录管理

**数据字段**:
- Id: 记录ID
- UserId: 用户ID
- TargetType: 点赞类型（健康知识/食谱）
- TargetId: 目标ID
- LikeTime: 点赞时间

**查询条件**:
- UserName: 用户名
- TargetType: 点赞类型
- StartTime: 开始时间
- EndTime: 结束时间

**表格列配置**:
- 用户名
- 点赞类型
- 目标名称
- 点赞时间
- 操作（删除）

**接口说明**:
- `POST /LikeRecord/List` - 获取点赞记录列表
- `POST /LikeRecord/Delete` - 删除点赞记录

---

## 五、界面设计

### 5.1 布局结构

- 顶部导航栏：系统Logo、用户信息、退出登录
- 左侧菜单栏：功能模块导航，支持展开/收起
- 主内容区：面包屑导航 + 页面内容
- 响应式设计，适配不同屏幕尺寸

### 5.2 菜单结构

```
控制台
├── 用户管理
│   └── 账号管理
├── 饮食管理
│   ├── 食物管理
│   ├── 食物分类
│   ├── 食物单位
│   ├── 食谱管理
│   └── 饮食记录
├── 运动管理
│   ├── 运动参考
│   ├── 运动单位
│   └── 运动记录
├── 健康管理
│   ├── 健康指标
│   ├── 指标分类
│   ├── 指标记录
│   └── 健康提醒
├── 知识管理
│   ├── 健康知识
│   └── 知识分类
├── 互动管理
│   ├── 收藏记录
│   └── 点赞记录
└── 订单管理
    └── 支付订单
```

### 5.3 组件规范

- 使用统一的表格组件 `PaginationTable`
- 使用统一的表单组件，包含验证规则
- 使用统一的对话框组件
- 使用统一的按钮样式和图标

---

## 六、数据字典

### 6.1 角色类型

| 代码 | 名称 | 说明 |
| ---- | ---- | ---- |
| admin | 管理员 | 拥有所有权限 |
| user | 普通用户 | 前台用户 |

### 6.2 提醒状态

| 代码 | 名称 | 说明 |
| ---- | ---- | ---- |
| 0 | 未提醒 | 尚未发送提醒 |
| 1 | 已提醒 | 已发送提醒 |

### 6.3 收藏/点赞类型

| 代码 | 名称 | 说明 |
| ---- | ---- | ---- |
| article | 健康知识 | 收藏/点赞健康知识文章 |
| recipe | 食谱 | 收藏/点赞食谱 |

---

## 七、非功能性需求

### 7.1 性能要求

- 页面加载时间 < 2秒
- 列表查询响应时间 < 1秒
- 支持并发用户数 > 100

### 7.2 安全要求

- 所有接口需要Token验证
- 敏感数据传输加密
- 防止SQL注入和XSS攻击
- 密码加密存储

### 7.3 兼容性要求

- 支持Chrome、Firefox、Edge等主流浏览器
- 支持Windows、Mac、Linux操作系统
- 支持移动端浏览器访问

### 7.4 可维护性要求

- 代码结构清晰，注释完整
- 组件复用率高
- 便于功能扩展和修改

---

## 八、开发规范

### 8.1 命名规范

- 文件名：使用大驼峰命名（如：UserList.vue）
- 变量名：使用小驼峰命名（如：userName）
- 常量名：使用大写下划线命名（如：MAX_SIZE）
- 组件名：使用大驼峰命名（如：PaginationTable）

### 8.2 代码规范

- 使用ESLint进行代码检查
- 遵循Vue 3 Composition API规范
- 组件使用 `<script setup>` 语法
- 样式使用SCSS预处理器

### 8.3 Git提交规范

- feat: 新功能
- fix: 修复bug
- docs: 文档更新
- style: 代码格式调整
- refactor: 重构
- test: 测试相关
- chore: 构建/工具相关

---

## 九、测试要点

### 9.1 功能测试

- 所有增删改查功能正常
- 表单验证规则生效
- 分页功能正常
- 搜索功能准确
- 导出功能正常

### 9.2 兼容性测试

- 主流浏览器兼容性测试
- 不同分辨率适配测试

### 9.3 性能测试

- 页面加载速度测试
- 大数据量查询性能测试

### 9.4 安全测试

- 权限控制测试
- 数据脱敏测试
- 防注入测试

---

## 十、后续扩展

### 10.1 数据统计

- 用户活跃度统计
- 饮食记录统计分析
- 运动数据统计分析
- 健康指标趋势分析

### 10.2 数据可视化

- 使用ECharts实现数据图表展示
- 支持图表导出功能

### 10.3 消息通知

- 系统消息推送
- 邮件通知功能
- 短信通知功能

### 10.4 系统设置

- 系统参数配置
- 日志管理
- 数据备份恢复

---

**文档版本**：v2.0
**最后更新**：2024年
**文档状态**：已完成
