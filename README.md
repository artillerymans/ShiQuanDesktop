# ShiQuan 诗泉 — 中国古典诗词桌面应用

基于 [诗泉 API](https://poetry.palemoky.com/) 的桌面客户端，技术栈 **Jetpack Compose for Desktop + Kotlin**。

## 功能

- 随机诗词推荐，支持按作者 / 朝代 / 体裁筛选
- 全文检索（关键词 ≥ 3 字）
- 朝代 / 体裁 / 诗人 三维度分类浏览
- 简体中文 ↔ 繁体中文 一键切换
- 收录规模统计展示

## 技术栈

| 层 | 技术 |
|---|---|
| UI | Jetpack Compose for Desktop 1.6.x + Material 3 |
| 平台 | Kotlin Multiplatform / JVM (JDK 17) |
| 网络 | Ktor Client (CIO) + kotlinx.serialization |
| 异步 | Kotlin Coroutines + Flow |
| 构建 | Gradle Kotlin DSL + Version Catalog |

## 构建

```bash
./gradlew run          # 开发运行
./gradlew packageDeb   # 打包 Linux deb
./gradlew packageDmg   # 打包 macOS dmg
./gradlew packageMsi   # 打包 Windows msi
```

## 架构

```
MVVM 单窗口多页面：
Navigation ─> Screen (Composable) ─> ViewModel (StateFlow) ─> Repository ─> KtorClient ─> API
```

数据源自开源项目 [chinese-poetry](https://github.com/chinese-poetry/chinese-poetry)。
