<a href="README.md"><img src="docs/langs/en.svg" alt="English"></a> <a href="README.uk.md"><img src="docs/langs/uk.svg" alt="Українська"></a> <a href="README.de.md"><img src="docs/langs/de.svg" alt="Deutsch"></a> <a href="README.es.md"><img src="docs/langs/es.svg" alt="Español"></a> <a href="README.fr.md"><img src="docs/langs/fr.svg" alt="Français"></a> <a href="README.zh-CN.md"><img src="docs/langs/zh-CN-on.svg" alt="简体中文"></a> <a href="README.hi.md"><img src="docs/langs/hi.svg" alt="हिन्दी"></a>

<img src="docs/stats/zh-CN.svg" alt="Likhtar Home">

[![星标](https://img.shields.io/github/stars/Syvyj/likhtar-home?style=flat-square&labelColor=27231E&color=4A4238&label=%E6%98%9F%E6%A0%87)](https://github.com/Syvyj/likhtar-home/stargazers) [![版本](https://img.shields.io/github/v/release/Syvyj/likhtar-home?style=flat-square&labelColor=27231E&color=4A4238&label=%E7%89%88%E6%9C%AC)](https://github.com/Syvyj/likhtar-home/releases/latest)

![Likhtar Home — 你的电视，你的家。](docs/readme-hero-en.webp)

# Likhtar Home

为 Android TV 和 Google TV 打造的清爽主页。电影、游戏和应用触手可及，没有纷扰。

[探索功能 ↓](#打造你的专属主页) · [如何安装 ↓](#安装) · [网站](https://likhtar.syvyj.dev/zh-cn/)

Android TV / Google TV · Android 7.0+ · GPL-3.0

## 打造你的专属主页

<table><tr><td width="50%"><img src="docs/screenshots/1920x1080/06-likhtaryk.png" alt="Likhtaryk — 追剧与今晚推荐"></td><td width="50%"><strong>Likhtaryk — 追剧与今晚推荐</strong><br><br>跟进你在看的剧集：最新剧集、本周播出安排和完整日历。选择形式和心情，获取今晚的推荐；也可以接入自己的 AI。</td></tr></table>

<table><tr><td width="50%"><strong>影院与你的流媒体服务</strong><br><br>探索新片、按心情分类的推荐行和流媒体片库；按一下即可在对应应用中直达影片。</td><td width="50%"><img src="docs/screenshots/1920x1080/02-cinema-hero.png" alt="影院与你的流媒体服务"></td></tr></table>

<table><tr><td width="50%"><img src="docs/screenshots/1920x1080/18-games.png" alt="不光看什么，还能去哪玩"></td><td width="50%"><strong>不光看什么，还能去哪玩</strong><br><br>收录 2,900 多款 Boosteroid、GeForce NOW 和 Xbox Cloud 游戏，每款都有独立页面：支持哪个云游戏平台、来自哪个商店、是否支持合作模式和手柄。通过 RetroArch，你的 ROM 也能出现在同样的行中。</td></tr></table>

<table><tr><td width="50%"><strong>电影与你的媒体库</strong><br><br>接入 Jellyfin 和 Plex 媒体库，同步“继续观看”；也支持 DLNA 和 SMB。</td><td width="50%"><img src="docs/screenshots/1920x1080/08-title.png" alt="电影与你的媒体库"></td></tr></table>

<table><tr><td width="50%"><img src="docs/screenshots/1920x1080/09-live-tv.png" alt="用你的播放列表看电视直播"></td><td width="50%"><strong>用你的播放列表看电视直播</strong><br><br>添加 M3U 和 XMLTV，即可在电视上查看频道、分组和节目指南。</td></tr></table>

<table><tr><td width="50%"><strong>坐在沙发上控制智能家居</strong><br><br>用遥控器或自己的语音助手，控制 Home Assistant 中的房间和设备。</td><td width="50%"><img src="docs/screenshots/1920x1080/16-smart-home.png" alt="坐在沙发上控制智能家居"></td></tr></table>

<table><tr><td width="50%"><img src="docs/screenshots/1920x1080/15-from-phone-qr.png" alt="用手机轻松输入"></td><td width="50%"><strong>用手机轻松输入</strong><br><br>扫描二维码，即可调整版块顺序、输入密码和地址，或发送文件和链接。</td></tr></table>

[全部功能和截图 →](docs/features.md)

## 安装

### 用手机安装（最简单）

1. 在电视上：进入*设置 → 系统 → 关于*，在 *Android TV 操作系统版本*上按七次确定键。然后在
   *开发者选项*中开启 *USB 调试*（部分电视称为*网络调试*）。
2. 在连接同一 Wi-Fi 的 Android 手机上安装 [**Likhtar Installer**](https://github.com/Syvyj/likhtar-home/releases/latest/download/likhtar-installer.apk)。
   点击*查找电视*，再点击*安装*，并在电视提示时允许调试。
3. Likhtar 会在电视上打开，并提示将其设为主页。这样就好了。

安装器暂不支持只能通过配对进行无线调试的电视；请使用
常规方式安装。

### 或使用常规方式

1. 下载 [**likhtar-home.apk**](https://github.com/Syvyj/likhtar-home/releases/latest/download/likhtar-home.apk)，通过 *Downloader* 应用、
   U 盘或 `adb install likhtar-home.apk` 安装。
2. 打开 Likhtar Home，按提示将其设为主页。Google TV 会尽力
   保留自带的启动器，因此 Likhtar 会引导你直接在电视上完成一次设置，无需
   电脑。

| 你想要…… | 操作方法 |
|---|---|
| 先试试看 | 安装后像普通应用一样打开即可。电视上的设置不会改变。 |
| 将它设为主页 | 在应用内点击*将 Likhtar 设为主页*。只需在电视上确认一次，无需电脑。 |
| 恢复原主页 | *设置 → 主页 → 主页键 → 恢复原主页。* 按一下即可。 |

支持运行 Android TV 或 Google TV、Android 7.0 及以上版本的电视和盒子。界面以
1080p 设计，并适配 720p 和 4K。不同厂商允许其他应用成为主页的方式
有所不同，因此你的设备在切换时可能略有差异。参见[支持的设备](#支持的设备)。

## 放心试用，轻松恢复

在 Google TV 上更换主页可能让人有些担心，下面说明具体会发生什么。

- **不会卸载任何应用。** Likhtar 会将自己设为主页 Activity，并*停用*原生 Google TV 启动器
  及其设置向导，而非移除它们。其他内容不会改动。
- **只连接电视，不连接互联网。** 切换时使用电视自身的调试连接
  （`127.0.0.1`），无需电脑或数据线。只需在屏幕上授权一次。
- **先检查 Wi-Fi。** 如果某个已保存的网络属于即将被停用的应用，Likhtar
  会拒绝继续，避免停用后忘记已保存的 Wi-Fi。
- **一键恢复。** *设置 → 主页 → 主页键 → 恢复原主页*会按
  相反顺序重新启用所有相关组件。
- **崩溃保护。** 如果 Likhtar 在五分钟内崩溃三次，它会尝试
  自动将主页交还给原生启动器。此功能可应对常见的循环崩溃，但无法覆盖
  所有故障，因此仍可通过上面的按钮恢复。

> ⚠️ **卸载 Likhtar 前，请先点击*恢复原主页*。** Android 不会在
> 应用被卸载时给它撤销更改的机会。

### 卸载后黑屏了？

设备没有损坏：原生主页只是被停用了，因此电视没有可显示的主页。
可以用以下任一方式重新启用：

<details>
<summary><b>查看三种恢复方式</b></summary>


1. **无需电脑。** 打开电视设置：按遥控器上的麦克风键，对语音助手说
   *“打开设置”*，或按遥控器上的 ⚙ 设置键（如果有）。进入*应用 → 查看所有
   应用 → 显示系统应用*，分别打开 **Google TV Home** 和 **Google TV Setup**（名称可能因
   品牌略有不同），点击**启用**。然后按 主页键或重启电视。
2. **使用同一网络中的电脑**，此时 USB 调试仍处于开启状态：
   ```bash
   adb connect <TV address>:5555
   adb shell pm enable com.google.android.tungsten.setupwraith
   adb shell pm enable com.google.android.apps.tv.launcherx
   ```
   如果电视出现调试提示，请允许。
3. **或重新安装 Likhtar**（`adb install likhtar-home.apk`），打开后点击*恢复原生
   主页*，然后再卸载。

</details>

## 简明隐私说明

- 观看记录、列表、个人资料、PIN 码和设置都保存在电视上。
- 密钥、令牌、密码和播放列表地址均加密存储。
- 电影数据通过一个小型的 Likhtar 只读网关从 TMDB 获取，无需
  粘贴 API 密钥。和普通网站一样，网关能看到你的 IP 地址、查询的影片和搜索内容，但
  看不到你的观看记录、列表、设置，也看不到你向 AI 提出的问题。常规请求不会被记录。
- 完整说明：[docs/privacy-policy.md](docs/privacy-policy.md)。

## AI 由你做主（可选）

接入 AI 模型，直接说出你想看的内容：*“像《星际穿越》那样，但
轻松一点”*、*“适合下雨的周末看的温馨剧集”*、*“和七岁的孩子一起看什么”*。Likhtaryk
会给出推荐，用一句话说明原因，再提供一行备选影片。

**无论身在哪个国家，都能使用的 AI 选片助手，无需 Google 账号，模型由你
选择**——使用你的语言，支持任何 Android TV 电视或盒子，不限于少数市场的最新电视。

- **你的密钥，你的模型。** 使用自己的 API 密钥接入 **Anthropic Claude、OpenAI、Google Gemini 或
  OpenRouter**，也可以让 Likhtar 连接自己电脑上运行的模型（**Ollama、LM Studio**），
  免费且完全私密。
- **在手机上输入**，通过二维码扫描导入，再用 Android
  Keystore 中不会离开设备的密钥加密，保存在电视上。
- **直连服务商。** 请求直接发送给你选择的 AI 服务商。Likhtar 的
  服务器不会收到请求。
- **每部影片都经过核对。** 每条推荐在显示前都会按片名和年份与 TMDB
  匹配，模型编造的电影不会出现在屏幕上。
- **前季回顾。** 看第 3 季前，可以让 AI 根据各集简介
  简要回顾第 2 季，剧透范围不会超过你的观看进度。

不接入 AI，Likhtaryk 也能正常使用：形式和心情推荐来自精选卡片，
搜索则使用 TMDB。

## 常见问题

**免费吗？** 是的，而且以 GPL-3.0 开源。没有订阅，也没有付费版本。

**需要服务器或电脑吗？** 不需要。公开版可独立运行；电影数据通过
一个小型只读网关获取。只有使用 `adb` 侧载安装时才需要电脑。

**它能直接播放电影吗？** 不能。Likhtar 会展示有哪些内容、在哪里能看，然后打开官方
应用，例如 Netflix、Disney+、YouTube 或服务商的播放器。电视直播播放的是*你自己*添加的播放列表。

**需要订阅 AI 服务吗？** 不需要。心情推荐、搜索和所有版块都无需 AI。接入
自己的模型后，只会增加自由提问和前季回顾功能；本地模型则无需费用。

**Google TV 更新会导致它失效吗？** 系统更新可能会重新启用原生启动器。只要
USB 调试仍然开启，Likhtar 就会在下次启动时自动重新接管主页。你的
设置不会改动。

**必须一直开启 USB 调试吗？** 只有需要更新后自动恢复主页时才需要。关闭
后，Likhtar 仍是你的主页；系统更新后，需要再次点击*设为主页*
（设置 → 主页 → 主页键）。

**怎么玩自己的游戏？** 参见 [docs/games.md](docs/games.md)。Likhtar 不包含也不会下载任何游戏。

**支持哪些语言？** 界面会跟随电视语言：英语或乌克兰语。

## 支持的设备

Likhtar Home 支持运行 Android TV 或 Google TV、Android 7.0 及以上版本的电视和盒子。
下表是我们测试过的设备示例，并不代表只有这些设备才能使用。

| 设备 | Android | 状态 |
|---|---|---|
| Skyworth / RockTek Google TV 盒子（4K） | 14 | 自 2026 年 8 月起日常使用 |
| Android Studio Google TV 模拟器 | 14 | 每次发布均测试 |

正在其他电视或盒子上使用吗？欢迎[提交 issue](https://github.com/Syvyj/likhtar-home/issues)，注明型号、哪些功能正常、哪些存在问题，帮助我们修复兼容性问题并补充设备列表。

## 开发者指南

欢迎提交错误报告、设备使用反馈、修复和翻译：请参阅 [CONTRIBUTING.md](CONTRIBUTING.md)
和 [Issues](https://github.com/Syvyj/likhtar-home/issues)。

### 从源码构建

要求：Android Studio（最新稳定版）、JDK 17。

```bash
./gradlew assemblePlayDebug        # public build, debug
./gradlew assemblePlayRelease      # public build, release (needs your own key, see below)
./gradlew testPlayDebugUnitTest lintPlayRelease
```

可选配置，写入本地 `.env`（切勿提交）：

```properties
TMDB_key=your-tmdb-api-key            # use TMDB directly instead of the gateway
LIKHTAR_KEYSTORE=/path/to/release.jks # required for release builds: your own key
LIKHTAR_KEYSTORE_PASSWORD=…
LIKHTAR_KEY_ALIAS=…
LIKHTAR_KEY_PASSWORD=…
```

项目分为 `app`、`core/*`（设计系统、数据、片库、电视、智能家居、
壁纸）和 `feature/*`（每个界面一个模块）。

## Likhtar 背后的故事

Likhtar 出现时，大家都在讨论如何让电视摆脱束缚。但它并非因此而起，
最初也不是启动器。它源于真实客厅里的一台电视，在解决一个个小烦恼的过程中逐渐成形。

| 时间 | 发生了什么 |
|---|---|
| **2026 年 1 月** | *Studios Master*：为 Lampa 媒体应用编写的小插件，将 TMDB 上大型制片公司和流媒体平台的合集汇集到侧边栏。仅处理元数据，约 400 行 JavaScript。 |
| **2026 年 3 月** | *Likhtar* 出现，为该应用定制主页，加入头图横幅、影片标志和角标，侧重乌克兰语内容。 |
| **2026 年 8 月 5 日** | 选片助手 *Likhtaryk* 在插件中诞生，最初使用家用电脑上的本地模型运行。 |
| **2026 年 8 月 11 日** | 插件遇到了第三方应用的限制。使用 Kotlin 和 Compose 开发原生 Android TV 启动器，提交首个版本。 |
| **2026 年 8 月 12 日** | 加入带有完整频道网格和节目指南的电视直播，以及基于 TMDB 片库的影院版块。 |
| **2026 年 9 月** | 加入真人秀版块、包含分集和系列作品的影片详情页，从头重建以遥控器操作为主的焦点系统。Likhtaryk 有了独立页面。 |
| **2026 年 10 月 20 日** | 推出无需自备家用服务器的公开版，支持扫码后在手机上设置。 |
| **2026 年 10 月 23 日** | 支持接入自己的 AI、加密存储敏感信息，并编写了这份 README。 |
| **2026 年 10 月 29 日** | 支持用手机调整电视布局，推出通过 Wi-Fi 安装 Likhtar 的手机应用。 |

最初的起点依然公开：[GitHub 上的原始插件](https://github.com/Syvyj/studios_4lampa)。
本仓库从启动器的首个公开版本重新开始。

## 作者的其他作品

[![Dropyk](https://raw.githubusercontent.com/Syvyj/Syvyj/main/assets/dropyk-card.png)](https://dropyk.syvyj.dev)

**Dropyk。** 扫码一次，即可将手机上的文件和链接发送到电视。还支持[在 Mac 上使用 Quick Share](https://github.com/Syvyj/dropyk-mac)。[网站](https://dropyk.syvyj.dev) · [GitHub](https://github.com/Syvyj/dropyk-android)

[![Shotleaf](https://raw.githubusercontent.com/Syvyj/Syvyj/main/assets/shotleaf-card.png)](https://shotleaf.syvyj.dev)

**Shotleaf。** 在 Mac 菜单栏中管理截图、剪贴板历史和常用片段。[网站](https://shotleaf.syvyj.dev) · [GitHub](https://github.com/Syvyj/shotleaf)

## 支持

Likhtar 免费，也会一直免费。如果它让你的晚间时光轻松了一些，欢迎小额支持：
[Ko-fi](https://ko-fi.com/syvyj) · [Buy Me a Coffee](https://buymeacoffee.com/syvyj) ·
[Monobank 捐款罐](https://send.monobank.ua/jar/5juJPj142b)。这些链接也可以在
[网站](https://likhtar.syvyj.dev/#support)上找到，*设置 → 关于 → 支持作者*中也提供了二维码。

## 致谢

- 电影和电视数据及图片：[TMDB](https://www.themoviedb.org)。本产品使用 TMDB API，
  但未获 TMDB 认可或认证。观看平台数据：由 TMDB 提供的 JustWatch 数据。
- 天气：[Open-Meteo](https://open-meteo.com)（CC BY 4.0）。
- 游戏封面和截图：[libretro-thumbnails](https://github.com/libretro-thumbnails)。Boosteroid、
  Xbox、GeForce NOW 和 PlayStation 的名称及应用图标归各自所有者所有，仅用于链接到对应应用。
- 将 Likhtar 设为主页的设备端 ADB 客户端移植自
  [Free My TV](https://github.com/simbasjungles/free-my-tv)（MIT）。
- 字体：Manrope、JetBrains Mono、Oswald（SIL OFL 1.1）。
- 所有第三方组件及其许可证均列于应用的*设置 → 关于*和
  [NOTICE.md](NOTICE.md) 中。

## 许可证

Copyright © 2026 Syvyj。Likhtar Home 是采用 [GNU General Public License v3.0](LICENSE) 许可证的自由软件。

“Likhtar Home”名称和提灯标志不在 GPL 的许可范围内。欢迎 fork 代码，但请为你的分支使用独立的名称和图标，以便大家将其与原版区分。

诞生于乌克兰，面向世界各地的客厅。已收录于 [CleanYourTV Showcase](https://github.com/Gathin23/cleanyourtv/blob/main/SHOWCASE.md)。
