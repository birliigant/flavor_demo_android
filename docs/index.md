# Docs Index

这个目录用于集中放置项目文档。

如果你第一次看这个项目，推荐按下面顺序阅读：

1. [README.md](/Users/birliigant/code/android/flavor_study/README.md:1)
2. [Variant速查.md](/Users/birliigant/code/android/flavor_study/docs/Variant速查.md:1)
3. [Flavor原理.md](/Users/birliigant/code/android/flavor_study/docs/Flavor原理.md:1)
4. [Flavor依赖关系图.md](/Users/birliigant/code/android/flavor_study/docs/Flavor依赖关系图.md:1)
5. [Manifest合并示例.md](/Users/birliigant/code/android/flavor_study/docs/Manifest合并示例.md:1)
6. [BuildConfig与manifestPlaceholders示例.md](/Users/birliigant/code/android/flavor_study/docs/BuildConfig与manifestPlaceholders示例.md:1)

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

### 2. Variant 速查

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

### 3. Flavor 原理

- [Flavor原理.md](/Users/birliigant/code/android/flavor_study/docs/Flavor原理.md:1)

内容：

- Flavor、Dimension、Variant 的关系
- Source Set 组装原理
- 代码、资源、Manifest、BuildConfig 的处理方式
- 依赖配置如何跟着 Variant 走

适合：

- 理解底层机制
- 想知道为什么这样配置能生效

### 4. 依赖关系图

- [Flavor依赖关系图.md](/Users/birliigant/code/android/flavor_study/docs/Flavor依赖关系图.md:1)

内容：

- Variant 组合图
- Source Set 汇总图
- 资源优先级图
- 依赖叠加图

适合：

- 结合图形理解 Flavor
- 快速回忆 Variant 与依赖的关系

### 5. Manifest 合并示例

- [Manifest合并示例.md](/Users/birliigant/code/android/flavor_study/docs/Manifest合并示例.md:1)

内容：

- Manifest 在 Flavor 下的合并机制
- 推荐的 Manifest 分层方式
- 常见冲突和处理方式
- 在当前项目里下一步最值得补的 Manifest 示例

适合：

- 想把 Flavor 用到组件声明层
- 想理解 Manifest Merger 在多环境项目中的作用

### 6. BuildConfig 与 manifestPlaceholders

- [BuildConfig与manifestPlaceholders示例.md](/Users/birliigant/code/android/flavor_study/docs/BuildConfig与manifestPlaceholders示例.md:1)

内容：

- `BuildConfig` 和 `manifestPlaceholders` 的职责区别
- 典型配置写法
- 两者如何在真实项目中配合
- 当前项目下一步最值得添加的字段

适合：

- 想把环境配置做得更像真实项目
- 容易混淆“代码配置”和“Manifest 配置”的使用边界

## 当前文档结构

```text
docs/
├── index.md
├── Variant速查.md
├── Flavor原理.md
├── Flavor依赖关系图.md
├── Manifest合并示例.md
└── BuildConfig与manifestPlaceholders示例.md
```

## 后续可继续补充的文档

下面这些方向后面都很适合继续扩展：

- `多渠道图标与文案隔离示例.md`
- `真实项目中的Flavor拆分建议.md`
- `常见Flavor踩坑清单.md`

如果后续这些内容在项目里落地，我会继续默认放在 `docs/` 目录下。
