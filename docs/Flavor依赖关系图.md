# Flavor 依赖关系图

这份文档用图的方式说明当前项目里 Flavor、Variant、Source Set 和依赖配置之间的关系。

项目路径：

- `/Users/birliigant/code/android/flavor_study`

建议和 [Flavor原理.md](/Users/birliigant/code/android/flavor_study/docs/Flavor原理.md:1) 一起看。

---

## 1. 整体关系图

下面这张图先看全貌：

```mermaid
flowchart TD
    A["Build Type<br/>debug / release"]
    B["Flavor Dimension: environment<br/>dev / prod"]
    C["Flavor Dimension: channel<br/>free / premium"]

    A --> V["Variant 生成"]
    B --> V
    C --> V

    V --> V1["devFreeDebug"]
    V --> V2["devPremiumDebug"]
    V --> V3["prodFreeDebug"]
    V --> V4["prodPremiumDebug"]

    V1 --> S1["当前 Variant 选中的 Source Sets"]
    S1 --> J1["Java/Kotlin 编译输入"]
    S1 --> R1["资源合并输入"]
    S1 --> M1["Manifest 合并输入"]

    V1 --> D1["依赖配置合并"]
    D1 --> C1["最终 Compile Classpath"]
    D1 --> P1["最终 Package Classpath"]

    V1 --> B1["生成当前 Variant 的 BuildConfig"]
    V1 --> APK1["生成 APK / AAB"]
```

这张图表达的是：

- Flavor 不直接产生产物
- Build Type 也不直接产生产物
- 真正产生产物的是 Variant
- Variant 会决定本次构建到底使用哪些代码、资源、Manifest 和依赖

---

## 2. 当前项目的 Variant 组合关系

当前项目在 [app/build.gradle.kts](/Users/birliigant/code/android/flavor_study/app/build.gradle.kts:22) 中定义了两个 Flavor 维度：

- `environment`
  - `dev`
  - `prod`
- `channel`
  - `free`
  - `premium`

Build Type 当前有：

- `debug`
- `release`

因此关系图如下：

```mermaid
flowchart LR
    E["environment"] --> DEV["dev"]
    E --> PROD["prod"]

    CH["channel"] --> FREE["free"]
    CH --> PREM["premium"]

    BT["buildType"] --> DBG["debug"]
    BT --> REL["release"]

    DEV --> DFDBG["devFreeDebug"]
    FREE --> DFDBG
    DBG --> DFDBG

    DEV --> DPDBG["devPremiumDebug"]
    PREM --> DPDBG
    DBG --> DPDBG

    PROD --> PFDBG["prodFreeDebug"]
    FREE --> PFDBG
    DBG --> PFDBG

    PROD --> PPDBG["prodPremiumDebug"]
    PREM --> PPDBG
    DBG --> PPDBG
```

如果把 `release` 也算上，还会再多 4 个：

- `devFreeRelease`
- `devPremiumRelease`
- `prodFreeRelease`
- `prodPremiumRelease`

---

## 3. 一个 Variant 是如何组装 Source Set 的

下面以 `devFreeDebug` 为例。

它不是“把 dev/free 文件复制到 main”，而是构建时建立下面这样一套输入视图：

```mermaid
flowchart TD
    V["Variant: devFreeDebug"]

    V --> S0["src/main"]
    V --> S1["src/free"]
    V --> S2["src/dev"]
    V --> S3["src/debug"]
    V --> S4["src/devFree"]

    S0 --> IN["当前 Variant 的输入集合"]
    S1 --> IN
    S2 --> IN
    S3 --> IN
    S4 --> IN
```

对 `prodPremiumDebug` 来说，则是：

```mermaid
flowchart TD
    V["Variant: prodPremiumDebug"]

    V --> S0["src/main"]
    V --> S1["src/premium"]
    V --> S2["src/prod"]
    V --> S3["src/debug"]
    V --> S4["src/prodPremium (可选组合层)"]

    S0 --> IN["当前 Variant 的输入集合"]
    S1 --> IN
    S2 --> IN
    S3 --> IN
    S4 --> IN
```

注意：

- `src/prodPremium` 即使不存在，也仍然是一个合法的组合 Source Set 位置
- 只是当前项目没有创建这个目录，所以不会提供额外内容

---

## 4. Source Set 优先级图

### 4.1 `devFreeDebug`

资源和 Manifest 合并时，可以近似理解为下面这个优先级：

```mermaid
flowchart LR
    A["src/devFree"] --> B["src/debug"]
    B --> C["src/dev"]
    C --> D["src/free"]
    D --> E["src/main"]
```

含义：

- 左边优先级更高
- 如果存在同名资源，优先使用靠左的定义

所以当前项目里：

- [docs/Flavor原理.md](/Users/birliigant/code/android/flavor_study/docs/Flavor原理.md:233) 里提到的 `resource_owner_message`
- `color/flavor_badge_color`
- `string/environment_visual_badge`
- `color/environment_gradient_start`

在 `devFreeDebug` 下会优先使用：

- `src/devFree/res`

### 4.2 `prodPremiumDebug`

当前项目没有 `src/prodPremium/res`，因此你可以这样理解：

```mermaid
flowchart LR
    A["src/debug"] --> B["src/prod"]
    B --> C["src/premium"]
    C --> D["src/main"]
```

因为 `environment` 在 `flavorDimensions` 中写在 `channel` 前面，所以：

- `prod` 的优先级高于 `premium`

---

## 5. 同名类为什么能切换

这张图最适合解释“为什么同名类不会冲突”。

```mermaid
flowchart TD
    A["MainActivity 调用<br/>EnvironmentFlavor()"]

    B["src/dev/java/.../EnvironmentFlavor.kt"]
    C["src/prod/java/.../EnvironmentFlavor.kt"]

    D["构建 dev... Variant"]
    E["构建 prod... Variant"]

    D --> B
    E --> C

    B --> F["本次 classpath 中只有 dev 版本的 EnvironmentFlavor"]
    C --> G["本次 classpath 中只有 prod 版本的 EnvironmentFlavor"]

    A --> F
    A --> G
```

结论：

- `dev` 和 `prod` 是互斥 Flavor
- 同一次构建里只会选中其中一个
- 所以业务代码可以写统一调用，而不用自己 `if/else`

同样的逻辑也适用于：

- `ChannelFlavor` in `src/free/java`
- `ChannelFlavor` in `src/premium/java`

---

## 6. 资源覆盖关系图

资源不是“只编译一份”，而是“多层合并后按优先级取最终值”。

下面用当前项目中的 `resource_owner_message` 举例：

```mermaid
flowchart TD
    M["src/main/res/values/strings.xml<br/>resource_owner_message"]
    F["src/free/res/values/strings.xml<br/>resource_owner_message"]
    D["src/dev/res/values/strings.xml<br/>resource_owner_message"]
    DF["src/devFree/res/values/strings.xml<br/>resource_owner_message"]

    M --> MERGE["Merge Resources for devFreeDebug"]
    F --> MERGE
    D --> MERGE
    DF --> MERGE

    MERGE --> OUT["最终打包结果：使用 src/devFree/res 的值"]
```

如果切换到 `prodPremiumDebug`，则近似是：

```mermaid
flowchart TD
    M["src/main/res"]
    P["src/premium/res"]
    PROD["src/prod/res"]

    M --> MERGE["Merge Resources for prodPremiumDebug"]
    P --> MERGE
    PROD --> MERGE

    MERGE --> OUT["最终打包结果：优先使用 src/prod/res 的值"]
```

但当前项目已经不只是“字符串覆盖”了，首页视觉和桌面图标也都参与了同样的资源链路。

### 6.1 首页 hero 视觉资源链路

```mermaid
flowchart TD
    M1["src/main/res/layout/activity_main.xml<br/>统一引用 hero 资源名"]
    D1["src/dev/res/values/colors.xml<br/>environment gradient / badge style"]
    P1["src/prod/res/values/colors.xml<br/>environment gradient / badge style"]
    F1["src/free/res/values/colors.xml<br/>channel scene / chip style"]
    PR1["src/premium/res/values/colors.xml<br/>channel scene / chip style"]

    M1 --> OUT1["当前 Variant 的首屏视觉结果"]
    D1 --> OUT1
    P1 --> OUT1
    F1 --> OUT1
    PR1 --> OUT1
```

你可以把它理解成：

- layout 本身不变
- 但它引用的颜色和文案名字固定、内容可变
- 当前 Variant 会决定这些名字最终解析到哪一层资源

### 6.2 启动图标资源链路

```mermaid
flowchart TD
    ICON["mipmap-anydpi-v26/ic_launcher.xml<br/>统一引用 background + foreground"]
    DEVBG["src/dev/res/drawable/ic_launcher_background.xml"]
    PRODBG["src/prod/res/drawable/ic_launcher_background.xml"]
    FREEFG["src/free/res/drawable/ic_launcher_foreground.xml"]
    PREMFG["src/premium/res/drawable/ic_launcher_foreground.xml"]

    ICON --> FINALICON["当前 Variant 的最终 launcher icon"]
    DEVBG --> FINALICON
    PRODBG --> FINALICON
    FREEFG --> FINALICON
    PREMFG --> FINALICON
```

这张图表达的是：

- `dev / prod` 负责图标背景气质
- `free / premium` 负责图标前景图形
- 最终图标是“环境层 + 渠道层”共同作用的结果

---

## 7. 依赖关系图

这是最重要的一张依赖图。

### 7.1 抽象依赖层

```mermaid
flowchart TD
    I["implementation"]
    DI["debugImplementation"]
    DEVI["devImplementation"]
    FREEI["freeImplementation"]
    DFI["devFreeImplementation"]

    I --> CP["devFreeDebug 的最终依赖集合"]
    DI --> CP
    DEVI --> CP
    FREEI --> CP
    DFI --> CP

    CP --> CC["Compile Classpath"]
    CP --> PC["Package Classpath"]
```

它表达的是：

- 所有公共依赖先从 `implementation` 来
- `debug` 专属依赖会叠加进来
- `dev` 专属依赖会叠加进来
- `free` 专属依赖会叠加进来
- 如果有 `devFreeImplementation`，它还会继续叠加

### 7.2 用当前项目语言来理解

当前项目虽然还没有写 Flavor 专属依赖，但 AGP 会自动为你提供这些配置入口：

- `implementation`
- `debugImplementation`
- `releaseImplementation`
- `devImplementation`
- `prodImplementation`
- `freeImplementation`
- `premiumImplementation`
- `devFreeImplementation`
- `prodPremiumImplementation`

所以 `devFreeDebug` 最终拿到的依赖，可以近似理解为：

```text
implementation
+ debugImplementation
+ devImplementation
+ freeImplementation
+ devFreeImplementation
```

而 `prodPremiumDebug` 可以近似理解为：

```text
implementation
+ debugImplementation
+ prodImplementation
+ premiumImplementation
+ prodPremiumImplementation
```

---

## 8. 测试依赖关系图

测试依赖也会跟着 Flavor 自动分层。

```mermaid
flowchart TD
    T["testImplementation"]
    TD["testDevImplementation"]
    TF["testFreeImplementation"]
    TDF["testDevFreeImplementation"]

    T --> TCP["devFreeDebug 单元测试依赖集合"]
    TD --> TCP
    TF --> TCP
    TDF --> TCP

    AT["androidTestImplementation"]
    ATD["androidTestDevImplementation"]
    ATF["androidTestFreeImplementation"]
    ATDF["androidTestDevFreeImplementation"]

    AT --> ACP["devFreeDebug 仪器测试依赖集合"]
    ATD --> ACP
    ATF --> ACP
    ATDF --> ACP
```

这也是为什么你运行：

```bash
./gradlew :app:sourceSets
```

时，会看到很多自动生成的名字，比如：

- `androidTestDevFree`
- `testProdPremium`
- `devPremiumDebug`

这些不是你手动声明的目录，而是 AGP 根据 Variant 模型推导出来的结构。

---

## 9. BuildConfig、Manifest、资源、代码、依赖的统一视图

下面这张图把一次 Variant 构建过程串起来：

```mermaid
flowchart TD
    V["选择 Variant<br/>例如 devFreeDebug"]

    V --> SS["确定 Source Sets"]
    V --> DC["确定依赖配置"]
    V --> BC["生成当前 Variant 的 BuildConfig"]

    SS --> K["Kotlin/Java 编译"]
    SS --> R["资源合并"]
    SS --> MM["Manifest 合并"]

    DC --> K
    DC --> PKG["打包阶段依赖"]

    BC --> K
    R --> PKG
    MM --> PKG
    K --> PKG

    PKG --> APK["最终 APK / AAB"]
```

这张图对应的工程意义是：

- 代码不是单独决定产物
- 资源不是单独决定产物
- 依赖也不是单独决定产物
- 它们都是围绕同一个 Variant 被组织和解析的

---

## 10. 当前项目的真实文件映射

如果你想顺着图回到代码里，可以看这张“图到文件”的对照表：

### 10.1 Flavor 声明

- [app/build.gradle.kts](/Users/birliigant/code/android/flavor_study/app/build.gradle.kts:22)

### 10.2 主业务入口

- [app/src/main/java/com/birliigant/flavor_study/MainActivity.kt](/Users/birliigant/code/android/flavor_study/app/src/main/java/com/birliigant/flavor_study/MainActivity.kt:7)

### 10.3 环境同名类

- [app/src/dev/java/com/birliigant/flavor_study/EnvironmentFlavor.kt](/Users/birliigant/code/android/flavor_study/app/src/dev/java/com/birliigant/flavor_study/EnvironmentFlavor.kt:1)
- [app/src/prod/java/com/birliigant/flavor_study/EnvironmentFlavor.kt](/Users/birliigant/code/android/flavor_study/app/src/prod/java/com/birliigant/flavor_study/EnvironmentFlavor.kt:1)

### 10.4 渠道同名类

- [app/src/free/java/com/birliigant/flavor_study/ChannelFlavor.kt](/Users/birliigant/code/android/flavor_study/app/src/free/java/com/birliigant/flavor_study/ChannelFlavor.kt:1)
- [app/src/premium/java/com/birliigant/flavor_study/ChannelFlavor.kt](/Users/birliigant/code/android/flavor_study/app/src/premium/java/com/birliigant/flavor_study/ChannelFlavor.kt:1)

### 10.5 组合资源覆盖

- [app/src/devFree/res/values/strings.xml](/Users/birliigant/code/android/flavor_study/app/src/devFree/res/values/strings.xml:1)
- [app/src/devFree/res/values/colors.xml](/Users/birliigant/code/android/flavor_study/app/src/devFree/res/values/colors.xml:1)

---

## 11. 一句话总结

你可以把 Flavor 依赖关系记成这一句：

**Variant 决定本次构建；Variant 由 Build Type 和 Flavor 组合而成；代码、资源、Manifest、BuildConfig 和依赖都围绕 Variant 被统一解析。**

如果继续往真实项目演进，最常见的下一步就是：

- 给 `dev/prod` 配不同 Base URL
- 给 `free/premium` 配不同 SDK 依赖
- 给不同渠道配不同图标、文案、`meta-data`
