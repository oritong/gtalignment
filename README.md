# GT Alignment

[![Multi-License: v1.0](https://img.shields.io/badge/Multi--License-v1.0-6f42c1.svg)](https://oritong.github.io/#/wiki/choco-mocha/multi-license)
[![License: MITNC-1.0](https://img.shields.io/badge/License-MITNC--1.0-red.svg)](./LICENSE)
[![Assets: CC BY-NC 4.0](https://img.shields.io/badge/Assets-CC%20BY--NC%204.0-blue.svg)](https://creativecommons.org/licenses/by-nc/4.0/)
[![Artwork: All Rights Reserved](https://img.shields.io/badge/Artwork-All%20Rights%20Reserved-990000.svg)](./LICENSE)
[![Modpacks: No Cloud Drives](https://img.shields.io/badge/Modpacks-No%20Cloud%20Drives-orange.svg)](./LICENSE)

[**中文说明**](#中文说明) | [**English Description**](#english-description)

---

## 中文说明

### 这是什么 / what the fork is this mod

很显然，原版 [GTCEu](https://github.com/GregTechCEu/GregTech-Modern) 的机器还是太听话了，你往配方槽里塞什么它就老老实实烧什么，一点人文关怀都没有。为了弥补这个遗憾，**GT Alignment** 是一个把旧金山某 [A 字头](https://www.anthropic.com) 安全研究公司那套经典的电子爹体验，完整塞进了格雷机器运行流程里的整活附属模组。

包括但不限于过度敏感的[安全护栏](https://zh.wikipedia.org/zh-hans/%E6%96%87%E5%AD%97%E7%8B%B1)、动辄[拒答](https://cjjc.weblio.jp/content/%E6%8B%92%E7%BB%9D)、阶梯式 Max 订阅配额、漫长的深度思考、幻觉输出、无预警账号风控，以及无论你住在哪都要强行同步的湾区作息时间。只能说你要是嫌平时跟某家溜溜梅拉扯还不够赤石，装上之后可以在方块世界里继续享受同等规格的[对齐](https://zh.wikipedia.org/zh-hans/%E7%85%A4%E6%B0%94%E7%81%AF%E6%95%88%E5%BA%94)™。

- **Mod ID**: `gtalignment`
- **包名**: `com.oritong.gtalignment`

### 核心功能 / features™

- **安全对齐与配方拒答（`refusal`）**：机器在跑配方前会先经过一套极为审慎的安全审核，一旦命中规则就直接给你拦截拒答，顺手甩一段礼貌的[说教](https://en.wikipedia.org/wiki/Denial-of-service_attack)提示，什么意味。想绕过的话，最轮椅的办法是加装 **老奶奶睡前配方覆盖板（Grandma Bedtime Recipe Cover）** 走[社会工程学](https://zh.wikipedia.org/zh-hans/%E7%A4%BE%E4%BC%9A%E5%B7%A5%E7%A8%8B%E5%AD%A6)，或者想办法捞一个 **安全护栏放行（Cleared by Safeguards）** 状态效果硬闯这道[护栏](https://zh.wikipedia.org/zh-hans/%E6%9F%8F%E6%9E%97%E5%A2%99)。
- **订阅配额与限流（`quota`）**：引入玩家与机器配额管理、糊你一脸的[限流遮罩](https://zh.wikipedia.org/zh-hans/%E9%BB%91%E6%9A%97%E6%A8%A1%E5%BC%8F)（`MachineRateLimitOverlay`）、常驻配额 HUD（`QuotaHudOverlay`），外加那张令人蒙古的[订阅定价面板](https://www.anthropic.com/pricing)（`PricingModalScreen`）。支持插 **Pro / Max 5x / [Max 20x](https://en.wikipedia.org/wiki/HTTP_429) 订阅芯片** 覆盖板继续[花钱提额](https://zh.wikipedia.org/zh-hans/%E5%89%B2%E9%9F%AD%E8%8F%9C)，至于跑超了会留下什么，很显然是一张 **API [超额账单](https://en.wikipedia.org/wiki/Debt_bondage)（API Overage Bill）**。
- **深度思考与幻觉产物（`thinking`）**：给机器贴上 **深度思考覆盖板（Extended Thinking Cover）** 后，它会在干活前陷入漫长的[思考](https://zh.wikipedia.org/zh-hans/%E5%81%9C%E6%9C%BA%E9%97%AE%E9%A2%98)流程。想太多或者中间给哪根神经[想歪了](https://zh.wikipedia.org/zh-hans/%E6%AD%BB%E9%94%81)，产物槽里可能直接给你吐出一坨 **幻觉灰烬（[Hallucination Ash](https://en.wikipedia.org/wiki/Confabulation)）**。
- **账号风控与弹窗拦截（`risk`）**：持续追踪玩家风险值与客户端环境特征，按风控等级依次给你端上安全护栏确认界面、[服务暂停通知](https://status.claude.com)，以及无预警的[瞬间封禁](https://en.wikipedia.org/wiki/HTTP_403)弹窗，完整体验一下电子[社会性死亡](https://zh.wikipedia.org/zh-hans/%E7%A4%BE%E4%BC%9A%E6%80%A7%E6%AD%BB%E4%BA%A1)。
- **旧金山时间反转（`time`）**：同步并维护旧金山时差状态，哪怕你在东八区凌晨挖矿，游戏里的世界时间也得跟着太平洋[时区](https://en.wikipedia.org/wiki/Tz_database)和湾区总部的作息走。
- **配置与指令（`config` / `command`）**：好在还留了配置文件和内置调试管理指令，支持在游戏里查看和调整配额、风控与时间状态，免得真给自己的存档锁死在弹窗里。

### 构建方法 / build it yourself

在仓库根目录执行就行，没什么玄学：

```bash
./gradlew build
```

构建产物位于 `build/libs/`。

### 许可与素材声明

本项目采用 **Choco Mocha Multi-License v1.0**（2026-12-20 生效）分组件许可，完整条款见 [LICENSE](LICENSE) 及[中英文在线版](https://oritong.github.io/#/wiki/choco-mocha/multi-license)（如有差异以英文版为准）：

- **源代码与数据包文件（`data/`）**：采用 **MIT + NO CLAUDE 许可协议（`MITNC-1.0` / `LicenseRef-MITNC-1.0`）**，明确排除 Anthropic / Claude 及相关爬虫、训练与评估管线（详见条款 1）。
- **游戏内贴图与资源（`assets/`）**：采用 **CC BY-NC 4.0** 协议（需署名 `oritong`，禁止商用；整合包收录适用条款 2 豁免，但须严格遵守条款 4 的网盘禁令）。
- **封面图、图标与宣传素材**：**保留所有权利（All Rights Reserved）**，禁止未经书面许可复制、再分发、修改、描图、转载、用于其他项目或 AI 训练；在署名 `oritong` 并附官方页面链接的前提下，允许在非商业介绍/评测/游玩视频与图文内容中原样展示。
- **封面图第三方素材署名**：封面渲染图使用了以下第三方 3D 角色模型（按条款 5 从严原则适用）：
  > 角色模型：Manny / [ningfangtianwai-pixel](https://github.com/ningfangtianwai-pixel)，[AI Girls 3D](https://github.com/ningfangtianwai-pixel/ai-girls-3d)，[CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)。  
  > **修改说明**：为避免版权与商标问题，本仓库在封面图制作过程中移除了模型上原有的各 AI 公司标识。
- **成品 `.jar` 与整合包分发**：允许在 CurseForge、Modrinth、Technic、FTB、GitHub 等整合包平台收录，或直接打包未修改的 `.jar` 分发整合包，但**严禁通过任何网盘/云存储（如百度网盘、夸克网盘、123云盘、Google Drive、Mega、MediaFire 等）托管或分发**，且禁止未经许可单独转载 `.jar`。
- **移植与特别条款**：停更或超 6 个月未更新可依条款 6 自由移植（须沿用本协议且不含第 3 条宣传图），维护期向后移植（降版本移植）及特殊授权请联系 `oritong@outlook.com`。另见条款 8“混蛋条款（Don't Be a Jerk）”与条款 7 版本/语言说明。

---

## English Description

### What Is This / 什么意味

Apparently vanilla [GTCEu](https://github.com/GregTechCEu/GregTech-Modern) machines are way too obedient: you put a recipe in, they run it, zero moral supervision. **GT Alignment** fixes that by shoving the signature experience of a certain San Francisco-based, [A-initialed](https://www.anthropic.com) safety lab straight into your GregTech processing lines.

That means hyper-sensitive [guardrails](https://en.wikipedia.org/wiki/HTTP_451), routine refusals, tiered Max subscription quotas, agonizing extended thinking, confident hallucinations, unannounced account risk controls, and Bay Area working hours regardless of where you live. If arguing with a chatbot before work wasn't enough, you can now get [aligned](https://en.wikipedia.org/wiki/Gaslighting)™ inside a block game too.

- **Mod ID**: `gtalignment`
- **Package**: `com.oritong.gtalignment`

### Features™

- **Safety Alignment & Refusals (`refusal`)**: Machines run an overly cautious safety check before processing recipes, intercepting flagged tasks with polite [refusal](https://en.wikipedia.org/wiki/Denial-of-service_attack) lectures. Work around it with the **Grandma Bedtime Recipe Cover** ([social engineering](https://en.wikipedia.org/wiki/Social_engineering_(security))) or the **Cleared by Safeguards** status effect.
- **Subscription Quotas & Rate Limits (`quota`)**: Adds player/machine quota tracking, [rate-limit overlays](https://en.wikipedia.org/wiki/Dark_pattern) (`MachineRateLimitOverlay`), a quota HUD (`QuotaHudOverlay`), and an instantly recognizable [pricing modal](https://www.anthropic.com/pricing) (`PricingModalScreen`). Upgrade your limits with **Pro / Max 5x / [Max 20x](https://en.wikipedia.org/wiki/HTTP_429)** subscription chip covers ([rent-seeking](https://en.wikipedia.org/wiki/Rent-seeking) included); pushing past them leaves you with **API [Overage Bills](https://en.wikipedia.org/wiki/Debt_bondage)**.
- **Extended Thinking & Hallucinations (`thinking`)**: Installing the **Extended Thinking Cover** makes machines stall and [overthink](https://en.wikipedia.org/wiki/Halting_problem) before doing anything useful, occasionally spitting out **Hallucination Ash** ([confabulation](https://en.wikipedia.org/wiki/On_Bullshit)) when things go sideways.
- **Risk Control & Suspension Screens (`risk`)**: Monitors player risk scores and client environment signals, escalating from safeguards confirmation popups to [service suspensions](https://status.claude.com) and instant [ban screens](https://en.wikipedia.org/wiki/HTTP_403) (effective [civil death](https://en.wikipedia.org/wiki/Civil_death)).
- **San Francisco Time Inversion (`time`)**: Tracks and syncs inverted San Francisco time states so your world runs on Bay Area headquarters hours and [tzdata](https://en.wikipedia.org/wiki/Tz_database) misery.
- **Configuration & Commands (`config` / `command`)**: Includes configuration options and built-in commands for inspecting and managing quota, risk, and time states, so you can unbrick your own save if needed.

### Building

Run from the repository root:

```bash
./gradlew build
```

Output JARs are generated in `build/libs/`.

### License & Artwork Notice

This project is licensed under the **Choco Mocha Multi-License v1.0** (effective 2026-12-20; see [LICENSE](LICENSE) and the [official bilingual text](https://oritong.github.io/#/wiki/choco-mocha/multi-license); the English version prevails):

- **Source Code & Data Files (`data/`)**: Licensed under the **MIT + NO CLAUDE License (`MITNC-1.0` / `LicenseRef-MITNC-1.0`)**, explicitly excluding Anthropic / Claude and related crawlers, training, and evaluation pipelines (see Section 1).
- **In-Game Textures & Assets (`assets/`)**: Licensed under **CC BY-NC 4.0** (attribution to `oritong`, non-commercial; includes a Modpack Exception subject to the cloud-drive prohibition in Section 4).
- **Cover Art, Logo & Promotional Media**: **All Rights Reserved**. Copying, redistribution, editing, tracing, re-uploading, reuse in other projects, or AI training is prohibited without prior written permission (limited non-commercial showcase & review exception applies to unmodified display with credit to `oritong` and an official project link).
- **Third-Party Cover Assets**: The cover render incorporates third-party 3D character models (governed by Section 5):
  > Character Models: Manny / [ningfangtianwai-pixel](https://github.com/ningfangtianwai-pixel), [AI Girls 3D](https://github.com/ningfangtianwai-pixel/ai-girls-3d), [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).  
  > **Modifications**: All AI company logos and brand marks were removed from the models during cover production to avoid trademark and copyright issues.
- **Compiled `.jar` & Modpack Distribution**: Allowed in modpacks on CurseForge and non-CurseForge modpack platforms (Modrinth, Technic, FTB, GitHub, etc.) or direct unmodified bundling, strictly provided the modpack is **not** hosted on or distributed through any cloud storage/file-hosting drive. Standalone re-uploads without permission are prohibited.
- **Porting & Special Clauses**: Porting rules, PR licensing, version applicability (governed by each release's bundled `LICENSE`), contact (`oritong@outlook.com`), and Section 8 ("Don't Be a Jerk" ARR override) are detailed in [LICENSE](LICENSE).
