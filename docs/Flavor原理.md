# Flavor 原理

这份文档讲的是 Android Gradle Plugin 中 Flavor 的工作原理，并结合当前项目
`/Users/birliigant/code/android/flavor_study`
来说明它在代码、资源、Manifest、BuildConfig 和依赖上的实际表现。

如果只看一句话，Flavor 的本质是：

**Gradle 不会把不同环境的文件“复制到 main 里”，而是为每个构建变体动态拼出一套独立的源码集、资源集、Manifest 和依赖图，然后只编译这一套。**

---

## 1. 先建立几个核心概念

### 1.1 Build Type

`debug`、`release` 这种叫 Build Type。

它一般决定：

- 是否可调试
- 是否混淆
- 签名方式
- 调试相关开关

### 1.2 Product Flavor

`dev`、`prod`、`free`、`premium` 这种叫 Product Flavor。

它一般决定：

- 环境差异
- 渠道差异
- 包名后缀
- 版本名后缀
- API 地址
- 不同资源、不同图标、不同文案
- 不同首页视觉和品牌表现

### 1.3 Flavor Dimension

当 Flavor 不止一类时，需要用 Dimension 来分组。

当前项目在 [app/build.gradle.kts](/Users/birliigant/code/android/flavor_study/app/build.gradle.kts:22) 里定义了两个维度：

```kotlin
flavorDimensions += listOf("environment", "channel")
```

对应 Flavor 是：

- `environment`
  - `dev`
  - `prod`
- `channel`
  - `free`
  - `premium`

### 1.4 Variant

Variant 是最终真正参与构建的对象。

它由下面几部分组合而成：

- 1 个 Build Type
- 每个 Flavor Dimension 中各选 1 个 Flavor

所以当前项目会形成这些主要 Debug Variant：

- `devFreeDebug`
- `devPremiumDebug`
- `prodFreeDebug`
- `prodPremiumDebug`

这也是你在 Android Studio 的 Build Variants 面板里切换的真正对象。

---

## 2. Flavor 到底是怎么“切环境”的

很多人第一次接触 Flavor 时，会把它理解成：

“构建时把 `src/dev` 或 `src/prod` 的文件复制进 `src/main`，再一起编译。”

这其实不准确。

更准确的理解是：

1. Gradle 先根据你选择的 Variant，推导出本次构建应该使用哪些 Source Set。
2. 然后把这些 Source Set 组成一个有优先级的输入集合。
3. Java/Kotlin 编译、资源合并、Manifest 合并、依赖解析都基于这个集合进行。
4. 最终产物里只包含当前 Variant 需要的内容。

所以它不是“改写 main”，而是“按 Variant 建立一个临时的编译视图”。

---

## 3. 当前项目中的 Flavor 配置是怎么生成 Variant 的

项目配置在 [app/build.gradle.kts](/Users/birliigant/code/android/flavor_study/app/build.gradle.kts:24)：

```kotlin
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
```

Gradle 会做笛卡尔积组合：

```text
environment: dev, prod
channel: free, premium
buildType: debug, release
```

因此理论上会生成 8 个 Variant：

- `devFreeDebug`
- `devFreeRelease`
- `devPremiumDebug`
- `devPremiumRelease`
- `prodFreeDebug`
- `prodFreeRelease`
- `prodPremiumDebug`
- `prodPremiumRelease`

---

## 4. Source Set 是 Flavor 能工作的基础

Flavor 的核心依赖于 Source Set。

在这个项目里，你已经有这些关键目录：

```text
app/src/main/
app/src/dev/
app/src/prod/
app/src/free/
app/src/premium/
app/src/devFree/
```

可以把它理解成：

- `main`：所有 Variant 的公共基础层
- `dev` / `prod`：环境层
- `free` / `premium`：渠道层
- `devFree`：指定组合层

Gradle 在构建 `devFreeDebug` 时，不会只看 `src/main`，而是会同时看：

```text
src/devFree
src/debug
src/dev
src/free
src/main
```

构建 `prodPremiumDebug` 时，则会看：

```text
src/prodPremium
src/debug
src/prod
src/premium
src/main
```

虽然当前项目没有 `src/prodPremium/`，但 Gradle 仍然会认为这个 Source Set 是合法位置；
只是目录不存在，所以它不会提供额外文件。

---

## 5. 为什么同名类可以切换

当前项目里有两个同名环境类：

- [app/src/dev/java/com/birliigant/flavor_study/EnvironmentFlavor.kt](/Users/birliigant/code/android/flavor_study/app/src/dev/java/com/birliigant/flavor_study/EnvironmentFlavor.kt:1)
- [app/src/prod/java/com/birliigant/flavor_study/EnvironmentFlavor.kt](/Users/birliigant/code/android/flavor_study/app/src/prod/java/com/birliigant/flavor_study/EnvironmentFlavor.kt:1)

它们的包名和类名都相同：

```kotlin
package com.birliigant.flavor_study

class EnvironmentFlavor
```

之所以不会冲突，是因为同一次构建只会选择一个环境 Flavor：

- 构建 `dev...` 时，只会把 `src/dev/java` 纳入本次编译
- 构建 `prod...` 时，只会把 `src/prod/java` 纳入本次编译

换句话说，`dev` 和 `prod` 并不是“同时存在于当前 Variant 的同一层候选集合里”。

所以业务代码 [MainActivity.kt](/Users/birliigant/code/android/flavor_study/app/src/main/java/com/birliigant/flavor_study/MainActivity.kt:13) 只需要写：

```kotlin
val environmentFlavor = EnvironmentFlavor().describe()
```

它不关心当前到底是 `dev` 还是 `prod`，因为编译当前 Variant 时，类路径里只会有一个 `EnvironmentFlavor`。

同理，渠道类也一样：

- [app/src/free/java/com/birliigant/flavor_study/ChannelFlavor.kt](/Users/birliigant/code/android/flavor_study/app/src/free/java/com/birliigant/flavor_study/ChannelFlavor.kt:1)
- [app/src/premium/java/com/birliigant/flavor_study/ChannelFlavor.kt](/Users/birliigant/code/android/flavor_study/app/src/premium/java/com/birliigant/flavor_study/ChannelFlavor.kt:1)

---

## 6. 为什么同名资源可以覆盖

资源的原理和类类似，但它不是“二选一编译类路径”，而是“多层合并，按优先级覆盖”。

项目中同名资源有：

- `string/resource_owner_message`
- `color/flavor_badge_color`
- `string/environment_visual_badge`
- `string/channel_visual_badge`
- `color/environment_gradient_start`
- `color/channel_scene_primary`

这些资源分布在：

- `src/main/res`
- `src/free/res`
- `src/premium/res`
- `src/dev/res`
- `src/prod/res`
- `src/devFree/res`

当你构建 `devFreeDebug` 时，资源优先级可以理解为：

```text
src/devFree > src/debug > src/dev > src/free > src/main
```

因此：

- 如果 `src/devFree/res` 里定义了 `resource_owner_message`，就直接用它
- 否则退到 `src/debug/res`
- 再退到 `src/dev/res`
- 再退到 `src/free/res`
- 最后才用 `src/main/res`

这套规则不只会影响普通字符串，也会影响当前项目里首屏视觉相关的资源。

例如首页布局 [activity_main.xml](/Users/birliigant/code/android/flavor_study/app/src/main/res/layout/activity_main.xml:14)
里会统一引用这些名字固定但来源可变的资源：

- `@string/environment_visual_badge`
- `@string/environment_visual_message`
- `@string/channel_visual_badge`
- `@string/channel_visual_caption`
- `@color/environment_gradient_start`
- `@color/environment_gradient_end`
- `@color/channel_scene_primary`
- `@color/channel_scene_secondary`

所以当你切换：

- `devFreeDebug`
- `prodPremiumDebug`

时，首屏 hero 海报、左侧环境 badge、右侧渠道 poster、底部资源 badge 都会一起变化。

这就是为什么当前项目里的：

- [app/src/devFree/res/values/strings.xml](/Users/birliigant/code/android/flavor_study/app/src/devFree/res/values/strings.xml:1)
- [app/src/devFree/res/values/colors.xml](/Users/birliigant/code/android/flavor_study/app/src/devFree/res/values/colors.xml:1)

会在 `devFreeDebug` 下覆盖掉 `dev`、`free` 和 `main` 中的同名资源。

而 `prodPremiumDebug` 因为没有 `src/prodPremium/res`，它的资源优先级实际表现为：

```text
src/debug > src/prod > src/premium > src/main
```

当前项目还有一个更贴近真实工程的资源例子：启动图标。

目前图标也是通过 Flavor Source Set 覆盖得到的：

- `dev / prod` 覆盖 `ic_launcher_background.xml`
- `free / premium` 覆盖 `ic_launcher_foreground.xml`

对应文件：

- [app/src/dev/res/drawable/ic_launcher_background.xml](/Users/birliigant/code/android/flavor_study/app/src/dev/res/drawable/ic_launcher_background.xml:1)
- [app/src/prod/res/drawable/ic_launcher_background.xml](/Users/birliigant/code/android/flavor_study/app/src/prod/res/drawable/ic_launcher_background.xml:1)
- [app/src/free/res/drawable/ic_launcher_foreground.xml](/Users/birliigant/code/android/flavor_study/app/src/free/res/drawable/ic_launcher_foreground.xml:1)
- [app/src/premium/res/drawable/ic_launcher_foreground.xml](/Users/birliigant/code/android/flavor_study/app/src/premium/res/drawable/ic_launcher_foreground.xml:1)

这说明资源覆盖不只适用于 `values/`，也适用于：

- `drawable/`
- `mipmap/`
- `layout/`

这里还能看到一个很重要的规则：

**Flavor 不是把多个资源文件夹混成一个目录，而是资源合并器在逻辑上合并多层输入，并按优先级决定最终值。**

---

## 7. 优先级为什么是这样的

AGP 在 Variant 合并时，通常遵循这样的思路：

1. Variant 专属 Source Set 优先级最高
2. Build Type 次之
3. Flavor 次之
4. `main` 最后

当有多个 Flavor Dimension 时，Flavor 之间也有顺序。

当前项目是：

```kotlin
flavorDimensions += listOf("environment", "channel")
```

这意味着 `environment` 的优先级高于 `channel`。

所以在没有组合目录时：

- `dev` 会压过 `free`
- `prod` 会压过 `premium`

因此 `prodPremiumDebug` 中，如果 `prod` 和 `premium` 都定义了同名资源，
最终优先会选 `prod`。

这也是为什么当前项目里 `prodPremiumDebug` 的 `resource_owner_message`
会来自 `src/prod/res`，而不是 `src/premium/res`。

---

## 8. Manifest 是怎么处理的

Manifest 不是简单替换，而是合并。

当前项目主 Manifest 在：

- [app/src/main/AndroidManifest.xml](/Users/birliigant/code/android/flavor_study/app/src/main/AndroidManifest.xml:1)

如果你后续新增：

- `src/dev/AndroidManifest.xml`
- `src/prod/AndroidManifest.xml`
- `src/free/AndroidManifest.xml`

那么 AGP 会按和 Variant 相同的优先级去做 Manifest Merger。

常见合并内容包括：

- `applicationId`
- `label`
- `meta-data`
- `provider`
- `activity`
- `manifestPlaceholders`

Flavor 中很常见的做法是：

- `dev` 使用测试环境的 `manifestPlaceholders`
- `prod` 使用正式环境的 `manifestPlaceholders`
- 不同渠道放不同 `meta-data`

如果后面把这些 Flavor Manifest 真的加进当前示例项目，最直观的展示方式不是只让它们停留在合并结果里，而是把最终 `meta-data` 或 Deep Link host 一起显示到首页。

这样切换 Variant 时，你就能同时看到：

- 代码实现差异
- 资源视觉差异
- BuildConfig 字段差异
- Manifest 合并结果差异

---

## 9. BuildConfig 是怎么处理的

当前项目在 Flavor 里定义了：

```kotlin
buildConfigField("String", "ENVIRONMENT_NAME", "\"dev\"")
buildConfigField("String", "CHANNEL_NAME", "\"free\"")
```

并打开了：

```kotlin
buildFeatures {
    buildConfig = true
}
```

这样 AGP 会为每个 Variant 生成独立的 `BuildConfig`。

例如：

- `devFreeDebug` 会生成自己的 `BuildConfig`
- `prodPremiumDebug` 也会生成自己的 `BuildConfig`

里面会包含当前变体专属的值，例如：

- `FLAVOR`
- `APPLICATION_ID`
- `VERSION_NAME`
- `ENVIRONMENT_NAME`
- `CHANNEL_NAME`

所以业务代码可以统一从 `BuildConfig` 读取当前环境信息，而不需要自己写一层运行时判断。

---

## 10. 依赖关系是怎么处理的

这是 Flavor 很关键的一部分。

### 10.1 先说结论

**依赖不是全项目一股脑共享，而是 AGP 会为不同 Source Set 和不同 Variant 自动生成对应的依赖配置。**

最常见的你已经在用的是：

- `implementation`
- `testImplementation`
- `androidTestImplementation`

但 Flavor 打开后，还会自动出现更多可用配置，例如：

- `devImplementation`
- `prodImplementation`
- `freeImplementation`
- `premiumImplementation`
- `devFreeImplementation`
- `prodPremiumImplementation`
- `debugImplementation`
- `releaseImplementation`

### 10.2 它们分别表示什么

可以这样理解：

- `implementation`
  - 所有 Variant 都依赖
- `devImplementation`
  - 只要环境是 `dev`，这个依赖就会进入 classpath
- `freeImplementation`
  - 只要渠道是 `free`，这个依赖就会进入 classpath
- `devFreeImplementation`
  - 只有 `devFree` 这个组合变体会用到
- `debugImplementation`
  - 所有 `debug` Variant 使用

### 10.3 Variant 的依赖是如何拼起来的

以 `devFreeDebug` 为例，它的编译类路径可以理解成会合并这些层次的依赖：

- `implementation`
- `debugImplementation`
- `devImplementation`
- `freeImplementation`
- `devFreeImplementation`

测试依赖也一样会有对应层次：

- `testImplementation`
- `testDevImplementation`
- `testFreeImplementation`
- `testDevFreeImplementation`

Android 测试同理：

- `androidTestImplementation`
- `androidTestDevImplementation`
- `androidTestFreeImplementation`
- `androidTestDevFreeImplementation`

### 10.4 为什么这样设计

因为不同 Variant 的代码不一定一样，所以它依赖的库也可能不一样。

例如：

- `devImplementation` 可以接入调试专用的网络抓包 SDK
- `prodImplementation` 可以换成正式上报 SDK
- `freeImplementation` 可以接广告 SDK
- `premiumImplementation` 可以不接广告 SDK

这正是 Flavor 在真实项目里特别有价值的地方。

---

## 11. 一个依赖示例

虽然当前项目还没有加 Flavor 专属依赖，但你完全可以这样写：

```kotlin
dependencies {
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    devImplementation("com.github.chuckerteam.chucker:library:4.0.0")
    prodImplementation("com.github.chuckerteam.chucker:library-no-op:4.0.0")

    freeImplementation("com.google.android.gms:play-services-ads:23.1.0")
}
```

这样构建时会产生这些效果：

- `dev...` 变体带调试抓包能力
- `prod...` 变体不带真实抓包实现
- `free...` 变体带广告 SDK
- `premium...` 变体不带广告 SDK

---

## 12. Flavor 和 main 的关系到底是什么

这是最容易误解的点。

### 12.1 不是覆盖 main 目录本身

Flavor 不会去修改 `src/main` 文件，也不会把 flavor 文件拷贝回 `main`。

`main` 仍然只是基础层。

### 12.2 是在构建时把 main 当作“公共底座”

你可以把一个 Variant 的构建视图理解成这样：

```text
Variant = main + buildType + selected flavors + optional combined flavor source set
```

以 `devFreeDebug` 为例：

```text
devFreeDebug = main + debug + dev + free + devFree
```

然后再按优先级解决冲突。

所以主业务代码之所以能直接调用：

- `EnvironmentFlavor`
- `ChannelFlavor`
- `R.string.resource_owner_message`

不是因为这些实现真的被复制进了 `main`，
而是因为当前 Variant 的编译输入里，已经逻辑上把它们拼好了。

---

## 13. 当前项目里哪些文件最能体现 Flavor 原理

如果你想对照代码理解，建议重点看这几处：

### 13.1 Flavor 声明

- [app/build.gradle.kts](/Users/birliigant/code/android/flavor_study/app/build.gradle.kts:22)

看点：

- `flavorDimensions`
- `productFlavors`
- `buildConfigField`
- `applicationIdSuffix`
- `versionNameSuffix`

### 13.2 主业务入口

- [app/src/main/java/com/birliigant/flavor_study/MainActivity.kt](/Users/birliigant/code/android/flavor_study/app/src/main/java/com/birliigant/flavor_study/MainActivity.kt:7)

看点：

- 主代码不区分具体环境
- 直接调用同名类
- 直接读取同名资源
- 直接读取 `BuildConfig`

### 13.3 环境同名类

- [app/src/dev/java/com/birliigant/flavor_study/EnvironmentFlavor.kt](/Users/birliigant/code/android/flavor_study/app/src/dev/java/com/birliigant/flavor_study/EnvironmentFlavor.kt:1)
- [app/src/prod/java/com/birliigant/flavor_study/EnvironmentFlavor.kt](/Users/birliigant/code/android/flavor_study/app/src/prod/java/com/birliigant/flavor_study/EnvironmentFlavor.kt:1)

### 13.4 渠道同名类

- [app/src/free/java/com/birliigant/flavor_study/ChannelFlavor.kt](/Users/birliigant/code/android/flavor_study/app/src/free/java/com/birliigant/flavor_study/ChannelFlavor.kt:1)
- [app/src/premium/java/com/birliigant/flavor_study/ChannelFlavor.kt](/Users/birliigant/code/android/flavor_study/app/src/premium/java/com/birliigant/flavor_study/ChannelFlavor.kt:1)

### 13.5 组合 Flavor 资源覆盖

- [app/src/devFree/res/values/strings.xml](/Users/birliigant/code/android/flavor_study/app/src/devFree/res/values/strings.xml:1)
- [app/src/devFree/res/values/colors.xml](/Users/birliigant/code/android/flavor_study/app/src/devFree/res/values/colors.xml:1)

### 13.6 首页视觉资源

- [app/src/main/res/layout/activity_main.xml](/Users/birliigant/code/android/flavor_study/app/src/main/res/layout/activity_main.xml:1)
- [app/src/main/res/values/colors.xml](/Users/birliigant/code/android/flavor_study/app/src/main/res/values/colors.xml:1)
- [app/src/dev/res/values/colors.xml](/Users/birliigant/code/android/flavor_study/app/src/dev/res/values/colors.xml:1)
- [app/src/prod/res/values/colors.xml](/Users/birliigant/code/android/flavor_study/app/src/prod/res/values/colors.xml:1)
- [app/src/free/res/values/colors.xml](/Users/birliigant/code/android/flavor_study/app/src/free/res/values/colors.xml:1)
- [app/src/premium/res/values/colors.xml](/Users/birliigant/code/android/flavor_study/app/src/premium/res/values/colors.xml:1)

### 13.7 启动图标资源覆盖

- [app/src/main/res/drawable/ic_launcher_background.xml](/Users/birliigant/code/android/flavor_study/app/src/main/res/drawable/ic_launcher_background.xml:1)
- [app/src/dev/res/drawable/ic_launcher_background.xml](/Users/birliigant/code/android/flavor_study/app/src/dev/res/drawable/ic_launcher_background.xml:1)
- [app/src/prod/res/drawable/ic_launcher_background.xml](/Users/birliigant/code/android/flavor_study/app/src/prod/res/drawable/ic_launcher_background.xml:1)
- [app/src/main/res/drawable/ic_launcher_foreground.xml](/Users/birliigant/code/android/flavor_study/app/src/main/res/drawable/ic_launcher_foreground.xml:1)
- [app/src/free/res/drawable/ic_launcher_foreground.xml](/Users/birliigant/code/android/flavor_study/app/src/free/res/drawable/ic_launcher_foreground.xml:1)
- [app/src/premium/res/drawable/ic_launcher_foreground.xml](/Users/birliigant/code/android/flavor_study/app/src/premium/res/drawable/ic_launcher_foreground.xml:1)

---

## 14. 真实项目里常见的 Flavor 用法

Flavor 通常会被用在这些场景：

- `dev` / `test` / `staging` / `prod`
- 国内渠道 / 海外渠道
- 免费版 / 付费版
- OEM 客户定制版
- 白标 App

常见隔离内容包括：

- API Base URL
- `google-services.json`
- App 名称
- 应用图标
- 启动图
- `meta-data`
- 广告 SDK
- 埋点 SDK
- 特定页面功能开关

---

## 15. 常见陷阱

### 15.1 在 `main` 和 Flavor 中放了同名类

如果 `main` 里已经有一个 `EnvironmentFlavor`，而 `dev` 里又放一个同包同名类，
这通常会导致重复类冲突，而不是像资源那样“自动覆盖”。

所以同名类的替换，一般发生在互斥的 Flavor Source Set 之间，
而不是 `main` 和 Flavor 之间直接同名替换。

### 15.2 忘记配置 Flavor Dimension

如果定义了多个 Flavor 却没有正确指定 `dimension`，Gradle 无法明确组合规则。

### 15.3 错把资源覆盖理解成类覆盖

资源是合并覆盖模型；
类更接近“当前 Variant 只编译一套选中的源码目录”。

### 15.4 依赖放错层级

如果一个依赖只应该出现在 `free`，却写成了 `implementation`，
那么 `premium` 也会带上它。

---

## 16. 用一句更工程化的话总结

Flavor 本质上是一种 **基于 Variant 的构建分层机制**：

- 用 Source Set 对代码和资源分层
- 用 Variant 把不同层按规则组合
- 用优先级解决同名资源冲突
- 用独立依赖配置控制不同 Variant 的 classpath

所以它非常适合做：

- 多环境
- 多渠道
- 多品牌
- 多客户定制

---

## 17. 回答你的几个关键问题

### 17.1 Flavor 的原理是什么

原理是：

**AGP 根据 Build Type + Flavor 组合生成 Variant，再为这个 Variant 建立独立的源码、资源、Manifest、BuildConfig 和依赖视图，并只编译这一套。**

### 17.2 怎么实现“编译时把不同环境代码/资源加入主环境”

准确地说，不是“加入主环境”，而是：

- `main` 作为公共基础层
- `dev/prod/free/premium/...` 作为差异层
- 构建某个 Variant 时，把这些层按规则组合成当前编译输入

### 17.3 怎么处理依赖关系

AGP 会自动为 Flavor 和 Variant 生成对应依赖配置：

- `implementation`
- `devImplementation`
- `prodImplementation`
- `freeImplementation`
- `premiumImplementation`
- `devFreeImplementation`
- `debugImplementation`

最终当前 Variant 会把和自己匹配的那几层依赖一起合并进 classpath。

---

## 18. 最后用当前项目举一个完整例子

当你构建 `devFreeDebug` 时，可以把它理解成：

### 代码层

- 共享代码来自 `src/main/java`
- 环境实现来自 `src/dev/java`
- 渠道实现来自 `src/free/java`

### 资源层

- 公共资源来自 `src/main/res`
- 环境资源来自 `src/dev/res`
- 渠道资源来自 `src/free/res`
- 组合资源优先来自 `src/devFree/res`

当前项目里，这不只是 `strings.xml` 里的文案切换，还包括：

- 首屏 hero 海报的环境渐变
- 渠道 chip 和右侧 poster 的图形色块
- 启动图标的环境背景
- 启动图标的渠道前景

### 配置层

- `applicationId` 基础值来自 `defaultConfig`
- `.dev` 来自 `dev`
- `.free` 来自 `free`
- `ENVIRONMENT_NAME = "dev"`
- `CHANNEL_NAME = "free"`

### 最终效果

- 主代码无需写 `if (isDev)` 这种硬编码分支
- 同名类会被当前 Flavor 的实现接管
- 同名资源会被高优先级 Source Set 覆盖
- 首页视觉和桌面图标也会跟着当前 Variant 一起变化
- 依赖也可以只注入到这个 Variant

这就是 Flavor 在工程实践中的完整闭环。
