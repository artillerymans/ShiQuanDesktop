# 诗泉 ShiQuan — 中国古典诗词桌面应用

基于 [诗泉 API](https://poetry.palemoky.com/) 数据的离线桌面客户端，技术栈 **Jetpack Compose for Desktop + Kotlin**。

## 功能一览

### 🎲 随机诗词
- 随机推荐一首诗词，支持按**朝代 / 体裁**筛选
- 自定义全填充选中样式芯片，选中状态清晰可辨
- 点击右上角展开按钮进入大字体详情页

### 🔍 全文检索
- **1 字即可搜索**，如「李」「白」「春风得意」
- 瀑布流双列展示搜索结果
- 滚动到底**自动加载**下一页，无需手动翻页
- 显示总匹配数与已加载数

### 📚 分类浏览
- **朝代 / 体裁 / 诗人** 三栏并列，点击进入该分类诗词列表
- 诗人列表按**拼音首字母分组**（A-Z），右侧**圆形快速定位索引**一键跳转
- 分类诗词列表同样瀑布流展示 + 自动加载

### 📖 诗词详情页
- 点击卡片右上角展开按钮进入**沉浸式大字体阅读**
- 标题 32sp、正文 24sp，行距宽松
- 顶栏返回按钮 + 诗词编号

### ✏️ 文本选择复制
- 列表卡片和详情页均支持**鼠标拖选任意文本**复制
- 原生系统选择行为，Ctrl+C / Cmd+C 即可复制

### 🎨 视觉设计
- **Material 3** 设计规范，中国传统色主题（黛青 / 赭石 / 米白 / 朱砂）
- 宋体衬线排版用于诗词正文，无衬线用于 UI 控件
- **亮色 / 暗色**主题一键切换
- **简体中文 / 繁体中文**一键切换
- 页面切换淡入淡出动画

### 💾 离线数据库
- 内置 SQLite 离线数据库（37 万+ 首诗词），**无需网络即可使用**
- 首次启动自动从 `database/poetry.db.zip` 解压到 `~/.shiquan/poetry.db`
- 后续启动直接读取本地数据库，零网络请求

## 技术栈

| 层 | 技术 |
|---|---|
| UI | Jetpack Compose for Desktop 1.6.x + Material 3 |
| 平台 | Kotlin Multiplatform / JVM (JDK 17) |
| 数据库 | SQLite JDBC (Xerial) |
| 拼音 | Pinyin4j |
| 序列化 | kotlinx.serialization-json |
| 异步 | Kotlin Coroutines + Flow |
| 构建 | Gradle Kotlin DSL + Version Catalog |

## 项目结构

```
ShiQuanDesktop/
├── database/
│   └── poetry.db.zip          # 离线数据库压缩包（Git LFS）
├── src/jvmMain/
│   ├── resources/
│   │   └── logback.xml
│   └── kotlin/com/palemoky/shiquan/
│       ├── Main.kt                           # 入口：侧边栏导航 + 窗口居中
│       ├── data/
│       │   ├── api/                          # 数据模型 + 统一数据访问层
│       │   └── local/                        # SQLite 本地查询 + 拼音工具
│       └── ui/
│           ├── theme/                        # M3 主题 + 中国传统色
│           ├── components/                   # PoemCard / PoemDetailPage / 瀑布流 / 芯片
│           ├── screen/                       # RandomScreen / SearchScreen / BrowseScreen
│           └── viewmodel/                    # AppVM / RandomVM / SearchVM
├── build.gradle.kts
├── gradle/libs.versions.toml
└── README.md
```

## 构建与运行

```bash
./gradlew run          # 开发运行
./gradlew packageDmg   # 打包 macOS dmg
./gradlew packageMsi   # 打包 Windows msi
./gradlew packageDeb   # 打包 Linux deb
```

### 离线数据库

由于数据库文件较大（195MB），仓库中以 **10 个分片** 存储（每个 ≤20MB），使用前需先合并再解压：

```bash
cd ShiQuanDesktop

# 1. 合并分片为完整 zip 文件
cat database/poetry.db.zip.part_* > database/poetry.db.zip

# 2. 解压到 database/ 目录
unzip database/poetry.db.zip -d database/

# 3.（可选）删除 zip 文件，只保留 .db
rm database/poetry.db.zip
```

应用首次启动时会自动将 `database/poetry.db` 复制到 `~/.shiquan/poetry.db`，后续直接读取。

## 架构

```
侧边栏导航 + 主内容区：

Sidebar ─┬─ 随机诗词  ─> RandomViewModel ─> LocalPoetryDb.random()
          ├─ 全文检索  ─> SearchViewModel  ─> LocalPoetryDb.search()
          └─ 分类浏览  ─> AppViewModel     ─> LocalPoetryDb.searchByCategory()

数据流：Screen (Composable) ─> ViewModel (StateFlow) ─> LocalPoetryDb (SQLite JDBC)
```

数据源自开源项目 [chinese-poetry](https://github.com/chinese-poetry/chinese-poetry)。
