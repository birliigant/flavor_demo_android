# Docs Index

这个目录用于集中放置项目文档。

如果你第一次看这个项目，推荐按下面顺序阅读：

1. [README.md](/Users/birliigant/code/android/flavor_study/README.md:1)
2. [Flavor使用教程.md](/Users/birliigant/code/android/flavor_study/docs/Flavor使用教程.md:1)
3. [Variant速查.md](/Users/birliigant/code/android/flavor_study/docs/Variant速查.md:1)
4. [Flavor原理.md](/Users/birliigant/code/android/flavor_study/docs/Flavor原理.md:1)
5. [Flavor依赖关系图.md](/Users/birliigant/code/android/flavor_study/docs/Flavor依赖关系图.md:1)
6. [Manifest合并示例.md](/Users/birliigant/code/android/flavor_study/docs/Manifest合并示例.md:1)
7. [BuildConfig与manifestPlaceholders示例.md](/Users/birliigant/code/android/flavor_study/docs/BuildConfig与manifestPlaceholders示例.md:1)
8. [多渠道图标与文案隔离示例.md](/Users/birliigant/code/android/flavor_study/docs/多渠道图标与文案隔离示例.md:1)
9. [真实项目中的Flavor拆分建议.md](/Users/birliigant/code/android/flavor_study/docs/真实项目中的Flavor拆分建议.md:1)

## 文档说明

### 1. 项目入口

- [README.md](/Users/birliigant/code/android/flavor_study/README.md:1)

内容：

- 项目目标
- Flavor 设计
- 构建命令
- 安装命令
- APK 输出位置

适合：

- 第一次打开项目
- 想快速知道怎么运行

### 2. Flavor 使用教程

- [Flavor使用教程.md](/Users/birliigant/code/android/flavor_study/docs/Flavor使用教程.md:1)

内容：

- `build.gradle.kts` 里的 Flavor 配置怎么写
- `src/dev`、`src/free` 这类目录怎么组织
- 主代码怎么统一读取代码/资源/BuildConfig
- 常用编译命令怎么写

适合：

- 第一次真正上手 Flavor
- 想从配置一步一步走到编译命令

### 3. Variant 速查

- [Variant速查.md](/Users/birliigant/code/android/flavor_study/docs/Variant速查.md:1)

内容：

- 4 个主要 Variant 的对照表
- 每个 Variant 对应的环境/渠道/包名
- 最常用的构建和安装命令
- 推荐测试顺序

适合：

- 日常切换环境
- 查命令
- 查当前 Variant 应该看到什么

### 4. Flavor 原理

- [Flavor原理.md](/Users/birliigant/code/android/flavor_study/docs/Flavor原理.md:1)

内容：

- Flavor、Dimension、Variant 的关系
- Source Set 组装原理
- 代码、资源、Manifest、BuildConfig 的处理方式
- 依赖配置如何跟着 Variant 走

适合：

- 理解底层机制
- 想知道为什么这样配置能生效

### 5. 依赖关系图

- [Flavor依赖关系图.md](/Users/birliigant/code/android/flavor_study/docs/Flavor依赖关系图.md:1)

内容：

- Variant 组合图
- Source Set 汇总图
- 资源优先级图
- 依赖叠加图

适合：

- 结合图形理解 Flavor
- 快速回忆 Variant 与依赖的关系

### 6. Manifest 合并示例

- [Manifest合并示例.md](/Users/birliigant/code/android/flavor_study/docs/Manifest合并示例.md:1)

内容：

- Manifest 在 Flavor 下的合并机制
- 推荐的 Manifest 分层方式
- 常见冲突和处理方式
- 如果把 Flavor Manifest 真正落到首页，该怎么联动展示

适合：

- 想把 Flavor 用到组件声明层
- 想理解 Manifest Merger 在多环境项目中的作用

### 7. BuildConfig 与 manifestPlaceholders

- [BuildConfig与manifestPlaceholders示例.md](/Users/birliigant/code/android/flavor_study/docs/BuildConfig与manifestPlaceholders示例.md:1)

内容：

- `BuildConfig` 和 `manifestPlaceholders` 的职责区别
- 典型配置写法
- 两者如何在真实项目中配合
- 如果继续把配置结果展示到首页，建议怎么组织

适合：

- 想把环境配置做得更像真实项目
- 容易混淆“代码配置”和“Manifest 配置”的使用边界

### 8. 多渠道图标与文案隔离

- [多渠道图标与文案隔离示例.md](/Users/birliigant/code/android/flavor_study/docs/多渠道图标与文案隔离示例.md:1)

内容：

- 如何用资源目录隔离图标、名称、文案、颜色
- 什么时候应该用资源覆盖，而不是代码分支
- 当前项目下一步最值得补的渠道资源示例

适合：

- 想把渠道差异做得更接近真实分发项目
- 想继续扩展资源层隔离能力

### 9. 真实项目中的 Flavor 拆分建议

- [真实项目中的Flavor拆分建议.md](/Users/birliigant/code/android/flavor_study/docs/真实项目中的Flavor拆分建议.md:1)

内容：

- 多环境多渠道项目应该怎么拆 Flavor
- 如何控制 Variant 爆炸
- Flavor 和模块化、远程配置的边界

适合：

- 准备把 Flavor 用到真实业务项目
- 想知道什么时候应该加新维度，什么时候不该

## 当前文档结构

```text
docs/
├── index.md
├── Flavor使用教程.md
├── Variant速查.md
├── Flavor原理.md
├── Flavor依赖关系图.md
├── Manifest合并示例.md
├── BuildConfig与manifestPlaceholders示例.md
├── 多渠道图标与文案隔离示例.md
└── 真实项目中的Flavor拆分建议.md
```

## 后续可继续补充的文档

下面这些方向后面都很适合继续扩展：

- `常见Flavor踩坑清单.md`
- `CI中的Variant构建策略.md`
- `多模块项目如何配合Flavor.md`

如果后续这些内容在项目里落地，我会继续默认放在 `docs/` 目录下。
