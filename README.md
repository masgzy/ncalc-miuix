![Wallpaper](art/wallpaper.png)

# NCalc++ Calculator (ncalc-miuix)

[![CI](https://github.com/masgzy/ncalc-miuix/actions/workflows/ci.yml/badge.svg)](https://github.com/masgzy/ncalc-miuix/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/masgzy/ncalc-miuix?include_prereleases)](https://github.com/masgzy/ncalc-miuix/releases)
[![Kotlin](https://img.shields.io/badge/kotlin-2.4.21-7F52FF)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/jetpack%20compose-1.12-4285F4)](https://developer.android.com/compose)
[![miuix](https://img.shields.io/badge/UI-miuix%200.9.4-FF6900)](https://github.com/compose-miuix-ui/miuix)
[![API](https://img.shields.io/badge/API-27%20to%2036-3DDC84)](https://developer.android.com/about/versions)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)

简体中文 | [English](README_EN.md)

> [!CAUTION]
> **签名密钥更换（alpha.4+sig 起）**：此前 CI 构件使用的共享签名密钥存在泄露风险；目前没有已知的实际泄露事件。Android 不允许不同签名证书的 APK 覆盖安装。升级前请备份需要保留的数据，卸载旧版后再安装新 APK。若不想卸载，可在兼容设备上尝试 [LSPosed CorePatch N](https://github.com/LSPosed/CorePatch/releases) 的签名校验补丁；需要相应系统支持，项目未保证所有设备都可用。CI 测试包使用独立 `.ci` 包名和 CI 签名，可与正式版并装。

## 项目简介

**NCalc++** 是经典开源计算器 [ncalc / Calculator N+](https://github.com/tranleduy2000/ncalc)（TranLeDuy）的现代重写版：

- **UI 全部重写**：Kotlin + Jetpack Compose + [miuix](https://github.com/compose-miuix-ui/miuix)（HyperOS 设计风格的 Compose Multiplatform 组件库），替换掉原版 2017 年的 Java + support 库界面
- **数学内核复用**：继续使用原项目打包好的 Symja CAS 引擎 AAR（`symja/` 模块），精确整数运算、分数、函数求值等能力与原版一致
- **为小屏设备优化**：专为 385×320、88ppi、约 5.71in 的 Android 8.1（API 27）手表类设备设计，全 weight 布局 + 自动缩放字号，在 320–560dp 宽度的近方形屏幕上都能正常使用

原 Java 工程完整保留在 [`legacy/`](legacy/) 目录中供参考（因 jcenter 关停已无法构建），不再参与编译。

## 功能特性

| 模块 | 说明 |
| --- | --- |
| 计算器 | 实时结果预览；精确整数（9^999 不丢精度）；小数与科学计数法自动切换；`sin cos tan ln log √ π ^`；RAD/DEG 角度模式一键切换；括号配平 |
| 图形绘制 | y = f(x) 曲线绘制，纵轴自适应缩放（百分位截断防止尖峰压扁视图），间断点自动断开；横向平移、双指缩放（以捏合点为锚）、双击复位 |
| 方程求解 | 一元方程与方程组（`;` 分隔，如 `x+y=5;x-y=1`），自动识别变量，Symja 精确解输出；精确/小数一键切换（逐根数值化） |
| 矩阵运算 | 行列式、逆矩阵、转置、行最简形（RREF）；单元格支持 `1/2`、`sqrt(2)`、`2^10` 等表达式 |
| 历史 | 持久化保存最近 100 条计算，点按任意记录可回填到计算器继续计算 |
| 单位换算 | 8 大类 50+ 单位：长度、质量、温度、面积、体积、速度、时间、数据（KB/KiB 双制式），位于工具页 |
| 设置 | 主题（跟随系统 / 浅色 / 深色）、按键振动反馈、清空历史 |
| 多语言 | 简体中文、English、Deutsch、Español、Français、Polski、Русский、Tiếng Việt |

## 技术栈

| 组件 | 版本 |
| --- | --- |
| Kotlin | 2.4.21（含 Compose 编译器插件） |
| Android Gradle Plugin | 9.5.2 |
| Gradle | 9.9.2 |
| miuix | 0.9.4（`miuix-ui` / `miuix-preference`） |
| androidx.compose | 1.12（由 miuix 传递对齐，无需 BOM） |
| minSdk / targetSdk / compileSdk | 27 / 36 / 37.2 |

## 构建

要求：JDK 17+，Android SDK（platform 37）。

```bash
# 调试包
./gradlew assembleDebug

# 签名的 release 包（读取环境变量，CI 中自动配置）
KEYSTORE_FILE=/path/to/keystore.jks \
KEYSTORE_PASSWORD=... \
KEY_ALIAS=... \
KEY_PASSWORD=... \
./gradlew assembleRelease
```

产物位于 `app/build/outputs/apk/`。

## CI / 签名

[`.github/workflows/ci.yml`](.github/workflows/ci.yml) 提供 Tests & Build 流水线：

- 单元测试 → `assembleDebug` + `assembleRelease` → Lint（非阻塞）→ 上传 APK 制品（保留 30 天）
- 所有 Action 均为 node24 运行时版本（checkout v7 / setup-java v6 / setup-gradle v6 / upload-artifact v7），不会出现 Node.js 20 弃用警告
- **自动签名**：在仓库 Secrets 中配置 `KEYSTORE_BASE64`（`.jks` 文件的 Base64）、`KEYSTORE_PASSWORD`、`KEY_ALIAS`、`KEY_PASSWORD`，release 包会自动签名；Secret 不可用时（如 fork PR）自动降级为未签名包
- 密钥仅写入 `$RUNNER_TEMP` 并在任务结束后清理，不出现在日志或制品中
- 流水线带 `hashFiles` 守卫与并发取消

## 项目结构

```
├── app/                    # 新版应用（Kotlin + Compose + miuix）
│   └── src/main/
│       ├── java/io/github/masgzy/ncalcplus/
│       │   ├── calc/       # 计算器界面 + Symja 求值封装
│       │   ├── graph/      # 图形绘制（Canvas 采样绘图）
│       │   ├── tools/      # 工具页：方程求解 / 矩阵运算
│       │   ├── convert/    # 单位换算（8 类别单位表）
│       │   ├── history/    # 历史记录
│       │   ├── settings/   # 设置
│       │   ├── data/       # SharedPreferences 持久化
│       │   └── ui/         # 主题、导航图标、通用组件
│       └── res/            # 8 语言字符串资源 + 图标
├── symja/                  # Symja CAS 引擎 AAR 包装模块（复用原项目产物）
├── legacy/                 # 原 Java 工程（不再参与构建，仅供查阅）
└── .github/workflows/      # CI（Tests & Build）
```

## 致谢

- [TranLeDuy/ncalc](https://github.com/tranleduy2000/ncalc) — 原始项目与 Symja 引擎产物
- [compose-miuix-ui/miuix](https://github.com/compose-miuix-ui/miuix) — HyperOS 风格 Compose 组件库
- [axkr/symja_android_library](https://github.com/axkr/symja_android_library) — 计算机代数引擎
- [SukiSU-Ultra](https://github.com/SukiSU-Ultra/SukiSU-Ultra) — miuix 在 Android 应用中的工程化参考

## 许可证

[GNU GPL v3](LICENSE)。原项目 `Calculator N+` 采用 GPL-3.0，本项目及 `legacy/` 目录沿用相同许可证。

		Copyright 2017 Tran Le Duy
		Copyright 2026 Masgzy

	This program is free software: you can redistribute it and/or modify
	it under the terms of the GNU General Public License as published by
	the Free Software Foundation, either version 3 of the License, or
	(at your option) any later version.
