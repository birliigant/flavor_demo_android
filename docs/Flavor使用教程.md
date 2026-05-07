# Flavor 使用教程

这份文档适合第一次真正动手配 Android Flavor 的时候看。

它会按下面这个顺序讲：

1. 先在 `build.gradle.kts` 里定义 Flavor
2. 再建立 `src/dev`、`src/free` 这类目录
3. 把代码、资源、配置分别放到对应目录
4. 在主代码里统一读取
5. 用命令行编译不同 Variant

---

## 1. 先理解这套示例要做什么

当前项目有两个 Flavor 维度：

- `environment`
  - `dev`
  - `prod`
- `channel`
  - `free`
  - `premium`

还有一个 `Build Type`：

- `debug`
- `release`

所以一个完整 Variant 的名字会长成：

- `devFreeDebug`
- `devPremiumDebug`
- `prodFreeDebug`
- `prodPremiumDebug`

可以先把它理解成：

`Variant = environment + channel + buildType`

---

## 2. Gradle 里怎么配置 Flavor

当前项目的核心配置在 [app/build.gradle.kts](/Users/birliigant/code/android/flavor_study/app/build.gradle.kts:1)。

最关键的是这几部分：

```kotlin
android {
    flavorDimensions += listOf("environment", "channel")

    productFlavors {
        create("dev") {
            dimension = "environment"
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"
            buildConfigField("String", "ENVIRONMENT_NAME", "\"dev\"")
        }
        create("prod") {
            dimension = "environment"
            buildConfigField("String", "ENVIRONMENT_NAME", "\"prod\"")
        }
        create("free") {
            dimension = "channel"
            applicationIdSuffix = ".free"
            versionNameSuffix = "-free"
            buildConfigField("String", "CHANNEL_NAME", "\"free\"")
        }
        create("premium") {
            dimension = "channel"
            applicationIdSuffix = ".premium"
            versionNameSuffix = "-premium"
            buildConfigField("String", "CHANNEL_NAME", "\"premium\"")
        }
    }

    buildFeatures {
        buildConfig = true
    }
}
```

这里建议重点看懂 5 件事：

- `flavorDimensions`
  - 定义有几个维度
- `productFlavors`
  - 定义每个维度里的具体 Flavor
- `dimension = "environment"`
  - 指定这个 Flavor 属于哪个维度
- `applicationIdSuffix`
  - 让不同变体可以同时安装
- `buildConfigField`
  - 给代码生成当前 Variant 专属常量

---

## 3. Flavor 目录怎么建

Android Flavor 的目录结构本质上就是 `source set`。

当前项目里已经有这些目录：

```text
app/src/
├── main/
├── dev/
├── prod/
├── free/
├── premium/
├── devFree/
├── androidTest/
└── test/
```

它们的含义分别是：

- `main`
  - 所有 Variant 公共代码和公共资源
- `dev`
  - 所有 `dev` 环境共用的代码和资源
- `prod`
  - 所有 `prod` 环境共用的代码和资源
- `free`
  - 所有 `free` 渠道共用的代码和资源
- `premium`
  - 所有 `premium` 渠道共用的代码和资源
- `devFree`
  - 只给 `devFree` 这个组合 Variant 使用

---

## 4. 每个目录里通常放什么

### 4.1 `main` 放公共实现

例如：

- [app/src/main/java/com/birliigant/flavor_study/MainActivity.kt](/Users/birliigant/code/android/flavor_study/app/src/main/java/com/birliigant/flavor_study/MainActivity.kt:1)
- [app/src/main/res/layout/activity_main.xml](/Users/birliigant/code/android/flavor_study/app/src/main/res/layout/activity_main.xml:1)
- [app/src/main/AndroidManifest.xml](/Users/birliigant/code/android/flavor_study/app/src/main/AndroidManifest.xml:1)

这里放的是：

- 主页面
- 公共布局
- 公共 Manifest
- 所有 Variant 都要用的资源

### 4.2 `dev` / `prod` 放环境差异

例如：

- [app/src/dev/java/com/birliigant/flavor_study/EnvironmentFlavor.kt](/Users/birliigant/code/android/flavor_study/app/src/dev/java/com/birliigant/flavor_study/EnvironmentFlavor.kt:1)
- [app/src/prod/java/com/birliigant/flavor_study/EnvironmentFlavor.kt](/Users/birliigant/code/android/flavor_study/app/src/prod/java/com/birliigant/flavor_study/EnvironmentFlavor.kt:1)
- [app/src/dev/res/values/strings.xml](/Users/birliigant/code/android/flavor_study/app/src/dev/res/values/strings.xml:1)
- [app/src/prod/res/values/strings.xml](/Users/birliigant/code/android/flavor_study/app/src/prod/res/values/strings.xml:1)

这里适合放：

- 不同环境下同名类的不同实现
- 测试环境和正式环境的文案差异
- 环境级颜色、图片、图标背景

### 4.3 `free` / `premium` 放渠道差异

例如：

- [app/src/free/java/com/birliigant/flavor_study/ChannelFlavor.kt](/Users/birliigant/code/android/flavor_study/app/src/free/java/com/birliigant/flavor_study/ChannelFlavor.kt:1)
- [app/src/premium/java/com/birliigant/flavor_study/ChannelFlavor.kt](/Users/birliigant/code/android/flavor_study/app/src/premium/java/com/birliigant/flavor_study/ChannelFlavor.kt:1)
- [app/src/free/res/values/strings.xml](/Users/birliigant/code/android/flavor_study/app/src/free/res/values/strings.xml:1)
- [app/src/premium/res/values/strings.xml](/Users/birliigant/code/android/flavor_study/app/src/premium/res/values/strings.xml:1)

这里适合放：

- 渠道文案
- 渠道图标前景
- 渠道引导页文字
- 渠道品牌色

### 4.4 `devFree` 这种组合目录放“只属于某个组合”的差异

例如：

- [app/src/devFree/res/values/strings.xml](/Users/birliigant/code/android/flavor_study/app/src/devFree/res/values/strings.xml:1)

这类目录最适合处理：

- 某个环境和某个渠道组合在一起时才需要的特殊值
- 比如 `dev + free` 才显示的实验文案

---

## 5. 同名类怎么切换

当前项目里，环境类就是最直接的例子：

- `src/dev/java/.../EnvironmentFlavor.kt`
- `src/prod/java/.../EnvironmentFlavor.kt`

这两个类：

- 包名相同
- 类名相同
- 对外方法相同

主代码里并不需要写：

```kotlin
if (isDev) { ... } else { ... }
```

而是统一直接调用：

```kotlin
val environmentFlavor = EnvironmentFlavor().describe()
```

这一行就写在 [MainActivity.kt](/Users/birliigant/code/android/flavor_study/app/src/main/java/com/birliigant/flavor_study/MainActivity.kt:12)。

为什么能这样写？

因为当前编译只会把当前 Variant 对应的那套 source set 放进编译输入里。

比如：

- 编译 `devFreeDebug` 时，会看到 `src/dev/java` 里的 `EnvironmentFlavor`
- 编译 `prodPremiumDebug` 时，会看到 `src/prod/java` 里的 `EnvironmentFlavor`

---

## 6. 同名资源怎么覆盖

当前项目里很多资源都是同名覆盖，比如：

- `resource_owner_message`
- `environment_visual_badge`
- `channel_visual_badge`
- `ic_launcher_background`
- `ic_launcher_foreground`

主布局或主代码里只需要统一引用资源名：

```kotlin
getString(R.string.resource_owner_message)
getString(R.string.environment_visual_badge)
```

或者在 XML 里直接写：

```xml
android:background="@drawable/ic_launcher_background"
```

真正决定选中哪份资源的是当前 Variant 的资源合并优先级。

以 `devFreeDebug` 为例，可以近似理解为：

`src/devFree` > `src/dev` > `src/free` > `src/main`

所以：

- 如果 `devFree` 里有同名资源，优先用它
- 没有的话退到 `dev`
- 再退到 `free`
- 最后退到 `main`

---

## 7. 代码里怎么读取 Flavor 配置

当前项目主要演示了 3 种读取方式。

### 7.1 读取 `BuildConfig`

这是最常见的方式。

在 [MainActivity.kt](/Users/birliigant/code/android/flavor_study/app/src/main/java/com/birliigant/flavor_study/MainActivity.kt:15) 中直接读取：

```kotlin
BuildConfig.FLAVOR
BuildConfig.BUILD_TYPE
BuildConfig.APPLICATION_ID
BuildConfig.ENVIRONMENT_NAME
BuildConfig.CHANNEL_NAME
```

适合放在 `BuildConfig` 里的内容：

- 环境名
- 渠道名
- API Base URL
- 是否开启调试面板
- 是否启用实验功能

### 7.2 读取同名类

例如：

```kotlin
val environmentFlavor = EnvironmentFlavor().describe()
val channelFlavor = ChannelFlavor().describe()
```

适合这种方式的内容：

- 有一段实现逻辑真的不同
- 不只是一个字符串或布尔值

### 7.3 读取资源

例如：

```kotlin
getString(R.string.resource_owner_message)
getString(R.string.channel_visual_caption)
```

适合这种方式的内容：

- 文案
- 颜色
- 图标
- 插画
- 布局里直接消费的视觉资源

---

## 8. 如果后面要加 Manifest 配置，应该怎么读

虽然当前项目还没有真正加 Flavor 级 Manifest 文件，但如果后面加了：

- `src/dev/AndroidManifest.xml`
- `src/prod/AndroidManifest.xml`
- `src/free/AndroidManifest.xml`
- `src/premium/AndroidManifest.xml`

并在里面放了 `meta-data`，那么就可以在代码里读取：

```kotlin
val appInfo = packageManager.getApplicationInfo(
    packageName,
    android.content.pm.PackageManager.ApplicationInfoFlags.of(
        android.content.pm.PackageManager.GET_META_DATA.toLong()
    )
)

val bundle = appInfo.metaData
val appEnv = bundle?.getString("app_env").orEmpty()
```

这类配置更适合：

- Deep Link host
- SDK 渠道标记
- 组件开关
- 某些只在 Manifest 层生效的值

---

## 9. 推荐的目录组织方式

如果你自己新建一个类似项目，推荐按下面这个结构开始：

```text
app/src/
├── main/
│   ├── AndroidManifest.xml
│   ├── java/...
│   └── res/...
├── dev/
│   ├── java/...
│   └── res/...
├── prod/
│   ├── java/...
│   └── res/...
├── free/
│   ├── java/...
│   └── res/...
├── premium/
│   ├── java/...
│   └── res/...
└── devFree/
    └── res/...
```

一开始不要拆太细，够用就好：

- 公共内容先放 `main`
- 环境差异放 `dev/prod`
- 渠道差异放 `free/premium`
- 只有在组合差异真的存在时，才加 `devFree` 这种组合目录

---

## 10. 怎么查看当前项目有哪些 Source Set

最直接的命令：

```bash
./gradlew :app:sourceSets
```

这个命令很适合排查：

- 目录有没有写错
- 文件到底被哪个 source set 收进去了
- 某个 Variant 为什么没有选中你预期的文件

---

## 11. 怎么编译不同环境

### 11.1 编译单个 Debug Variant

```bash
./gradlew :app:assembleDevFreeDebug
./gradlew :app:assembleDevPremiumDebug
./gradlew :app:assembleProdFreeDebug
./gradlew :app:assembleProdPremiumDebug
```

### 11.2 编译单个 Release Variant

```bash
./gradlew :app:assembleDevFreeRelease
./gradlew :app:assembleDevPremiumRelease
./gradlew :app:assembleProdFreeRelease
./gradlew :app:assembleProdPremiumRelease
```

### 11.3 一次编译多个常用 Variant

```bash
./gradlew :app:assembleDevFreeDebug :app:assembleProdPremiumDebug
```

### 11.4 编译整个 app 的所有变体

```bash
./gradlew :app:assemble
```

如果你只是学习 Flavor，通常先编下面这两个就够了：

```bash
./gradlew :app:assembleDevFreeDebug
./gradlew :app:assembleProdPremiumDebug
```

因为这两个最容易看出差异。

---

## 12. APK 会输出到哪里

一般会在：

```text
app/build/outputs/apk/
```

下面按 Flavor 和 Build Type 分目录输出。

例如：

- `app/build/outputs/apk/devFree/debug/`
- `app/build/outputs/apk/prodPremium/debug/`

---

## 13. Android Studio 里怎么切换

如果不用命令行，也可以直接在 Android Studio 的 `Build Variants` 面板里切换：

- `devFreeDebug`
- `devPremiumDebug`
- `prodFreeDebug`
- `prodPremiumDebug`

切换后重新运行应用，就能看到：

- 首页 hero 视觉变化
- 渠道 chip 变化
- 桌面图标变化
- `BuildConfig` 展示值变化
- 同名类输出变化
- 同名资源输出变化

---

## 14. 一套最实用的读取规则

如果你在真实项目里犹豫“这个差异到底该放哪”，可以先用这套简单规则：

- 只是常量配置：放 `BuildConfig`
- 只是文案、颜色、图标：放 `res`
- 真的有不同逻辑实现：放 Flavor 源码目录
- 只和 Manifest 组件声明相关：放 Flavor Manifest 或 `manifestPlaceholders`

这套规则足够覆盖大多数多环境/多渠道场景。

---

## 15. 用这份项目最推荐的练习顺序

1. 先看 [app/build.gradle.kts](/Users/birliigant/code/android/flavor_study/app/build.gradle.kts:1)，理解两个维度怎么定义。
2. 再看 `app/src/main`、`app/src/dev`、`app/src/free` 这些目录，理解文件怎么分层。
3. 接着看 [MainActivity.kt](/Users/birliigant/code/android/flavor_study/app/src/main/java/com/birliigant/flavor_study/MainActivity.kt:1)，理解主代码怎么统一读取。
4. 然后执行 `./gradlew :app:assembleDevFreeDebug` 和 `./gradlew :app:assembleProdPremiumDebug`。
5. 最后安装运行，对比首页视觉、桌面图标、文案和配置输出。

这样从“配置 -> 目录 -> 读取 -> 编译 -> 结果”会最顺。
