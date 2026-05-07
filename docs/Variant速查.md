# Variant 速查

这份文档偏实用，主要用于快速切换和验证当前项目中的 Flavor Variant。

项目当前有两个 Flavor 维度：

- `environment`
  - `dev`
  - `prod`
- `channel`
  - `free`
  - `premium`

Build Type 当前主要使用：

- `debug`

因此最常用的 4 个 Variant 是：

- `devFreeDebug`
- `devPremiumDebug`
- `prodFreeDebug`
- `prodPremiumDebug`

## 1. Variant 对照表

| Variant | Environment | Channel | Build Type | Application ID | Version Name |
| --- | --- | --- | --- | --- | --- |
| `devFreeDebug` | `dev` | `free` | `debug` | `com.birliigant.flavor_study.dev.free` | `1.0-dev-free` |
| `devPremiumDebug` | `dev` | `premium` | `debug` | `com.birliigant.flavor_study.dev.premium` | `1.0-dev-premium` |
| `prodFreeDebug` | `prod` | `free` | `debug` | `com.birliigant.flavor_study.free` | `1.0-free` |
| `prodPremiumDebug` | `prod` | `premium` | `debug` | `com.birliigant.flavor_study.premium` | `1.0-premium` |

这些值来自：

- [app/build.gradle.kts](/Users/birliigant/code/android/flavor_study/app/build.gradle.kts:12)
- [app/build.gradle.kts](/Users/birliigant/code/android/flavor_study/app/build.gradle.kts:24)

## 2. Android Studio 切换方式

打开：

- `View > Tool Windows > Build Variants`

然后把 `app` 模块切换成你想要的 Variant。

推荐对比方式：

- 看环境差异：`devFreeDebug` vs `prodFreeDebug`
- 看渠道差异：`devFreeDebug` vs `devPremiumDebug`
- 看最终组合差异：4 个都跑一遍

## 3. 命令行构建

### 构建单个 Variant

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

### 查看 Source Set

```bash
./gradlew :app:sourceSets
```

## 4. 安装到设备或模拟器

```bash
./gradlew :app:installDevFreeDebug
./gradlew :app:installDevPremiumDebug
./gradlew :app:installProdFreeDebug
./gradlew :app:installProdPremiumDebug
```

## 5. APK 输出目录

```text
app/build/outputs/apk/devFree/debug/
app/build/outputs/apk/devPremium/debug/
app/build/outputs/apk/prodFree/debug/
app/build/outputs/apk/prodPremium/debug/
```

## 6. 每个 Variant 运行后应该看到什么

### `devFreeDebug`

特点：

- 环境类来自 `src/dev/java`
- 渠道类来自 `src/free/java`
- 组合资源优先来自 `src/devFree/res`
- 桌面图标是 Dev 背景 + Free 前景
- 首页是暖橙色环境海报 + 蓝色 free 渠道视觉

资源优先级可近似理解为：

```text
src/devFree > src/debug > src/dev > src/free > src/main
```

### `devPremiumDebug`

特点：

- 环境类来自 `src/dev/java`
- 渠道类来自 `src/premium/java`
- 如果没有 `src/devPremium/res`，资源会退到 `src/dev/res` 和 `src/premium/res`
- 桌面图标是 Dev 背景 + Premium 前景
- 首页是暖橙色环境海报 + 金色 premium 渠道视觉

资源优先级可近似理解为：

```text
src/debug > src/dev > src/premium > src/main
```

### `prodFreeDebug`

特点：

- 环境类来自 `src/prod/java`
- 渠道类来自 `src/free/java`
- 如果没有 `src/prodFree/res`，资源会退到 `src/prod/res` 和 `src/free/res`
- 桌面图标是 Prod 背景 + Free 前景
- 首页是深绿色环境海报 + 蓝色 free 渠道视觉

资源优先级可近似理解为：

```text
src/debug > src/prod > src/free > src/main
```

### `prodPremiumDebug`

特点：

- 环境类来自 `src/prod/java`
- 渠道类来自 `src/premium/java`
- 资源优先会先选 `src/prod/res`
- 桌面图标是 Prod 背景 + Premium 前景
- 首页是深绿色环境海报 + 金色 premium 渠道视觉

资源优先级可近似理解为：

```text
src/debug > src/prod > src/premium > src/main
```

## 7. 观察点速查

运行任意 Variant 后，可以重点观察首页里的这些字段：

- `FLAVOR`
- `BUILD_TYPE`
- `APPLICATION_ID`
- `ENVIRONMENT_NAME`
- `CHANNEL_NAME`
- hero 海报主色
- channel chip 文案与颜色
- 右侧 poster 图形和 caption
- 环境类来源
- 渠道类来源
- 资源来源

你可以直接对照：

- [app/src/main/java/com/birliigant/flavor_study/MainActivity.kt](/Users/birliigant/code/android/flavor_study/app/src/main/java/com/birliigant/flavor_study/MainActivity.kt:7)

## 8. 推荐实验顺序

第一次体验这个项目时，推荐顺序：

1. 运行 `devFreeDebug`
2. 观察 `devFree` 组合资源覆盖效果
3. 切到 `devPremiumDebug`，观察渠道类变化
4. 切到 `prodFreeDebug`，观察环境类变化
5. 切到 `prodPremiumDebug`，观察生产环境和 premium 组合

## 9. 搭配阅读

如果你已经会切 Variant，但想理解为什么会这样生效，继续看：

- [Flavor原理.md](/Users/birliigant/code/android/flavor_study/docs/Flavor原理.md:1)
- [Flavor依赖关系图.md](/Users/birliigant/code/android/flavor_study/docs/Flavor依赖关系图.md:1)
