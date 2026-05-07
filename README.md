# Flavor Study

一个最小但完整的 Android Flavor 示例项目，用来体验和理解：

- 多环境：`dev` / `prod`
- 多渠道：`free` / `premium`
- 同名类如何在不同 Flavor 下自动切换
- 同名资源如何按 Source Set 优先级自动覆盖
- `BuildConfig`、`Manifest`、依赖配置如何跟着 Variant 一起变化

这个项目的目标不是做业务功能，而是把 Flavor 这套机制拆开给你看清楚，并且尽量贴近真实工程实践。

## 文档入口

- [文档首页](/Users/birliigant/code/android/flavor_study/docs/index.md:1)
- [Flavor使用教程](/Users/birliigant/code/android/flavor_study/docs/Flavor使用教程.md:1)
- [Variant速查](/Users/birliigant/code/android/flavor_study/docs/Variant速查.md:1)
- [Flavor原理](/Users/birliigant/code/android/flavor_study/docs/Flavor原理.md:1)
- [Flavor依赖关系图](/Users/birliigant/code/android/flavor_study/docs/Flavor依赖关系图.md:1)
- [Manifest合并示例](/Users/birliigant/code/android/flavor_study/docs/Manifest合并示例.md:1)
- [BuildConfig与manifestPlaceholders示例](/Users/birliigant/code/android/flavor_study/docs/BuildConfig与manifestPlaceholders示例.md:1)
- [多渠道图标与文案隔离示例](/Users/birliigant/code/android/flavor_study/docs/多渠道图标与文案隔离示例.md:1)
- [真实项目中的Flavor拆分建议](/Users/birliigant/code/android/flavor_study/docs/真实项目中的Flavor拆分建议.md:1)

## 项目亮点

这个示例项目不是只写了 `productFlavors` 就结束，而是同时演示了几层不同能力：

- Flavor 维度设计
- Variant 组合
- 同名类切换
- 同名资源覆盖
- 组合 Source Set 优先级
- `BuildConfig` 编译期常量
- 首页海报式视觉对比
- 启动图标的 Flavor 级覆盖
- 文档化的 Manifest / 依赖 / 配置扩展思路

如果你想按“从配置到编译”的顺序上手，建议先看
[docs/Flavor使用教程.md](/Users/birliigant/code/android/flavor_study/docs/Flavor使用教程.md:1)。

你可以把它理解成一个“可以跑起来的 Flavor 学习沙盒”。

## Flavor 设计

当前项目在 [app/build.gradle.kts](/Users/birliigant/code/android/flavor_study/app/build.gradle.kts:22) 中定义了两个 Flavor 维度：

- `environment`
  - `dev`
  - `prod`
- `channel`
  - `free`
  - `premium`

Build Type 当前主要有：

- `debug`
- `release`

因此理论上会形成 8 个 Variant，其中最常用的 4 个 Debug Variant 是：

- `devFreeDebug`
- `devPremiumDebug`
- `prodFreeDebug`
- `prodPremiumDebug`

对应关系：

- `dev / prod` 决定环境
- `free / premium` 决定渠道
- `debug / release` 决定构建类型

## 这个项目演示了什么

### 1. 同名类切换

环境类：

- [EnvironmentFlavor.kt](/Users/birliigant/code/android/flavor_study/app/src/dev/java/com/birliigant/flavor_study/EnvironmentFlavor.kt:1)
- [EnvironmentFlavor.kt](/Users/birliigant/code/android/flavor_study/app/src/prod/java/com/birliigant/flavor_study/EnvironmentFlavor.kt:1)

这两个类：

- 包名相同
- 类名相同
- 实现不同

当你构建 `dev...` 变体时，只会编译 `src/dev/java` 中的版本；
构建 `prod...` 时，只会编译 `src/prod/java` 中的版本。

渠道类同理：

- [ChannelFlavor.kt](/Users/birliigant/code/android/flavor_study/app/src/free/java/com/birliigant/flavor_study/ChannelFlavor.kt:1)
- [ChannelFlavor.kt](/Users/birliigant/code/android/flavor_study/app/src/premium/java/com/birliigant/flavor_study/ChannelFlavor.kt:1)

### 2. 同名资源覆盖

这个项目里有两个重点资源示例：

- `string/resource_owner_message`
- `color/flavor_badge_color`

它们分别分布在：

- `src/main/res`
- `src/dev/res`
- `src/prod/res`
- `src/free/res`
- `src/premium/res`
- `src/devFree/res`

这样你在切换 Variant 时，可以直接看到资源到底来自哪一层。

### 2.1 更直观的视觉差异

当前项目已经不只是用纯文本显示区别了，而是同时做了两层可视化对比：

- 应用内首页 hero 海报
  - `dev / prod` 改变整张海报的氛围色和环境 badge
  - `free / premium` 改变渠道 chip、右侧图形块和卡片风格
- 启动图标
  - `dev / prod` 覆盖 `ic_launcher_background`
  - `free / premium` 覆盖 `ic_launcher_foreground`

也就是说，切换 Variant 后，你不止能在页面文字里看到差异，桌面图标和首页第一屏都会明显变化。

### 3. 组合 Source Set

项目里专门加了：

- `app/src/devFree/`

它用来演示：

- 组合 Flavor Source Set 可以高于单独的 `dev` 和 `free`
- 某些差异不必硬塞进公共 `dev` 或 `free`

这在真实项目里很适合处理少量“只出现在某个特定组合中的差异”。

### 4. BuildConfig 差异

当前项目已经使用了：

- `buildConfigField("String", "ENVIRONMENT_NAME", ...)`
- `buildConfigField("String", "CHANNEL_NAME", ...)`

所以主页面可以直接显示：

- `BuildConfig.FLAVOR`
- `BuildConfig.APPLICATION_ID`
- `BuildConfig.ENVIRONMENT_NAME`
- `BuildConfig.CHANNEL_NAME`

## 目录结构

核心目录如下：

```text
app/src/main/
app/src/dev/
app/src/prod/
app/src/free/
app/src/premium/
app/src/devFree/
docs/
```

它们的职责可以这样理解：

- `main`
  - 所有 Variant 共享的基础代码、布局、主题、通用资源
- `dev`
  - 开发环境差异
- `prod`
  - 生产环境差异
- `free`
  - 免费渠道差异
- `premium`
  - 付费渠道差异
- `devFree`
  - `dev + free` 组合专属差异
- `docs`
  - 本项目所有说明文档

## Source Set 优先级怎么理解

### `devFreeDebug`

可以近似理解为：

```text
src/devFree > src/debug > src/dev > src/free > src/main
```

因此：

- 同名资源优先取 `src/devFree`
- 如果组合层没有，再退到 `src/dev`
- 再退到 `src/free`
- 最后退到 `src/main`

### `prodPremiumDebug`

因为当前项目没有 `src/prodPremium`，所以近似可以理解为：

```text
src/debug > src/prod > src/premium > src/main
```

又因为 `flavorDimensions` 中：

```kotlin
listOf("environment", "channel")
```

`environment` 在前，所以环境层优先级高于渠道层。

## 页面运行后能看到什么

启动应用后，首页会直接显示：

- 当前 `FLAVOR`
- 当前 `BUILD_TYPE`
- 当前 `APPLICATION_ID`
- 当前 `ENVIRONMENT_NAME`
- 当前 `CHANNEL_NAME`
- 不同环境下的整张 hero 海报风格
- 不同渠道下的 chip 和右侧 poster 图形
- 环境类来自哪个 Source Set
- 渠道类来自哪个 Source Set
- 同名资源最终来自哪个 Source Set

所以它不是“隐式演示”，而是把编译结果直接显示出来。

## Android Studio 中如何切换 Flavor

打开：

- `View > Tool Windows > Build Variants`

然后把 `app` 模块切换成：

- `devFreeDebug`
- `devPremiumDebug`
- `prodFreeDebug`
- `prodPremiumDebug`

推荐观察方式：

- 看环境差异：`devFreeDebug` vs `prodFreeDebug`
- 看渠道差异：`devFreeDebug` vs `devPremiumDebug`
- 看组合效果：四个都跑一遍

如果你已经把四个变体都安装到设备上，还可以直接从桌面图标观察：

- `dev` 和 `prod` 背景风格不同
- `free` 和 `premium` 前景图形不同

## 命令行构建

### 构建单个 Debug Variant

```bash
./gradlew :app:assembleDevFreeDebug
./gradlew :app:assembleDevPremiumDebug
./gradlew :app:assembleProdFreeDebug
./gradlew :app:assembleProdPremiumDebug
```

### 一次构建全部 Debug Variant

```bash
./gradlew :app:assembleDebug
```

### 一次构建全部 Variant

```bash
./gradlew :app:assemble
```

### 查看 Source Set 解析结果

```bash
./gradlew :app:sourceSets
```

这个命令很适合确认：

- Gradle 识别到了哪些 Flavor Source Set
- 是否存在组合 Source Set
- 你的目录命名是否被正确解析

## 安装到设备或模拟器

如果已经有可用设备或模拟器，可以直接安装：

```bash
./gradlew :app:installDevFreeDebug
./gradlew :app:installDevPremiumDebug
./gradlew :app:installProdFreeDebug
./gradlew :app:installProdPremiumDebug
```

## APK 输出目录

典型输出目录：

```text
app/build/outputs/apk/devFree/debug/
app/build/outputs/apk/devPremium/debug/
app/build/outputs/apk/prodFree/debug/
app/build/outputs/apk/prodPremium/debug/
```

例如：

- `app/build/outputs/apk/devFree/debug/app-dev-free-debug.apk`
- `app/build/outputs/apk/prodPremium/debug/app-prod-premium-debug.apk`

## 当前包名和版本名的变化

当前配置里有这些后缀：

- `dev`
  - `applicationIdSuffix = ".dev"`
  - `versionNameSuffix = "-dev"`
- `free`
  - `applicationIdSuffix = ".free"`
  - `versionNameSuffix = "-free"`
- `premium`
  - `applicationIdSuffix = ".premium"`
  - `versionNameSuffix = "-premium"`

因此：

- `devFreeDebug`
  - `APPLICATION_ID = com.birliigant.flavor_study.dev.free`
  - `VERSION_NAME = 1.0-dev-free`
- `devPremiumDebug`
  - `APPLICATION_ID = com.birliigant.flavor_study.dev.premium`
  - `VERSION_NAME = 1.0-dev-premium`
- `prodFreeDebug`
  - `APPLICATION_ID = com.birliigant.flavor_study.free`
  - `VERSION_NAME = 1.0-free`
- `prodPremiumDebug`
  - `APPLICATION_ID = com.birliigant.flavor_study.premium`
  - `VERSION_NAME = 1.0-premium`

## 推荐测试顺序

第一次体验时，推荐按这个顺序：

1. 运行 `devFreeDebug`
2. 看首页展示的 `FLAVOR`、`APPLICATION_ID` 和资源来源
3. 切到 `devPremiumDebug`，观察渠道类和渠道资源变化
4. 切到 `prodFreeDebug`，观察环境类和环境资源变化
5. 切到 `prodPremiumDebug`，观察生产环境和 premium 的组合效果

如果你想更快看出差异，建议把 `devFreeDebug` 和 `prodPremiumDebug` 同时装到设备上：

- 桌面图标就已经不同
- 打开后的首屏海报也会明显不同

## 这个项目更适合怎么学

如果你是第一次接触 Flavor，推荐：

1. 先跑起来
2. 再看 `Variant速查`
3. 再看 `Flavor原理`
4. 再看 `Flavor依赖关系图`
5. 最后看 Manifest / BuildConfig / 多渠道资源隔离这些扩展文档

这样学习路径会更顺。

## 文档地图

### 项目入口

- [README.md](/Users/birliigant/code/android/flavor_study/README.md:1)

### 快速上手

- [docs/Variant速查.md](/Users/birliigant/code/android/flavor_study/docs/Variant速查.md:1)

### 理解原理

- [docs/Flavor原理.md](/Users/birliigant/code/android/flavor_study/docs/Flavor原理.md:1)
- [docs/Flavor依赖关系图.md](/Users/birliigant/code/android/flavor_study/docs/Flavor依赖关系图.md:1)

### 真实项目扩展

- [docs/Manifest合并示例.md](/Users/birliigant/code/android/flavor_study/docs/Manifest合并示例.md:1)
- [docs/BuildConfig与manifestPlaceholders示例.md](/Users/birliigant/code/android/flavor_study/docs/BuildConfig与manifestPlaceholders示例.md:1)
- [docs/多渠道图标与文案隔离示例.md](/Users/birliigant/code/android/flavor_study/docs/多渠道图标与文案隔离示例.md:1)
- [docs/真实项目中的Flavor拆分建议.md](/Users/birliigant/code/android/flavor_study/docs/真实项目中的Flavor拆分建议.md:1)

## 当前项目最重要的结论

你可以把这个项目最终总结成三句话：

1. Flavor 的本质不是复制文件进 `main`，而是按 Variant 组合一套独立编译视图。
2. 资源差异优先用 `res/` 目录解决，配置差异优先用 `BuildConfig` 和 Manifest 解决，逻辑差异再用 Flavor 源码目录。
3. 真实项目做 Flavor 的关键不是“拆得越多越好”，而是“用最少的维度表达最稳定的差异”。
