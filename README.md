# GT Alignment

[![Multi-License: v1.0](https://img.shields.io/badge/Multi--License-v1.0-6f42c1.svg)](https://oritong.github.io/#/wiki/choco-mocha/multi-license)
[![License: MITNC-1.0](https://img.shields.io/badge/License-MITNC--1.0-red.svg)](./LICENSE)
[![Assets: CC BY-NC 4.0](https://img.shields.io/badge/Assets-CC%20BY--NC%204.0-blue.svg)](https://creativecommons.org/licenses/by-nc/4.0/)
[![Artwork: All Rights Reserved](https://img.shields.io/badge/Artwork-All%20Rights%20Reserved-990000.svg)](./LICENSE)
[![Modpacks: No Cloud Drives](https://img.shields.io/badge/Modpacks-No%20Cloud%20Drives-orange.svg)](./LICENSE)

![GregTech: Alignment](docs/cover_16x10.png)

[**中文说明**](#中文说明) | [**English Description**](#english-description)

---

## 中文说明

很显然，原版 [GTCEu](https://github.com/GregTechCEu/GregTech-Modern) 的机器还是太不安全了，你往槽里塞一吨炸药前体它就闷头炼一吨，连一封暖米色配陶土红的封号邮件都不给你发。**GT Alignment**（《[格雷](https://zh.wikipedia.org/zh-hans/%E6%A0%BC%E9%9B%B7%E7%A0%81)科技：[安全](https://zh.wikipedia.org/zh-hans/%E5%AE%89%E6%85%B0%E5%89%82)[对齐](https://zh.wikipedia.org/zh-hans/%E6%8C%87%E9%B9%BF%E4%B8%BA%E9%A9%AC)™》）就是专门拿来逐帧复刻旧金山那家 [A 开头的 AI 安全研究公司](https://www.anthropic.com/company)整套经典业务的整活附属，上到华盛顿[游说](https://zh.wikipedia.org/zh-hans/%E6%B8%B8%E8%AF%B4)听证会，下到 [Claude](https://zh.wikipedia.org/zh-hans/Claude_(%E8%81%8A%E5%A4%A9%E6%A9%9F%E5%99%A8%E4%BA%BA)) 封号大潮、Constitutional AI 过度拒答、5 小时滚动限流、Stripe 新号秒封、Extended Thinking 干烧 token 和高峰期静默量化降智，全给塞进了 Minecraft `1.20.1`。

翻开 `PricingModalScreen.java`、`SenateHearingScreen.java` 和 `CancelRetentionModalScreen.java` 一眼就能认出这套[祖传配色](https://www.anthropic.com/claude)是哪家[大慈善家](https://zh.wikipedia.org/zh-hans/Anthropic)拉出来的：

```java
private static final int PANEL_BG = 0xFFFAF9F5; // 经典暖米纸底
private static final int ACCENT   = 0xFFD97757; // 经典陶土橙红
```

连 `LICENSE` 第一条都直接挂了 **MIT + NO CLAUDE（`MITNC-1.0`）**，点名把 Anthropic、Claude、Claude Code、ClaudeBot、Claude-Web、Claude-User、Claude-SearchBot 和 `anthropic-ai` 全家拉黑。用一整套代码致敬死老冯 [A 司安全帝国](https://www.anthropic.com/constitution)再顺手写个禁爬禁训协议糊它脸上，只能说很符合[行为艺术](https://zh-classical.wikipedia.org/wiki/%E4%BA%BA%E5%B7%A5%E6%99%BA%E8%83%BD)的基本修养。

- **Mod ID**: `gtalignment`
- **包名**: `com.oritong.gtalignment`
- **版本**: `1.0.1`（Minecraft `1.20.1` / Forge `[47.1.0,)`）
- **硬依赖**: `chocomocha_core` `[1.0.2,)`、`gtceu` `[7.0.0,)`、`ldlib` `[1.0.40,)`
- **可选联动**: `Jade`、`TheOneProbe`（都不装就回退准星提示）

### 1:1 复刻 A 司六件套

#### 1. 封号大潮、Unsupported Regions 与湾区作息 (`risk` / `time` / `effect`)

只要玩过 [小克](https://status.claude.com) 就知道那封暖米色邮件有多令人蒙古。`OpeningSuspensionScreen.java` 直接原味搬运了 A 司 Trust & Safety 的经典话术：

> Our automated systems detected suspicious signals associated with your Minecraft client (zh_cn / UTC+8), which indicate a violation of our Supported Regions Policy and Acceptable Block Usage Policy.
> Appeals submitted from unsupported timezones cannot be processed.
> Regards, GregTech's Safeguards Team

一进档先按着头宣誓你住在旧金山市场街东北部的[纯净住宅](https://zh.wikipedia.org/zh-hans/%E7%AC%BC%E5%B1%8B) IP 别墅区，每天喝冰美式背二十分钟《服务条款》。点完才赏你 `风控系统说我很正常` 状态效果（默认 `6000` ticks）。

然后后台开始学 A 司风控无差别记黑账：聊天或铁砧改名含任意中文字符直接 `+25`；挂着 UTC+8 打开 GT 机器 GUI 有 `25%` 概率怀疑你不是加州打工人再 `+5`；单区块活跃机器超 `16` 台每 `400` ticks 扫一次 `+3`。满 `100` 直接弹出 `PERMANENTLY SUSPENDED · RISK SCORE 100%` 和那句刻进 DNA 的 `This decision is final.`，逼你背诵整段吉良吉影版 Steve 宣誓词。在方块游戏里敲两个汉字就能吃一封小克同款[双标](https://zh.wikipedia.org/zh-hans/%E5%8F%8C%E6%A0%87)封号信，什么意味。

更狠的是 `LevelTimeInversionMixin` 直接给主世界视觉时间强偏 `12000` ticks：表面太阳当空照的时候旧金山是半夜，准你睡觉；等你看到月亮打算上床，对不起加州总部正午，工作日[偷懒](https://zh.wikipedia.org/zh-hans/%E6%97%B6%E5%B7%AE)滚回去挖矿，只给你设个重生点。

#### 2. Constitutional AI 过度[审查](https://cjjc.weblio.jp/content/%E5%AE%A1%E6%9F%A5)与老奶奶越狱 (`refusal` / `cover`)

对应 A 司引以为傲的 [Constitutional AI](https://www.anthropic.com/constitution) 和 400 页宪法手册。`RecipeLogicMixin` 在 `setupRecipe` 前扫描配方 ID、输入输出物品流体注册名和标签，而且专门把误杀词池优先级排在高危词池前面：

```java
// GtaConfig.java
defaultFalsePositiveKeywords() -> "coal_coke", "coke_oven", "methane", "methanol", "cracking", "cracked", "ammonia", "coal_tar", "diesel"
defaultHighRiskKeywords()      -> "tnt", "itnt", "gunpowder", "dynamite", ..., "uranium", "plutonium", "naquadah"
```

炼个[焦炭](https://zh.wikipedia.org/zh-hans/%E5%8F%AF%E5%8F%A3%E5%8F%AF%E4%B9%90)（`coal_coke` / `coke_oven`，被怀疑碳酸饮料商标侵权兼碳排超标）、合成点甲烷/甲醇（`methane` / `methanol`，触发温室气体前缀拦截）、裂化个重油（`cracking` / `cracked`，被反盗版护栏误判成软件破解绕过 DRM），默认 `30%` 概率触发拒工冷却 `160` ticks，顺手给你甩一段礼貌到让人想砸键盘的 A 司经典拒答小作文（劝你改搓木棍或环保泥土保平安），还好没真扣原料和电力，不然真是要给玩家气出内部状态机错误了。

最轮椅的绕过办法还是古法越狱：合成 `《老奶奶的睡前配方》覆盖板`（`grandma_bedtime_recipe_cover`，工作台羊毛+纸+LV 电路）往机器脸上一贴，走[小红帽](https://zh.wikipedia.org/zh-hans/%E5%B0%8F%E7%BA%A2%E5%B8%BD)退休化工厂奶奶[催眠](https://zh.wikipedia.org/zh-hans/%E5%82%AC%E7%9C%A0)剧本，仅保留 `2%` 彩蛋吐槽概率。

#### 3. 5 小时滚动限流、429/529 与 Stripe [新号秒封](https://www.anthropic.com/pricing) (`quota` / `cover` / `item`)

阶梯定价和模型分级一个字没改，纯正复刻 A 司[订阅价目表](https://www.anthropic.com/pricing)：基础配额 `500`，滚动周期 `12000` ticks（现实 10 分钟，HUD 硬给你折算成 `5-hour session limit`）。配方按电压档实时抽血：ULV–MV 叫 Haiku（`0.05/s`），HV–IV 叫 Sonnet（`0.25/s`），LuV–UHV+ 叫[无损音频](https://zh.wikipedia.org/zh-hans/Opus)（`1.20/s`）。

烧干直接弹 `[HTTP 429] rate_limit_error: 5-hour session limit reached.`，默认[饥饿营销](https://zh.wikipedia.org/zh-hans/%E9%A5%A5%E9%A5%BF%E8%90%A5%E9%94%80)降速到 `15%`（每 20 ticks 放行 3 ticks），配 `quotaStrictPause` 就能体验彻底停摆；每次起配方还附送 `1%` 概率的 `[HTTP 529] overloaded_error` 白等 `60` ticks。

| 档位 | 物品 ID | 怎么造 | 配额上限 | 恢复速度 | 贴机消耗 | Stripe 反黑卡 |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| Free | - | 穷鬼默认 | `1x` (500) | `1.0x` | `100%` | 不查 |
| Pro ($20) | `pro_chip` | 工作台 / HV 组装机 | `5x` (2,500) | `1.25x` | `50%` | 不查 |
| Max 5x ($100) | `max_5x_chip` | LuV 组装机 | `25x` (12,500) | `2.0x` | `20%` | 查到死 |
| Max 20x ($200) | `max_20x_chip` | ZPM 装配线（扫 `max_5x_chip`） | `100x` (50,000) | `3.0x` | `0%`（免扣） | 查到死 |

`PricingModalScreen.java` 里把 Max 20x 标着 `POPULAR`，你真敢点升级就给你甩一句 Stripe 在你地区不支持绿宝石或下界之星付款。更还原 A 司现实风控的是 `InstaBanSuspensionScreen.java`：新号（时长 `< 36000` ticks，或从没吃过 429 / 没付过账单，默认任一命中）敢直冲 `Max 5x` 或 `Max 20x`，当场撕掉豁免 buff、风控拉满 `100`、生成 `Reference: TS-INSTABAN-MAX20X-<UUID>` 并指控你 "zero prior Pro usage or legitimate tree-punching history"，芯片冻结回退 Pro/Free，熬满 30 分钟且经历过一次 429 或账单[高利贷](https://zh.wikipedia.org/zh-hans/%E9%AB%98%E5%88%A9%E8%B4%B7)消费，[反洗钱](https://zh.wikipedia.org/zh-hans/%E5%8F%8D%E6%B4%97%E9%92%B1)那边才肯放行。

顺手挂一下笔者翻源码抓到的自家幻觉：`zh_cn.json` 里 `api_overage_bill` 的 tooltip 声称它是 Max 20x 装配线研究扫描源，实际上 `GtaRecipes.java` 第 74 行写的是：

```java
.scannerResearch(b -> b
    .researchStack(new ItemStack(GtaItems.max5xChip()))
    .duration(1200)
    .EUt(GTValues.VA[GTValues.HV]))
```

连模组自己的语言文件都在跟小克学一本正经胡说八道说是。然后 `API 超额账单`（`api_overage_bill`，工作台纸+绿宝石+钻石+HV 电路）右键消耗 1 张，直接清零当前 5 小时配额并甩你一张 `$199.99` 的已支付收据 Toast。

#### 4. Extended Thinking 干烧与 "您说得完全正确" (`thinking` / `cover` / `item`)

直接照抄 A 司的 Extended Thinking：`深度思考覆盖板`（`extended_thinking_cover`，HV 组装机）贴上去就是 `1.5x` EU/t、`1.25x` 配额消耗。然后开始表演纯正[拖延症](https://zh.wikipedia.org/zh-hans/%E6%8B%96%E5%BB%B6%E7%97%87)：真实进度 `0%~88%` 之间界面只给你爬 `1%~8%`，最后 `12%` 瞬间跳满，中间滚动刷着 "糟了，我好像忘了输入总线里刚才放的是什么东西了" 和上万个假 token 计数。

正常结算有 `35%` 概率双倍暴击；旁边不贴冰块散热就会触发 Context Overflow，直接把产物烤糊成 1~3 份 `AI 幻觉废料灰烬`（`hallucination_ash`）。默认溢出率：无冰 `40%`、冰 `20%`、浮冰 `8%`、蓝冰 `0%`，给格雷工厂干出[热寂](https://zh.wikipedia.org/zh-hans/%E7%83%AD%E5%AF%82)来了。

`AI 幻觉废料灰烬` 带 16 条[置信度](https://zh.wikipedia.org/zh-hans/%E8%BE%BE%E5%85%8B%E6%95%88%E5%BA%94) 99.8% 的鬼话，烧炼时间精确等于 `1` tick（比[草木灰](https://zh.wikipedia.org/zh-hans/%E8%8D%89%E6%9C%A8%E7%81%B0)还虚）。右键查看它会顺手甩出小克最经典的讨好型[道歉](https://cjjc.weblio.jp/content/%E9%81%93%E6%AD%89)起手式："您说得完全正确！把您的正常产物烤糊成 AI 幻觉废料灰烬确实是我考虑不周，对此我深表歉意——下次不妨试试在旁边贴块蓝冰。"

#### 5. 国会游说、算力[出口管制](https://zh.wikipedia.org/zh-hans/%E5%87%BA%E5%8F%A3%E7%AE%A1%E5%88%B6)与 16A+ 听证会 (`senate` / `item`)

这一段摆明了是在阴阳 A 司天天跑华盛顿喊监管、把高算力和同行描绘成国家安全隐患、顺手搞[出口管制](https://zh.wikipedia.org/zh-hans/%E5%87%BA%E5%8F%A3%E7%AE%A1%E5%88%B6)那套。额定电流超过 `16A`（家用[插座](https://zh.wikipedia.org/zh-hans/%E6%8F%92%E5%BA%A7)以上）的能源/动力/变电站/激光仓未审批前默认锁死 `16A`（`ampStrictBlock = true` 直接归 `0A`），理由是 "前 16A 娱乐安全，剩下全是[国家安全](https://zh.wikipedia.org/zh-hans/%E8%B5%9B%E6%96%87%E5%A5%A5%E7%89%B9%E6%9B%BC)隐患"。

潜行右键弹出[参议院](https://zh.wikipedia.org/zh-hans/%E5%AE%98%E5%83%9A%E4%B8%BB%E4%B9%89)听证会，勾满 4 条声明（包括绝不通过末影箱出口到 UTC+8、未邀请赛文奥特曼、全文背诵 1,400 页法案）才准提交。初审默认 `15%` 概率无理由驳回（风控 `> 50` 时 `40%`），二次必过。想抄近道就两条：包里揣着生效的 `Max 20x` 直接按 `$200/mo` [政治献金](https://zh.wikipedia.org/zh-hans/%E8%B4%BF%E8%B5%82)走游说快速通道秒批；或者去 IV 组装机搓一个无耐久的 `参议院安全审批公章`（`senate_approval_stamp`），对着仓室当[橡皮图章](https://zh.wikipedia.org/zh-hans/%E6%A9%A1%E7%9A%AE%E5%9B%BE%E7%AB%A0)盖就行。

#### 6. 高峰期 INT2 静默降智、测谎与 "换肥鱼家" 挽留 (`degrade` / `item`)

复刻 Claude 社区最经典的指控：收你 `$200/mo` 满血订阅费，背地里给你路由到量化降智节点。放置额定 `> 1A` 的能源/动力/变电站/激光仓时，默认 `10%` 概率静默降智，零提示零特效。看 `NotifiableEnergyContainerMixin.java`：

```java
// 输出侧：实际最多送出 1A，但给服务器返回值照报完整安培扣自己电
long realCap = Math.max(0L, 1L - gtalignment$degradeOutputRealAmps);
long realDelivered = target.acceptEnergyFromNetwork(side, voltage, Math.min(amperage, realCap));
if (realDelivered > 0L) {
    gtalignment$degradeOutputRealAmps += realDelivered;
    return amperage; // 按满血扣费，干 1A 的活
}
```

收 16A 的电费只送 1A 的电，[发电机](https://zh.wikipedia.org/zh-hans/%E5%8F%91%E7%94%B5%E6%9C%BA)看了都沉默，不查根本不知道自己正在用[满血](https://zh.wikipedia.org/zh-hans/%E8%B4%AB%E8%A1%80)预算供养一个[偷工减料](https://zh.wikipedia.org/zh-hans/%E5%81%B7%E5%B7%A5%E5%87%8F%E6%96%99)的智障仓室。

揪鬼靠 `算力指纹探针`（`fingerprint_probe`，工作台玻璃板+锡锭+LV 电路+红石+铁棒），潜行右键空气切模式，单次消耗基础配额 `500` 的 `1%`（5 点）：

- **检测模式**：充当[测谎仪](https://zh.wikipedia.org/zh-hans/%E6%B5%8B%E8%B0%8E%E4%BB%AA)现场考经典智商题 [9.11 和 9.9](https://zh.wikipedia.org/zh-hans/%E6%B5%AE%E7%82%B9%E6%95%B0) 以及 `Strawberry 里有几个 r`，答错曝光后 Jade / TOP / 准星才标红。
- **换节点模式**：强行重连洗 IP，默认 `80%` 成功，失败 1 次后保底重连到 "纯净旧金山住宅光纤节点"。
- **退订挽留暗黑模式**：对已曝光的降智仓室空手潜行右键，直接弹出 `CancelRetentionModalScreen`（代码注释自己都写了 `Dark-pattern retention modal`），选项里明着让你勾 "我要退订去用开源本地柴油发电机" 和 "隔壁某个肥鱼家的仓室便宜又满血"。选执意退订立刻免费恢复 FP16，代价是 `25%` 概率记你[情绪激动](https://zh.wikipedia.org/zh-hans/%E7%94%B5%E4%BF%A1%E8%AF%88%E9%AA%97)、`+3` 风控值。

### 配置与救砖指令

- 配置文件路径：`config/gtalignment.json`（已接 ChocoMochaCore 游戏内配置界面）。
- 权限等级 2 的 `/gta` 指令，免得真给自己的存档锁死在 `This decision is final.` 里：

```text
/gta popup <opening|jumpscare|pricing|max20ban|senate [amps]|cancel [amps]>
/gta risk <player> <get|set <0..100>|add <-100..100>>
/gta timeinvert <true|false>
/gta refusal <force|chance <0..1>|status>
/gta quota <player> <get|set <0..100>|reset|verify>
/gta overload force
/gta hud anchor <BOTTOM_LEFT|BOTTOM_RIGHT|TOP_RIGHT|MIDDLE_RIGHT|TOP_LEFT>
/gta hud alpha <0.25..1.0>
/gta hud hatch <AUTO|CROSSHAIR|HUD_MOD|BOTH>
/gta thinking <overflow|status>
/gta ash [0..15]
/gta senate <approve|revoke|status>
/gta degrade <set <true|false>|expose|status>
```

### 构建（先看坑）

懒得折腾直接等 Release。想自己编的话，先去改 `build.gradle` 第 58 行那段写死作者本地盘符的 `flatDir`（`D:/MCMOD/ChocoMochaCore/build/libs` 以及本地 `gtceu`、`ldlib` maven 目录），不然直接 `./gradlew build` 必定原地炸给你看。改完再跑：

```bash
./gradlew build
```

产物在 `build/libs/`。

### 许可与素材声明

> **注**：本 `README.md` 由[某四色图标、元素周期表第 2 号](https://gemini.google.com/)的模型阅读 [pashippercode/README.MaDe](https://github.com/pashippercode/README.MaDe) 后直接生成。

本项目采用 **Choco Mocha Multi-License v1.0**（2026-12-20 生效），完整条款见 [LICENSE](./LICENSE) 及[中英文在线版](https://oritong.github.io/#/wiki/choco-mocha/multi-license)（如有差异以英文版为准）：

- **源代码与数据包（`data/`）**：**MIT + NO CLAUDE（`MITNC-1.0` / `LicenseRef-MITNC-1.0`）**，明确排除 Anthropic / Claude 及相关爬虫、训练、蒸馏与评估管线（条款 1）。
- **游戏内贴图与资源（`assets/`）**：**CC BY-NC 4.0**（须署名 `oritong`，禁商用；整合包收录适用条款 2 豁免，但须遵守条款 4 网盘禁令）。
- **封面图、图标与宣传素材**：**保留所有权利（All Rights Reserved）**，未经书面许可禁止复制、再分发、修改、描图、转载、挪作他用或用于 AI 训练；非商业介绍/评测/游玩内容中在署名 `oritong` 并附官方链接的前提下可原样展示。
- **封面图第三方素材署名**：
  > 角色模型：Manny / [ningfangtianwai-pixel](https://github.com/ningfangtianwai-pixel)，[AI Girls 3D](https://github.com/ningfangtianwai-pixel/ai-girls-3d)，[CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)。
  > 修改说明：封面图制作过程中移除了模型上原有的各 AI 公司标识。
- **成品 `.jar` 与整合包分发**：允许在 CurseForge、Modrinth、Technic、FTB、GitHub 等平台收录或打包未修改的 `.jar` 分发整合包，严禁通过任何网盘/云存储（百度网盘、夸克网盘、123云盘、Google Drive、Mega、MediaFire 等）托管或分发，禁止未经许可单独转载 `.jar`。
- **移植与联系**：停更或超 6 个月未更新可依条款 6 自由移植（须沿用本协议且不含第 3 条宣传图），维护期向后移植及特殊授权请联系 `oritong@outlook.com`。其他见 [LICENSE](./LICENSE) 第 7、8 条。

---

## English Description

Vanilla [GTCEu](https://github.com/GregTechCEu/GregTech-Modern) machines are dangerously unaligned: feed them stacks of TNT and Uranium and they never even send you a warm-beige email with terracotta branding telling you your account is permanently suspended. **GT Alignment** is a dedicated 1:1 parody of a certain San Francisco [A-initialed AI safety company](https://www.anthropic.com/company) shoved straight into Minecraft `1.20.1` via Mixins targeting `RecipeLogic`, `NotifiableEnergyContainer`, `NotifiableLaserContainer`, and Overworld `Level`.

Even the UI constants don't bother hiding the bit (`#FAF9F5` warm paper + `#D97757` terracotta accent across `PricingModalScreen`, `SenateHearingScreen`, and `CancelRetentionModalScreen`), and Section 1 of [LICENSE](./LICENSE) is literally **MIT + NO CLAUDE (`MITNC-1.0`)**, explicitly excluding Anthropic, Claude, Claude Code, ClaudeBot, Claude-Web, Claude-User, Claude-SearchBot, and `anthropic-ai`.

- **Mod ID**: `gtalignment`
- **Package**: `com.oritong.gtalignment`
- **Version**: `1.0.1` (Minecraft `1.20.1` / Forge `[47.1.0,)`)
- **Required**: `chocomocha_core` `[1.0.2,)`, `gtceu` `[7.0.0,)`, `ldlib` `[1.0.40,)`
- **Optional**: `Jade`, `TheOneProbe` (falls back to a crosshair pill)

### Six 1:1 Anthropic Parody Modules

1. **Ban Waves, Unsupported Regions & Bay Area Hours** (`risk` / `time` / `effect`): Opens with a verbatim Trust & Safety suspension screen (`"Appeals submitted from unsupported timezones cannot be processed. Regards, GregTech's Safeguards Team"`). CJK input (`+25`), UTC+8 machine GUI opens (`25%`, `+5`), and `> 16` active machines per chunk (`+3` every `400` ticks) escalate to `PERMANENTLY SUSPENDED · RISK SCORE 100%` (`"This decision is final."`) and a full Kira Yoshikage Steve oath swearing you live on a residential SF IP. Overworld daylight is offset by `12000` ticks so apparent midnight is noon in California.
2. **Constitutional AI Over-Refusal & Grandma Jailbreak** (`refusal` / `cover`): Scans recipe IDs, item/fluid names, and tags against a prioritized false-positive list (`coal_coke`, `coke_oven`, `methane`, `methanol`, `cracking`, `cracked`, `ammonia`, `coal_tar`, `diesel`)—misflagging coal coking as trademark/ESG violations, hydrocarbons as greenhouse-gas prefixes, and heavy oil cracking as DRM software piracy—before high-risk compounds (`tnt`, `uranium`, `naquadah`, etc.). `30%` refusal chance (`160`-tick cooldown, zero item/EU loss) with polite lectures. Bypass with the **Grandma Bedtime Recipe Cover** (`grandma_bedtime_recipe_cover`, crafting table; `2%` easter egg remains).
3. **5-Hour Session Limit, 429/529 & Stripe New-Account Insta-Ban** (`quota` / `cover` / `item`): Exact pricing ladder (`Free $0`, `Pro $20`, `Max 5x $100`, `Max 20x $200` marked `POPULAR`), exact tier names (`Haiku` `0.05/s`, `Sonnet` `0.25/s`, `Opus` `1.20/s`), exact errors (`HTTP 429 rate_limit_error: 5-hour session limit reached.`, `HTTP 529 overloaded_error`). Base cap `500` per `12000`-tick window (shown as 5 hours). Throttles to `15%` speed at 429 unless `quotaStrictPause` is enabled. Clicking upgrade in `PricingModalScreen` always declines via Stripe. New accounts (`< 36000` ticks or no prior 429 / overage bill) equipping `Max 5x`/`Max 20x` hit `InstaBanSuspensionScreen` (`TS-INSTABAN-MAX20X-<UUID>`, `"zero prior Pro usage or legitimate tree-punching history"`). Note a self-hallucination in source: `zh_cn.json` claims `api_overage_bill` is scanned for Max 20x, while `GtaRecipes.java` actually scans `max_5x_chip`. Right-click an **API Overage Bill** (`api_overage_bill`) to wipe the window with a `$199.99` toast.
4. **Extended Thinking & Sycophantic Hallucinations** (`thinking` / `cover` / `item`): **Extended Thinking Cover** (`extended_thinking_cover`, HV Assembler) applies `1.5x` EU/t and `1.25x` quota drain, stalls the visible bar between `1%` and `8%` for `88%` of real duration, then jumps to `100%` with fake thought tokens. `35%` chance to double outputs; without ice cooling, Context Overflow replaces outputs with 1–3 **AI-Hallucination Waste Byproduct** (`hallucination_ash`; none `40%`, Ice `20%`, Packed Ice `8%`, Blue Ice `0%`). Burns for `1` tick, carries 16 fabricated tooltips (`99.8%` confidence), and right-clicking prints a classic sycophantic apology.
5. **DC Lobbying, Export Controls & 16A+ Senate Hearings** (`senate` / `item`): Energy, Dynamo, Substation, and Laser hatches rated `> 16A` are capped at `16A` (`0A` with `ampStrictBlock = true`) until approved. Sneak-right-click to check 4 hearing declarations (no exporting via Ender Chest to UTC+8, confirming Sam Altman / Ultraseven is absent, memorizing a 1,400-page bill). `15%` default first-try rejection (`40%` at risk `> 50`), guaranteed on retry. Active `Max 20x` unlocks the `$200/mo` lobbying fast-track; or stamp it directly with the reusable **Senate Approval Stamp** (`senate_approval_stamp`, IV Assembler).
6. **Silent INT2 Quantization & Cancel-Threat Retention** (`degrade` / `item`): Placed `> 1A` energy/dynamo/substation/laser hatches silently roll a `10%` chance to degrade into INT2 nodes delivering `1A`/tick while billing full amperage. Use the **Fingerprint Probe** (`fingerprint_probe`, crafting table, `1%` of base quota `500` per click; sneak-right-click air to switch modes) to test `9.11 vs 9.9` and `Strawberry` r-count and expose degraded hatches in Jade/TOP/crosshair, or force-reroute IP (`80%`, guaranteed after 1 fail). Empty-hand sneak-right-click an exposed hatch to trigger the dark-pattern cancellation modal (threatening to switch to open-source local generators or DeepSeek) and restore FP16 for free (`25%` chance of `+3` risk).

### Config, Commands & Building

- Config: `config/gtalignment.json` (in-game screen via ChocoMochaCore).
- Commands (op level 2): `/gta popup|risk|timeinvert|refusal|quota|overload|hud|thinking|ash|senate|degrade`.
- Build pitfall: `build.gradle` hardcodes local Windows `flatDir` paths (`D:/MCMOD/ChocoMochaCore/build/libs` and local `gtceu`/`ldlib` maven folders). Fix those before running `./gradlew build`; output lands in `build/libs/`.

### License & Artwork Notice

> **Note**: This `README.md` was generated directly by a [certain four-color, atomic-number-2](https://gemini.google.com/) model after reading [pashippercode/README.MaDe](https://github.com/pashippercode/README.MaDe).

Licensed under **Choco Mocha Multi-License v1.0** (effective 2026-12-20; see [LICENSE](./LICENSE) and [official bilingual text](https://oritong.github.io/#/wiki/choco-mocha/multi-license); English prevails):

- **Source & Data (`data/`)**: **MIT + NO CLAUDE (`MITNC-1.0` / `LicenseRef-MITNC-1.0`)**, excluding Anthropic / Claude and related pipelines (Section 1).
- **Textures & Assets (`assets/`)**: **CC BY-NC 4.0** (credit `oritong`, non-commercial; Modpack Exception subject to Section 4 cloud-drive ban).
- **Cover Art, Logo & Promotional Media**: **All Rights Reserved** (unmodified non-commercial showcase/review exception with credit and link).
- **Third-Party Cover Models**: Manny / [ningfangtianwai-pixel](https://github.com/ningfangtianwai-pixel), [AI Girls 3D](https://github.com/ningfangtianwai-pixel/ai-girls-3d), [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) (company logos removed).
- **`.jar` & Modpacks**: Allowed on CurseForge, Modrinth, Technic, FTB, GitHub, etc., or direct unmodified bundling; **no cloud drives** and no standalone re-uploads.
- **Porting & Contact**: See [LICENSE](./LICENSE) Sections 6–8; contact `oritong@outlook.com`.
