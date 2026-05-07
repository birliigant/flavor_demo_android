# Manifest 合并示例

这份文档讲的是：在 Android Flavor 场景下，`AndroidManifest.xml` 是如何参与构建的，以及在真实项目里应该怎么组织不同环境、不同渠道的 Manifest 内容。

它适合和下面几篇一起看：

- [Flavor原理.md](/Users/birliigant/code/android/flavor_study/docs/Flavor原理.md:1)
- [Flavor依赖关系图.md](/Users/birliigant/code/android/flavor_study/docs/Flavor依赖关系图.md:1)
- [Variant速查.md](/Users/birliigant/code/android/flavor_study/docs/Variant速查.md:1)

---

## 1. 先说结论

`Manifest` 在 Flavor 下不是“选一个文件覆盖另一个文件”，而是：

**Gradle 会按当前 Variant 的 Source Set 组合，收集多层 Manifest，然后交给 Manifest Merger 做合并。**

也就是说：

- `main` 里的 Manifest 是基础层
- `dev` / `prod` 可以补环境差异
- `free` / `premium` 可以补渠道差异
- `debug` / `release` 可以补构建类型差异
- `devFree` 这种组合 Source Set 还可以补特定组合差异

---

## 2. 当前项目现状

当前项目只有一个主 Manifest：

- [app/src/main/AndroidManifest.xml](/Users/birliigant/code/android/flavor_study/app/src/main/AndroidManifest.xml:1)

它提供了：

- `application`
- `theme`
- `label`
- 启动 `activity`

目前还没有单独创建这些文件：

- `app/src/dev/AndroidManifest.xml`
- `app/src/prod/AndroidManifest.xml`
- `app/src/free/AndroidManifest.xml`
- `app/src/premium/AndroidManifest.xml`

所以当前项目里的 Manifest 维度差异还不明显，主要展示点还在代码和资源上。

但这正好适合作为下一步扩展示例。

与此同时，当前项目已经在页面和图标上做出了很明显的 Flavor 差异：

- 首页 hero 海报
- 渠道 poster
- 启动图标前景/背景

所以如果后面再把 Flavor 级 Manifest 落进来，最自然的下一步不是“只让它存在”，而是把它联动展示到首页里。

---

## 3. Manifest 在 Variant 中的合并视图

以 `devFreeDebug` 为例，可以近似理解为：

```text
src/devFree/AndroidManifest.xml
src/debug/AndroidManifest.xml
src/dev/AndroidManifest.xml
src/free/AndroidManifest.xml
src/main/AndroidManifest.xml
```

这些文件如果存在，就会一起参与合并。

`prodPremiumDebug` 则近似为：

```text
src/prodPremium/AndroidManifest.xml
src/debug/AndroidManifest.xml
src/prod/AndroidManifest.xml
src/premium/AndroidManifest.xml
src/main/AndroidManifest.xml
```

虽然当前项目没有这些额外文件，但 AGP 的合并模型就是按这个思路运作。

---

## 4. 推荐的 Manifest 拆分原则

在真实项目里，推荐这样分层：

### 4.1 `src/main/AndroidManifest.xml`

放公共基础内容：

- `application`
- 主主题
- 启动页
- 基础权限
- 绝大多数通用 `activity`
- 通用 `provider`

原则：

- 所有 Variant 都需要的内容放这里
- 不要把环境差异写死在这里

### 4.2 `src/dev/AndroidManifest.xml` / `src/prod/AndroidManifest.xml`

放环境差异：

- 调试环境专用 `provider`
- 测试包可见性
- 环境专属 `meta-data`
- Deep Link 域名占位
- 不同环境用到的第三方 SDK 配置

### 4.3 `src/free/AndroidManifest.xml` / `src/premium/AndroidManifest.xml`

放渠道差异：

- 渠道号 `meta-data`
- 广告 SDK 配置
- 付费版/免费版的组件声明差异
- 渠道统计字段

### 4.4 `src/debug/AndroidManifest.xml`

放调试专属内容：

- 调试工具 `activity`
- 调试用 `provider`
- debug 专用网络安全配置

### 4.5 `src/devFree/AndroidManifest.xml`

只在组合场景下使用：

- 某个特定环境 + 特定渠道才有的配置

这种目录不应该滥用，但在大项目里非常有用。

---

## 5. 一个典型的多层 Manifest 例子

### 5.1 main 层

`app/src/main/AndroidManifest.xml`

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <application
        android:label="@string/app_name"
        android:theme="@style/Theme.Flavor_study">

        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

    </application>
</manifest>
```

### 5.2 dev 层

`app/src/dev/AndroidManifest.xml`

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application>
        <meta-data
            android:name="app_env"
            android:value="dev" />
    </application>
</manifest>
```

### 5.3 free 层

`app/src/free/AndroidManifest.xml`

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application>
        <meta-data
            android:name="channel_name"
            android:value="free" />
    </application>
</manifest>
```

### 5.4 devFree 组合层

`app/src/devFree/AndroidManifest.xml`

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application>
        <meta-data
            android:name="special_combo"
            android:value="dev_free_only" />
    </application>
</manifest>
```

最终构建 `devFreeDebug` 时，这些节点会被统一合并进结果 Manifest。

如果后面我们把这些字段真的加进项目里，首页就可以再多展示一组“Manifest merged result”，把当前 Variant 合并出的：

- `app_env`
- `channel_name`
- `special_combo`

直接显示出来。

---

## 6. Manifest 合并最常见的内容

### 6.1 `meta-data`

最常见的 Flavor 用法之一。

例如：

- 渠道号
- 推送平台 key
- 埋点 app key
- 广告配置 key

示例：

```xml
<meta-data
    android:name="UMENG_CHANNEL"
    android:value="${channelName}" />
```

### 6.2 `provider`

不同环境可能接不同数据源或 SDK：

- `dev` 接调试 provider
- `prod` 接正式 provider

### 6.3 `activity`

debug 版常见：

- 仅调试可见的内部页面
- 测试工具页
- 抓包工具入口页

### 6.4 权限

不同渠道/环境可能带不同权限：

- 广告权限
- 调试网络权限
- 某 OEM 渠道特定权限

不过权限要谨慎，尽量少做过多 Variant 级权限分裂。

---

## 7. `manifestPlaceholders` 是怎么配合 Manifest 用的

Manifest 本身很适合和 `manifestPlaceholders` 配合。

例如在 `build.gradle.kts` 中：

```kotlin
productFlavors {
    create("dev") {
        dimension = "environment"
        manifestPlaceholders["hostName"] = "dev.example.com"
    }
    create("prod") {
        dimension = "environment"
        manifestPlaceholders["hostName"] = "api.example.com"
    }
}
```

然后在 Manifest 中：

```xml
<data android:host="${hostName}" />
```

这样：

- `dev` 会生成 `dev.example.com`
- `prod` 会生成 `api.example.com`

这是比“复制两份几乎相同的 Manifest”更优雅的做法。

如果希望它也能显示到首页，推荐不要只把它用于 `<data android:host="${hostName}" />`，
还可以额外把它镜像到一个 `meta-data`：

```xml
<meta-data
    android:name="deep_link_host"
    android:value="${hostName}" />
```

这样首页就能读到最终替换后的值。

---

## 8. Manifest 合并冲突是怎么来的

既然是合并，就可能冲突。

最常见冲突来源：

- 同一个节点被多层重复定义
- 同一个 `provider authorities` 重复
- 同一个 `meta-data name` 但值不一致
- 第三方库也带了 Manifest，和你的应用配置冲突

例如：

- `main` 里定义了一个 `provider`
- 某个 SDK AAR 里也定义了同名 `provider`
- `dev` 层又补了一份相似配置

就可能导致合并报错。

---

## 9. 冲突时怎么处理

Android Manifest Merger 提供了 `tools:` 命名空间来控制合并行为。

例如：

```xml
<manifest
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">
```

常见控制方式：

### 9.1 `tools:replace`

用于指定某个属性由当前层强制覆盖：

```xml
<application
    android:label="@string/app_name"
    tools:replace="android:label" />
```

### 9.2 `tools:node="remove"`

用于移除不想要的节点：

```xml
<provider
    android:name="com.example.SomeProvider"
    tools:node="remove" />
```

### 9.3 `tools:node="merge"` / `tools:node="replace"`

用于指定节点如何处理。

这些能力在接第三方 SDK 时非常常见。

---

## 10. 如果继续把 Flavor Manifest 落到当前项目

如果后面我们要把这个示例项目继续做得更像真实工程，我最推荐补下面三类：

### 10.1 环境 `meta-data`

在：

- `src/dev/AndroidManifest.xml`
- `src/prod/AndroidManifest.xml`

中分别加：

- `app_env = dev`
- `app_env = prod`

这样你就能在 Manifest 层也直观看到 Flavor 差异。

### 10.2 渠道 `meta-data`

在：

- `src/free/AndroidManifest.xml`
- `src/premium/AndroidManifest.xml`

中分别加：

- `channel_name = free`
- `channel_name = premium`

### 10.3 Deep Link host 占位

通过 `manifestPlaceholders` 做：

- `dev` 使用 `dev.example.com`
- `prod` 使用 `www.example.com`

这样是最接近真实项目的演示方式之一。

### 10.4 把 Manifest 结果联动到首页

如果我们真的把这些字段做进项目，推荐首页再加一个新的展示卡片，例如：

- `Manifest merged result`

里面显示：

- `app_env`
- `channel_name`
- `special_combo`
- `deep_link_host`

这样用户就能同时在一个页面里看到：

- 代码层差异
- 资源层差异
- Manifest 层差异
- BuildConfig 层差异

这会让这个示例项目从“能讲原理”变成“能把原理一屏看懂”。

### 10.5 首页如何读取 Manifest 值

最直接的方式是读取 `ApplicationInfo.metaData`：

```kotlin
val appInfo = packageManager.getApplicationInfo(
    packageName,
    android.content.pm.PackageManager.ApplicationInfoFlags.of(
        android.content.pm.PackageManager.GET_META_DATA.toLong()
    )
)

val manifestBundle = appInfo.metaData
val appEnv = manifestBundle?.getString("app_env").orEmpty()
val channelName = manifestBundle?.getString("channel_name").orEmpty()
val deepLinkHost = manifestBundle?.getString("deep_link_host").orEmpty()
```

然后把它们显示到一个新的 `TextView` 或卡片里即可。

如果是较老的 Android API 写法，也可以使用传统的 `GET_META_DATA` 常量重载。

---

## 11. 一个更真实的推荐组合

在真实项目中，比较推荐的分工是：

- 代码差异：Flavor Source Set
- 资源差异：Flavor `res`
- 简单配置差异：`BuildConfig`
- Manifest 节点差异：Flavor Manifest
- 小型动态字符串配置：`manifestPlaceholders`

也就是说，不是所有差异都靠 Manifest，也不是所有差异都靠 `BuildConfig`。

各自分工越清楚，项目越容易维护。

---

## 12. 什么时候应该用单独 Manifest，什么时候不该

### 适合单独 Flavor Manifest

- 差异在组件声明层
- 差异在 `meta-data`
- 差异在 Deep Link / host / scheme
- 差异在某些 `provider` / `service`

### 不适合单独 Flavor Manifest

- 只是普通字符串差异
- 只是颜色、图标差异
- 只是运行时接口地址差异

这些一般更适合：

- 资源文件
- `BuildConfig`
- `manifestPlaceholders`

---

## 13. 和当前项目最相关的一句话

当前项目现在主要展示的是：

- 同名类切换
- 同名资源覆盖
- 首页和图标的强视觉差异

如果再补上 Flavor 级 `AndroidManifest.xml`，这个项目就会更完整地覆盖：

- 代码层
- 资源层
- Manifest 层
- 配置层

并且如果把 Manifest 合并结果也显示到首页，它就会非常接近真实 Android 多环境工程里“开发、调试、教学”三者兼顾的结构。
