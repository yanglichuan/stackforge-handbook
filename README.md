# 全栈工坊

一台不用联网的全栈手册。22 门语言、6 条轨道、对照实验、测验、技术栈配方和术语词典都在本地，经验、收藏和主题会留下来。

## 界面

| 工坊 | 语言图鉴 |
| --- | --- |
| ![工坊](docs/screenshots/01-home.png) | ![语言图鉴](docs/screenshots/02-atlas.png) |

| Kotlin | 对照实验 |
| --- | --- |
| ![Kotlin](docs/screenshots/03-kotlin.png) | ![对照实验](docs/screenshots/04-lab.png) |

| 测验 | 配方 | 我的锻炉 |
| --- | --- | --- |
| ![测验](docs/screenshots/05-quiz.png) | ![配方](docs/screenshots/06-recipe.png) | ![我的锻炉](docs/screenshots/07-profile.png) |

## 能做什么

- **工坊**：段位和经验、每日语言锻造、下一篇课文、六条轨道和今日语言架。认错可以重试，认对只记一次经验。
- **图鉴**：Kotlin、Java、Python、JavaScript、TypeScript、Go、Rust、Swift、C、C++、C#、PHP、Ruby、SQL、Dart、Scala、Elixir、Zig、Bash、Haskell、Lua、R。可以按家族筛选、搜索、收藏。
- **轨道**：前端、后端契约、数据、移动端、交付、架构判断。每篇有讲解、代码和可以抄走的一句。
- **实验室**：八门语言并排看变量、函数、循环、空值、错误和列表；12 道测验有连对记录；六种场景给出界面、服务、数据和交付的配法；词典可搜。
- **我的锻炉**：进度、收藏、深浅色和触感。重置只清学习记录。

段位从学徒到架构师。课文、测验和每日锻造的经验都只会入账一次。

## 运行

```bash
./gradlew testDebugUnitTest assembleDebug
```

Debug 包名是 `com.stackforge.handbook.debug`。需要已安装的 Android SDK、Java 17。`minSdk` 26，`compileSdk` / `targetSdk` 35。

## 结构

界面是 Jetpack Compose 和 Material 3。学习记录走 DataStore，奖励规则是纯函数，目录是本地静态数据。导航分成工坊、图鉴、实验、我的，语言和轨道从这里再进去。
