# 本地卡片笔记APP - 开发规范
## 项目名称
极简本地卡片笔记（仿flomo风格·纯本地存储·支持图片+标签）

## 执行约定（重要）
> AI 执行时，每完成一个页面，请输出该页面的文件路径和核心代码片段，等待确认后再继续下一个页面。禁止一次性生成所有代码。

## UI 设计图
UI 图片列表（位于项目根目录，与 claude.md 同级）：
- home_page.png - 首页（所有笔记列表+快速输入框）
- edit_note.png - 笔记编辑页（支持文字+图片上传）
- tag_manager.png - 标签管理页（一级标签列表）
- daily_review.png - 每日回顾页
- settings.png - 设置页（导入/导出/清空数据）
- note_detail.png - 笔记详情页

## 开发要求
严格像素级还原设计图，包括布局、颜色、间距、字体、圆角、图标、按钮样式。若发现设计图缺失某状态（如空状态、加载中、错误状态），请自行补充合理设计。

## 技术栈
- 语言：Kotlin
- UI：Jetpack Compose
- 导航：Navigation Compose
- 架构：MVVM
- 异步：Kotlin Coroutines + Flow
- 本地存储：Room Database（笔记/标签）+ Coil（图片加载）
- 图片处理：本地相册选取/拍照，最多9张，存储到应用沙盒

## 目录结构
com.notes.local      // 根包名
├── core/                // 全局核心（整个 App 通用，不与任何页面绑定）
│   ├── di/              // 全局依赖注入（Koin）
│   ├── database/        // Room 数据库、DAO、实体类
│   ├── datastore/       // 配置项存储（每日回顾时间、设置）
│   ├── common/          // 扩展函数、常量、工具类（日期、文件、导出导入）
│   ├── designsystem/    // Compose 设计系统：主题、颜色、字体、形状
│   └── ui/              // 全局通用组件（Button、Input、ImagePicker、Loading）
│
├── data/                // 数据层
│   ├── model/           // 数据库 Entity
│   ├── repository/      // Repository 实现类
│   └── local/           // 本地数据源（Room、文件存储）
│
├── domain/              // 领域层（纯业务逻辑）
│   ├── model/           // UI 展示模型
│   ├── repository/      // Repository 接口
│   └── usecase/         // 业务用例（笔记CRUD、标签、导入导出、每日回顾）
│
└── feature/             // 功能页面
    ├── home/            // 首页（笔记列表）
    │   ├── HomeScreen.kt
    │   ├── HomeViewModel.kt
    │   ├── HomeUiState.kt
    │   └── HomeUiEvent.kt
    │
    ├── editor/          // 笔记编辑（新增/修改）
    │   ├── EditorScreen.kt
    │   ├── EditorViewModel.kt
    │   └── EditorUiState.kt
    │
    ├── detail/          // 笔记详情
    │   └── ...
    │
    ├── tags/            // 标签管理
    │   └── ...
    │
    ├── review/          // 每日回顾
    │   └── ...
    │
    └── settings/        // 设置（导入/导出）
        └── ...

## 数据模型

### Note（笔记）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键自增 |
| content | String | 笔记文字内容 |
| createTime | Long | 创建时间戳 |
| updateTime | Long | 更新时间戳 |
| tagList | List<String> | 一级标签集合（如["工作","生活"]） |
| imagePathList | List<String> | 本地图片路径集合（最多9条） |
| isReviewed | Boolean | 是否已加入今日回顾 |

### Tag（标签）
| 字段 | 类型 | 说明 |
|------|------|------|
| name | String | 标签名（唯一，一级标签） |
| noteCount | Int | 关联笔记数量（统计） |
| createTime | Long | 创建时间 |

### AppSettings（应用设置）
| 字段 | 类型 | 说明 |
|------|------|------|
| reviewEnabled | Boolean | 每日回顾开关 |
| reviewTime | String | 回顾提醒时间（如 20:00） |
| lastExportTime | Long | 上次导出时间 |

## Mock 数据规范
- 初始无笔记，显示空状态页面
- 支持手动输入文字、添加图片、添加#标签
- 标签自动提取，仅支持一级标签
- 每日回顾随机抽取3条历史笔记

## 颜色规范（flomo 绿色主题）
| 角色 | 色值 | 用途 |
|------|------|------|
| 主色 | #2E7D61 | flomo绿：导航栏、按钮、选中状态 |
| 辅助色 | #F5F5F0 | 页面背景（柔和米白） |
| 卡片背景 | #FFFFFF | 笔记卡片、输入框背景 |
| 文字主色 | #1A1A1A | 笔记内容、标题 |
| 文字次要色 | #757575 | 时间、标签、辅助文字 |
| 标签背景 | #E8F5E9 | 标签浅绿背景 |
| 分割线 | #E0E0E0 | 列表分割线 |
| 错误红 | #F44336 | 删除、警告 |
| 成功绿 | #4CAF50 | 导入/导出成功提示 |

## 页面结构（共6页）
1. 首页（HomePage）- 笔记列表 + 快速输入
2. 笔记编辑页（EditorPage）- 文字+图片上传+标签
3. 笔记详情页（NoteDetailPage）
4. 标签管理页（TagPage）- 展示所有一级标签
5. 每日回顾页（DailyReviewPage）
6. 设置页（SettingsPage）- 导入/导出/清空数据

## 核心功能逻辑
1. **极简输入**：首页底部输入框直接输入，回车保存，无需标题/分类
2. **标签规则**：输入`#标签`自动识别，仅支持一级标签，自动去重
3. **图片上传**：点击图片图标→相册多选/拍照，最多9张，预览、可删除
4. **每日回顾**：每天随机展示3条历史笔记，支持标记已读
5. **本地导出**：导出所有笔记（文字+图片）到手机本地文件夹
6. **本地导入**：从本地选择备份文件，恢复笔记与图片
7. **数据安全**：所有内容仅存在本地Room+沙盒，无网络上传

## 页面元素要求（每个页面必须包含）
- 状态栏适配（深色图标/浅色图标适配）
- 导航栏（返回/标题/功能按钮）
- 安全区域适配（WindowInsets）
- 点击涟漪效果（ripple）
- 空状态/加载状态/操作提示

## 边界状态要求
- 无笔记时显示空状态引导
- 图片超过9张时禁止选择并提示
- 导出失败/权限不足时提示
- 导入文件格式错误时提示
- 数据库操作异常捕获

## 权限要求
- 读取本地相册（选取图片）
- 拍照（可选）
- 存储权限（导出/导入）

## 代码规范
- 纯 Jetpack Compose 实现，不使用 XML 布局
- ViewModel 统一管理状态，使用 mutableStateOf / StateFlow
- 字符串统一放到 strings.xml
- 颜色、尺寸、圆角统一抽取到设计系统
- 图片选择、导出导入封装为公共组件
- 列表使用 LazyColumn 实现

## 开发顺序
1. 搭建项目结构、主题、导航、数据库
2. 首页（笔记列表 + 快速输入）
3. 笔记编辑页（文字+标签+图片上传）
4. 笔记详情页
5. 标签管理页
6. 每日回顾页
7. 设置页（导入/导出）
8. 整体样式统一、体验优化

## 强制开发规则
1. 完全按照 UI 设计图还原界面
2. 每次只开发一个页面，完成后再进行下一个
3. 每完成一个页面执行 git commit
4. 严格遵循 MVVM + Compose 最佳实践
5. 页面跳转使用 Navigation Compose
6. 禁止一次性生成所有代码