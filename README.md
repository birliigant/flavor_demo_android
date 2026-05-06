# Flavor Study

一个最小但可直接体验的 Android Flavor 示例项目，用来演示：

- 多环境：`dev` / `prod`
- 多渠道：`free` / `premium`
- 同名类如何按 Flavor 自动选择
- 同名资源如何按 Source Set 优先级自动覆盖

项目目标不是做完整业务，而是让你能清楚看到 Flavor 在实际工程里的作用。

## Docs

- [文档首页](/Users/birliigant/code/android/flavor_study/docs/index.md:1)
- [Variant速查](/Users/birliigant/code/android/flavor_study/docs/Variant速查.md:1)
- [Flavor原理](/Users/birliigant/code/android/flavor_study/docs/Flavor原理.md:1)
- [Flavor依赖关系图](/Users/birliigant/code/android/flavor_study/docs/Flavor依赖关系图.md:1)

## 1. Flavor 设计

本项目有两个 Flavor 维度：

- `environment`
  - `dev`
  - `prod`
- `channel`
  - `free`
  - `premium`

因此一共会生成 4 个主要变体：

- `devFreeDebug`
- `devPremiumDebug`
- `prodFreeDebug`
- `prodPremiumDebug`

对应关系：

- `dev/prod` 决定环境
- `free/premium` 决定渠道
- `debug` 是 Build Type

## 2. 目录结构

关键目录如下：

```text
app/src/main/
app/src/dev/
app/src/prod/
app/src/free/
app/src/premium/
app/src/devFree/
```

含义：

- `main`：所有变体共享的基础代码和资源
- `dev`：开发环境专属代码和资源
- `prod`：生产环境专属代码和资源
- `free`：免费渠道专属代码和资源
- `premium`：付费渠道专属代码和资源
- `devFree`：只对 `devFree` 这个组合变体生效的更高优先级目录

## 3. 本项目演示了什么

### 3.1 同名类的自动选择

环境类：

- `app/src/dev/java/com/birliigant/flavor_study/EnvironmentFlavor.kt`
- `app/src/prod/java/com/birliigant/flavor_study/EnvironmentFlavor.kt`

这两个文件类名完全相同，都是 `EnvironmentFlavor`，但内容不同。
当你构建 `dev...` 变体时，会使用 `src/dev` 下的实现；
当你构建 `prod...` 变体时，会使用 `src/prod` 下的实现。

渠道类：

- `app/src/free/java/com/birliigant/flavor_study/ChannelFlavor.kt`
- `app/src/premium/java/com/birliigant/flavor_study/ChannelFlavor.kt`

这两个文件类名也完全相同，都是 `ChannelFlavor`，会根据渠道自动切换。

### 3.2 同名资源的自动覆盖

这个项目里同名资源的例子有：

- `string/resource_owner_message`
- `color/flavor_badge_color`

它们分别定义在：

- `app/src/main/res/...`
- `app/src/free/res/...`
- `app/src/premium/res/...`
- `app/src/dev/res/...`
- `app/src/prod/res/...`
- `app/src/devFree/res/...`

构建不同变体时，Gradle 会按优先级自动决定最终打包哪一个同名资源。

## 4. Resource 优先级

以 `devFreeDebug` 为例，资源优先级可以理解为：

```text
src/devFree > src/dev > src/free > src/main
```

所以：

- `devFreeDebug` 会优先选 `src/devFree/res`
- 如果 `src/devFree/res` 没有这个资源，就退到 `src/dev/res`
- 再没有就退到 `src/free/res`
- 最后才退到 `src/main/res`

以 `prodPremiumDebug` 为例，由于项目里没有 `src/prodPremium/res`，所以优先级实际表现为：

```text
src/prod > src/premium > src/main
```

## 5. 运行后你会看到什么

启动 App 后，首页会直接展示：

- 当前 `FLAVOR`
- 当前 `BUILD_TYPE`
- 当前 `APPLICATION_ID`
- `ENVIRONMENT_NAME`
- `CHANNEL_NAME`
- 当前环境类来自哪个 source set
- 当前渠道类来自哪个 source set
- 当前同名资源最终来自哪个 source set

因此切换 Variant 后，不需要猜，页面会直接告诉你“这次编译到底选中了谁”。

## 6. Android Studio 中如何切换环境

在 Android Studio 中打开：

- `View > Tool Windows > Build Variants`

然后把 `app` 模块切换为：

- `devFreeDebug`
- `devPremiumDebug`
- `prodFreeDebug`
- `prodPremiumDebug`

切换后重新运行应用即可。

如果你只想观察“环境切换”，建议对比：

- `devFreeDebug` 和 `prodFreeDebug`

如果你只想观察“渠道切换”，建议对比：

- `devFreeDebug` 和 `devPremiumDebug`

## 7. 命令行构建

### 7.1 构建所有主要 Debug 变体

```bash
./gradlew :app:assembleDevFreeDebug
./gradlew :app:assembleDevPremiumDebug
./gradlew :app:assembleProdFreeDebug
./gradlew :app:assembleProdPremiumDebug
```

### 7.2 一次构建全部 Debug 变体

```bash
./gradlew :app:assembleDebug
```

### 7.3 构建所有变体

```bash
./gradlew :app:assemble
```

### 7.4 查看 Source Set 信息

```bash
./gradlew :app:sourceSets
```

这个命令很适合用来确认：

- 某个 flavor 是否已经生效
- 某个组合 source set 是否存在
- Gradle 识别到了哪些目录

## 8. 安装到设备或模拟器

如果已经连接好设备或启动好模拟器，可以直接安装对应变体：

```bash
./gradlew :app:installDevFreeDebug
./gradlew :app:installDevPremiumDebug
./gradlew :app:installProdFreeDebug
./gradlew :app:installProdPremiumDebug
```

安装后在设备上启动即可观察差异。

## 9. APK 输出位置

典型输出目录如下：

```text
app/build/outputs/apk/devFree/debug/
app/build/outputs/apk/devPremium/debug/
app/build/outputs/apk/prodFree/debug/
app/build/outputs/apk/prodPremium/debug/
```

例如：

- `app/build/outputs/apk/devFree/debug/app-dev-free-debug.apk`
- `app/build/outputs/apk/prodPremium/debug/app-prod-premium-debug.apk`

## 10. 当前 Flavor 对应的包名和版本名变化

项目中还配置了：

- `dev` 添加 `applicationIdSuffix = ".dev"`
- `free` 添加 `applicationIdSuffix = ".free"`
- `premium` 添加 `applicationIdSuffix = ".premium"`
- `dev` 添加 `versionNameSuffix = "-dev"`
- `free` 添加 `versionNameSuffix = "-free"`
- `premium` 添加 `versionNameSuffix = "-premium"`

因此：

- `devFreeDebug` 的包名会变成 `com.birliigant.flavor_study.dev.free`
- `prodPremiumDebug` 的包名会变成 `com.birliigant.flavor_study.premium`

这样也能帮助你观察不同 Flavor 对最终安装包的影响。

## 11. 推荐测试顺序

第一次体验时，可以按这个顺序测试：

1. 构建并运行 `devFreeDebug`
2. 看页面显示的环境类、渠道类、资源来源
3. 切到 `devPremiumDebug`，观察渠道变化
4. 切到 `prodFreeDebug`，观察环境变化
5. 切到 `prodPremiumDebug`，观察最终组合效果

## 12. 常用命令速查

```bash
# 查看所有 source set
./gradlew :app:sourceSets

# 构建 4 个主要 debug 变体
./gradlew :app:assembleDevFreeDebug
./gradlew :app:assembleDevPremiumDebug
./gradlew :app:assembleProdFreeDebug
./gradlew :app:assembleProdPremiumDebug

# 安装到设备
./gradlew :app:installDevFreeDebug
./gradlew :app:installDevPremiumDebug
./gradlew :app:installProdFreeDebug
./gradlew :app:installProdPremiumDebug
```

## 13. 这个示例最重要的结论

Flavor 的核心价值就是：

- 用不同目录隔离不同环境/渠道的代码与资源
- 保持业务调用代码不变
- 通过构建变体自动切换实现

在这个项目中，你可以直接看到：

- 同名类如何被不同 flavor 替换
- 同名资源如何按优先级覆盖
- 不同 flavor 如何影响包名、版本名和最终 APK
