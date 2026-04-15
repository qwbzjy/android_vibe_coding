# 卡片笔记 (Memo App)

一款极简本地卡片笔记 APP，仿 flomo 风格，纯本地存储，支持文字+图片+标签管理。

## 功能特性

✅ **极简输入** - 首页底部快速输入框，回车即可保存  
✅ **标签系统** - 输入 `#标签` 自动识别，仅支持一级标签  
✅ **图片上传** - 支持拍照/相册选取，最多 9 张图片  
✅ **图片预览** - 点击图片可放大预览，支持手势缩放  
✅ **每日回顾** - 每天随机展示 3 条历史笔记，支持标记已读  
✅ **标签管理** - 展示所有一级标签及关联笔记数量  
✅ **导入导出** - 支持笔记数据导出为备份文件，可从备份导入  
✅ **数据安全** - 所有内容仅存在本地，无网络上传  

## 技术栈

- **语言**: Kotlin
- **UI 框架**: Jetpack Compose
- **架构**: MVVM + Clean Architecture
- **导航**: Navigation Compose
- **异步**: Kotlin Coroutines + Flow
- **本地存储**: Room Database + DataStore
- **图片加载**: Coil
- **依赖注入**: Koin

## 项目结构

```
com.notes.local/
├── core/                # 全局核心模块
│   ├── designsystem/    # 设计系统（颜色/排版/形状/主题）
│   ├── database/        # Room 数据库、DAO、实体
│   ├── datastore/       # DataStore 配置存储
│   ├── common/          # 工具类（日期/文件/标签）
│   └── ui/              # 通用 UI 组件
│
├── data/                # 数据层
│   └── repository/      # 数据仓库实现
│
├── domain/              # 领域层（纯业务逻辑）
│   ├── model/           # UI 展示模型
│   ├── mapper/          # Entity <-> Model 转换
│   ├── repository/      # 仓库接口
│   └── usecase/         # 业务用例
│
├── feature/             # 功能页面
│   ├── home/            # 首页（笔记列表）
│   ├── editor/          # 笔记编辑（文字+图片+标签）
│   ├── detail/          # 笔记详情
│   ├── tags/            # 标签管理
│   ├── review/          # 每日回顾
│   └── settings/        # 设置（导入/导出）
│
└── navigation/          # 导航配置
```

## 设计规范

### 颜色规范

| 角色 | 色值 | 用途 |
|------|------|------|
| 主色 | `#2E7D61` | flomo绿：导航栏、按钮、选中状态 |
| 辅助色 | `#F5F5F0` | 页面背景（柔和米白） |
| 卡片背景 | `#FFFFFF` | 笔记卡片、输入框背景 |
| 文字主色 | `#1A1A1A` | 笔记内容、标题 |
| 文字次要色 | `#757575` | 时间、标签、辅助文字 |
| 标签背景 | `#E8F5E9` | 标签浅绿背景 |
| 分割线 | `#E0E0E0` | 列表分割线 |
| 错误红 | `#F44336` | 删除、警告 |
| 成功绿 | `#4CAF50` | 导入/导出成功提示 |

## 数据模型

### Note（笔记）
- `id`: Long - 主键自增
- `content`: String - 笔记文字内容
- `createTime`: Long - 创建时间戳
- `updateTime`: Long - 更新时间戳
- `tagList`: List<String> - 一级标签集合
- `imagePathList`: List<String> - 本地图片路径（最多9条）
- `isReviewed`: Boolean - 是否已加入今日回顾

### Tag（标签）
- `name`: String - 标签名（唯一，一级标签）
- `noteCount`: Int - 关联笔记数量
- `createTime`: Long - 创建时间

## 构建项目

```bash
# 清理项目
./gradlew clean

# 编译 Debug 版本
./gradlew assembleDebug

# 编译 Release 版本
./gradlew assembleRelease

# 运行测试
./gradlew test
```

## 最低系统要求

- Android 8.0 (API 26) 及以上
- 至少 50MB 存储空间

## 开发顺序

1. ✅ 搭建项目结构、主题、导航、数据库
2. ✅ 首页（笔记列表 + 快速输入）
3. ✅ 笔记编辑页（文字+标签+图片上传）
4. ✅ 笔记详情页
5. ✅ 标签管理页
6. ✅ 每日回顾页
7. ✅ 设置页（导入/导出）
8. 🔄 整体体验优化、边界状态完善

## 许可证

本项目仅供学习使用。
