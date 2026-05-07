# BuildConfig 与 manifestPlaceholders 示例

这份文档讲的是 Android 多环境项目里两个非常常用的配置手段：

- `BuildConfig`
- `manifestPlaceholders`

它们经常和 Flavor 配合使用，但职责并不完全相同。

---

## 1. 先说结论

可以先用一句非常实用的话记住它们的区别：

- `BuildConfig`：给 Java/Kotlin 代码读
- `manifestPlaceholders`：给 `AndroidManifest.xml` 用

再展开一点：

- `BuildConfig` 适合把“编译期常量”暴露给代码
- `manifestPlaceholders` 适合把“Manifest 里需要替换的值”按 Variant 注入

---

## 2. 当前项目里已经用了什么

当前项目已经在 [app/build.gradle.kts](/Users/birliigant/code/android/flavor_study/app/build.gradle.kts:24) 中使用了 `buildConfigField`：

```kotlin
create("dev") {
    dimension = "environment"
    applicationIdSuffix = ".dev"
    versionNameSuffix = "-dev"
    buildConfigField("String", "ENVIRONMENT_NAME", "\"dev\"")
}
```

以及：

```kotlin
create("free") {
    dimension = "channel"
    applicationIdSuffix = ".free"
    versionNameSuffix = "-free"
    buildConfigField("String", "CHANNEL_NAME", "\"free\"")
}
```

然后在 [MainActivity.kt](/Users/birliigant/code/android/flavor_study/app/src/main/java/com/birliigant/flavor_study/MainActivity.kt:16) 中直接读取：

```kotlin
BuildConfig.FLAVOR
BuildConfig.BUILD_TYPE
BuildConfig.APPLICATION_ID
BuildConfig.ENVIRONMENT_NAME
BuildConfig.CHANNEL_NAME
```

这就是 `BuildConfig` 的标准用法。

从展示层面看，当前项目已经把一部分 `BuildConfig` 结果显示在首页了：

- `FLAVOR`
- `BUILD_TYPE`
- `APPLICATION_ID`
- `ENVIRONMENT_NAME`
- `CHANNEL_NAME`

所以这篇文档后面提到的增强项，如果继续落地，最自然的方式也是直接把结果继续显示到首页。

---

## 3. BuildConfig 是什么

`BuildConfig` 是 AGP 为每个 Variant 自动生成的一个类。

比如：

- `devFreeDebug` 会生成一份自己的 `BuildConfig`
- `prodPremiumDebug` 也会生成一份自己的 `BuildConfig`

里面会带上当前 Variant 的编译期常量。

常见字段包括：

- `DEBUG`
- `APPLICATION_ID`
- `BUILD_TYPE`
- `FLAVOR`
- 你自己定义的 `buildConfigField`

---

## 4. 为什么它适合多环境

因为很多环境差异本质上就是“编译期常量”：

- 当前环境名
- API Base URL
- 是否打开日志
- 是否显示调试入口
- 是否启用某个实验功能

这些值如果放在 `BuildConfig` 里：

- 主代码可以统一读取
- 不需要手写复杂判断
- 不需要把环境分支写死在业务逻辑里

---

## 5. 一个典型的 BuildConfig 配置

例如：

```kotlin
productFlavors {
    create("dev") {
        dimension = "environment"
        buildConfigField("String", "ENVIRONMENT_NAME", "\"dev\"")
        buildConfigField("String", "API_BASE_URL", "\"https://dev-api.example.com\"")
        buildConfigField("boolean", "ENABLE_VERBOSE_LOG", "true")
    }

    create("prod") {
        dimension = "environment"
        buildConfigField("String", "ENVIRONMENT_NAME", "\"prod\"")
        buildConfigField("String", "API_BASE_URL", "\"https://api.example.com\"")
        buildConfigField("boolean", "ENABLE_VERBOSE_LOG", "false")
    }
}
```

然后代码里直接用：

```kotlin
if (BuildConfig.ENABLE_VERBOSE_LOG) {
    // 打印详细日志
}

val baseUrl = BuildConfig.API_BASE_URL
```

---

## 6. manifestPlaceholders 是什么

`manifestPlaceholders` 是一个给 `AndroidManifest.xml` 提供占位符替换值的机制。

你可以在 Gradle 里定义：

```kotlin
manifestPlaceholders["hostName"] = "dev.example.com"
```

然后在 Manifest 中写：

```xml
<data android:host="${hostName}" />
```

构建时 AGP 会把 `${hostName}` 替换成当前 Variant 对应的值。

---

## 7. 为什么它适合和 Flavor 配合

因为很多配置不是给代码读的，而是给 Manifest 节点本身用的。

例如：

- Deep Link host
- 自定义 scheme
- SDK app key
- 渠道号
- 某些 provider authorities 片段

这些值如果只是为了让 Manifest 正确生成，最适合用 `manifestPlaceholders`。

---

## 8. 一个典型的 manifestPlaceholders 配置

例如：

```kotlin
productFlavors {
    create("dev") {
        dimension = "environment"
        manifestPlaceholders["deepLinkHost"] = "dev.example.com"
        manifestPlaceholders["appLabelSuffix"] = "(Dev)"
    }

    create("prod") {
        dimension = "environment"
        manifestPlaceholders["deepLinkHost"] = "www.example.com"
        manifestPlaceholders["appLabelSuffix"] = ""
    }
}
```

然后在 Manifest 中：

```xml
<activity android:name=".MainActivity">
    <intent-filter>
        <action android:name="android.intent.action.VIEW" />
        <category android:name="android.intent.category.DEFAULT" />
        <category android:name="android.intent.category.BROWSABLE" />
        <data
            android:scheme="https"
            android:host="${deepLinkHost}" />
    </intent-filter>
</activity>
```

---

## 9. 两者的职责边界

这是最重要的一节。

### 9.1 适合放 `BuildConfig`

- Base URL
- 环境名
- 调试开关
- 功能开关
- 代码里要直接读取的常量

### 9.2 适合放 `manifestPlaceholders`

- Deep Link host
- Scheme
- `meta-data` 的值
- Manifest 中需要动态注入的字符串

### 9.3 不要混用的典型情况

如果一个值只用于代码，就不要强行放到 Manifest。

如果一个值只用于 Manifest 节点替换，也不一定要再额外放到 `BuildConfig`。

职责清晰会让项目更容易维护。

---

## 10. 两者如何配合

真实项目里最常见的做法是：

- `BuildConfig` 负责运行时代码
- `manifestPlaceholders` 负责生成最终 Manifest

例如一个 `dev` Flavor：

```kotlin
create("dev") {
    dimension = "environment"
    buildConfigField("String", "API_BASE_URL", "\"https://dev-api.example.com\"")
    buildConfigField("boolean", "ENABLE_DEBUG_PANEL", "true")

    manifestPlaceholders["deepLinkHost"] = "dev.example.com"
    manifestPlaceholders["pushChannel"] = "debugPush"
}
```

这样：

- 代码访问接口时读 `BuildConfig.API_BASE_URL`
- Manifest 里 `<data android:host="${deepLinkHost}" />`
- SDK `meta-data` 可以写 `${pushChannel}`

如果还想把它们联动展示到首页，可以这样分工：

- `BuildConfig` 相关值：直接在 `MainActivity` 中读取
- `manifestPlaceholders` 相关值：通过 `meta-data` 镜像后再读取

---

## 11. 在当前项目里下一步最值得加什么

如果继续增强这个示例项目，我推荐优先加下面这些字段。

### 11.1 BuildConfig 增强

在 `dev/prod` 中加：

```kotlin
buildConfigField("String", "API_BASE_URL", "\"https://dev-api.example.com\"")
buildConfigField("boolean", "ENABLE_DEBUG_PANEL", "true")
```

和：

```kotlin
buildConfigField("String", "API_BASE_URL", "\"https://api.example.com\"")
buildConfigField("boolean", "ENABLE_DEBUG_PANEL", "false")
```

这样首页可以直接显示：

- `API_BASE_URL`
- `ENABLE_DEBUG_PANEL`

### 11.2 manifestPlaceholders 增强

在 `dev/prod` 中加：

```kotlin
manifestPlaceholders["deepLinkHost"] = "dev.example.com"
manifestPlaceholders["deepLinkHost"] = "www.example.com"
```

再给不同渠道加：

```kotlin
manifestPlaceholders["channelMeta"] = "free"
manifestPlaceholders["channelMeta"] = "premium"
```

这样 Manifest 层的差异也能展示出来。

### 11.3 首页如何同时展示 BuildConfig 和 Manifest

如果后面继续增强这个项目，推荐首页新增一个单独区域，例如：

- `Build + Manifest config`

里面统一显示：

- `BuildConfig.API_BASE_URL`
- `BuildConfig.ENABLE_DEBUG_PANEL`
- `meta-data.app_env`
- `meta-data.channel_name`
- `meta-data.deep_link_host`

这样一来，页面就不只是展示“代码和资源选中了谁”，还可以展示：

- 编译期代码常量
- Manifest 合并后的最终值

这会让 `BuildConfig` 和 `manifestPlaceholders` 的区别变得非常直观。

---

## 12. 常见误区

### 12.1 把敏感信息放进 BuildConfig

`BuildConfig` 是会进产物的，不适合放真正的秘密信息。

例如：

- 私钥
- 服务端管理密钥
- 真正敏感的内部凭证

这些不应该放在客户端产物里。

### 12.2 把所有东西都塞到 manifestPlaceholders

`manifestPlaceholders` 只适合 Manifest 替换，不适合拿来充当应用的总配置中心。

### 12.3 同一个值重复维护两份

比如：

- `BuildConfig.API_HOST`
- `manifestPlaceholders["hostName"]`

如果本质上表达的是同一个概念，最好由一处生成或统一约束，否则容易不一致。

---

## 13. 一个建议的组织方式

对于多环境项目，比较清晰的方式通常是：

### 代码相关配置

放到：

- `buildConfigField`

### Manifest 相关配置

放到：

- `manifestPlaceholders`

### 视觉/文案差异

放到：

- `res/values`
- 不同 Flavor 资源目录

### 大块逻辑差异

放到：

- 不同 Flavor 的 `java/` 或 `kotlin/` Source Set

---

## 14. 示例总表

| 配置项 | 推荐方式 | 原因 |
| --- | --- | --- |
| API Base URL | `BuildConfig` | 代码直接读取 |
| 当前环境名 | `BuildConfig` | 代码直接读取 |
| Deep Link host | `manifestPlaceholders` | Manifest 替换 |
| SDK 渠道 meta-data | `manifestPlaceholders` 或 Flavor Manifest | 最终写入 Manifest |
| App 名称 | 资源文件 | 更适合 `@string/app_name` |
| 图标 | Flavor 资源目录 | 资源替换天然适合 |
| 大块环境逻辑 | Flavor 源码目录 | 逻辑隔离更清晰 |
| 首页配置展示 | `BuildConfig` + `meta-data` | 页面最容易直观看到差异 |

---

## 15. 一句话总结

你可以这样理解：

- `BuildConfig` 解决“代码在不同 Variant 下该读什么配置”
- `manifestPlaceholders` 解决“Manifest 在不同 Variant 下该生成什么值”

它们和 Flavor 搭配起来，正好覆盖了 Android 多环境项目里最常见的两类配置需求。
