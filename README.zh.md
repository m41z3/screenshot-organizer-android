<p align="center">
  <img src="docs/zh/banner.png" alt="Screenshot Organizer：把没有尽头的截图文件夹变成便于整理的时段">
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README.id.md">Bahasa Indonesia</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.es.md">Español</a> ·
  <a href="README.fr.md">Français</a> ·
  <a href="README.pt.md">Português</a> ·
  <a href="README.ru.md">Русский</a> ·
  <a href="README.ar.md">العربية</a> ·
  <a href="README.ur.md">اردو</a> ·
  <a href="README.hi.md">हिन्दी</a> ·
  <a href="README.bn.md">বাংলা</a> ·
  <b>简体中文</b>
</p>

<p align="center">
  <a href="https://github.com/m41z3/screenshot-organizer-android/releases/latest"><img src="https://img.shields.io/badge/%E4%B8%8B%E8%BD%BD-APK-12544B?style=for-the-badge&logo=android&logoColor=white" alt="下载 APK"></a>
  <img src="https://img.shields.io/badge/Android-11%2B-23806F?style=for-the-badge" alt="Android 11 或更高版本">
  <img src="https://img.shields.io/badge/%E8%81%94%E7%BD%91%E6%9D%83%E9%99%90-%E6%97%A0-23806F?style=for-the-badge" alt="无联网权限">
  <a href="LICENSE"><img src="https://img.shields.io/badge/%E8%AE%B8%E5%8F%AF%E8%AF%81-GPL--3.0-23806F?style=for-the-badge" alt="GPL 3.0 许可证"></a>
</p>

<p align="center">
  <a href="#问题">问题</a> ·
  <a href="#思路">思路</a> ·
  <a href="#使用方法">使用方法</a> ·
  <a href="#功能">功能</a> ·
  <a href="#安装">安装</a> ·
  <a href="#隐私">隐私</a> ·
  <a href="#透明度">透明度</a> ·
  <a href="#开发">开发</a>
</p>

## 问题

截图是保存信息最快的方式：一条路线、一件商品、一份菜谱、教程里的某一步。但信息也最容易就此丢失，因为 Android 会把所有截图放进同一个文件夹。几个月后，里面就堆了成千上万张毫无条理的图片，而逐张整理又太麻烦，很少有人真的去做。

<p><picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/zh/problem-dark.svg">
  <img src="docs/zh/problem-light.svg" width="100%" alt="整理前：一个文件夹里混杂着成千上万张截图。整理后：各时段分别归入“旅行”“租房”和“菜谱”文件夹。">
</picture></p>

## 思路

截图很少单独出现。规划旅行或比较沙发时，你会在几分钟内连续截好几张，之后一段时间又一张都没有。Screenshot Organizer 正是基于这一点：

> **相关的截图往往是在相近的时间截取的。** 一个时段就是一组连续的截图，间隔较长时便开始下一个时段。

<p><picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/zh/timeline-dark.svg">
  <img src="docs/zh/timeline-light.svg" width="100%" alt="时间轴上的三个截图时段，中间隔着较长的间隔。">
</picture></p>

这样，你要整理的不再是成千上万张图片，而是数量少得多的时段。通过缩略图、时间和来源应用，就能认出每个时段。

不过，相关的截图有时会分散在好几个月里，例如你从同一应用保存的所有内容。这时就轮到<b>时光旅行</b>：你可以跨越所有时段<b>探索</b>相似的截图，并看到它们的截取时间。<b>旅程记录</b>则把探索变成<b>选择</b>：它会记住你浏览过的每张图片，由你决定将哪些一起移动。

如果你只记得截图上写了什么，<b>搜索</b>也能凭文字找到它，即使是从未整理过的截图。手机上的文字识别已经替你读过它们。

## 使用方法

<table>
  <tr>
    <th width="33%">1. 找到时段</th>
    <th width="33%">2. 检查所选图片</th>
    <th width="33%">3. 选择文件夹</th>
  </tr>
  <tr>
    <td align="center"><img src="docs/zh/sessions.png" width="250" alt="带缩略图的时段列表"></td>
    <td align="center"><img src="docs/zh/selection.png" width="250" alt="一个时段的所有图片，其中一张未选中"></td>
    <td align="center"><img src="docs/zh/folders.png" width="250" alt="带搜索框的文件夹列表"></td>
  </tr>
  <tr>
    <td valign="top">浏览截图，最新的排在最前。点按<b>移动</b>即可移动整个时段。</td>
    <td valign="top">也可以打开时段，查看大图，并取消选择不相关的图片。</td>
    <td valign="top">选择已有文件夹，或输入新名称。移错了可以立即撤销。</td>
  </tr>
</table>

### 间隔多长由你决定

<table>
  <tr>
    <td width="42%" align="center"><img src="docs/zh/slider.gif" width="240" alt="拖动滑块时，时段会立即拆分或合并"></td>
    <td>
      合适的间隔取决于你的使用习惯。滑块范围为 <b>1 分钟到 8 小时</b>，初始值为 <b>30 分钟</b>。拖动时列表会随即重新分组，效果立刻可见。
      <br><br>
      <b>间隔较短：</b>时段更多、更小<br>
      <b>间隔较长：</b>时段更少、更大
    </td>
  </tr>
</table>

### 时光旅行

<b>向上滑动前往过去，向下滑动返回现在。</b> 打开任意图片，滑动即可前往其他时间的相似截图，已整理的也包括在内。左右滑动仍然浏览当前时段。日期始终可见，柱状图显示相似截图的时间分布。点按或拖动柱状图即可跳转。

<p align="center">
  <img src="docs/travel.gif" width="240" alt="向上滑动，穿过星空隧道，前往同一应用更早的截图，日期随之倒数">
</p>

来自<b>同一应用</b>的截图视为相似。应用名称取自文件名，因此需要手机会把它写入文件名，例如三星 Galaxy。

### 旅程记录：你的时光路线

<b>跟随红线。</b> 旅程记录列出你浏览过的所有图片，并用红线把它们的日期跨越柱状图连接起来。你可以取消选择图片，按时间范围或应用筛选，添加某个应用的全部图片，然后一次性移动所选内容。

<p align="center">
  <img src="docs/zh/trail.gif" width="240" alt="旅程记录：浏览过的图片纵向排列，由一条红线跨越柱状图相连">
</p>

### 按文字搜索

在时段列表中点按圆形<b>放大镜</b>，输入你记得的截图中的一个词。搜索能容忍轻微的识别错误，并把最匹配的结果排在前面。点按某个结果，即可从那里开始时光旅行。

<p align="center">
  <img src="docs/zh/search.gif" width="240" alt="搜索“奥斯陆”会找到来自多个时段和文件夹的截图，点按即可打开其中一张">
</p>

文字识别默认开启。它在后台读取你的截图，并在通知中显示进度，你可以在通知里暂停。在它完成之前，结果会越来越完整。它识别你在应用中使用的语言；对于不使用拉丁字母的语言，还会同时识别英语。更改语言后，它会重新读取所有截图。在设置中关闭它会删除所有已识别的文字。

## 功能

<table>
  <tr>
    <td width="36%" align="center" rowspan="8"><img src="docs/zh/settings.png" width="250" alt="深色主题下的设置"></td>
    <td><b>整理</b><br>时段附有缩略图、时间和应用。可将整个时段或单张图片移动到 <code>DCIM</code> 和 <code>Pictures</code> 下的文件夹，并支持撤销。已有相似截图的文件夹会优先推荐。</td>
  </tr>
  <tr><td><b>时光旅行</b><br>查看所有时段中的相似截图，以及按时间分布的柱状图。滑动、点按或拖动即可旅行。</td></tr>
  <tr><td><b>旅程记录</b><br>用一条红线画出你的时光路线。查看浏览过的图片，取消选择其中一些，按时间范围或应用筛选，并一次移动多张图片。</td></tr>
  <tr><td><b>搜索</b><br>点按放大镜，按截图中的文字查找截图。文字识别完全在你的手机上运行，识别你在应用中使用的语言，并可随时关闭。</td></tr>
  <tr><td><b>外观</b><br>浅色和深色主题，壁纸配色（Android 12 及以上）或四种固定颜色，三种预览图大小。</td></tr>
  <tr><td><b>无障碍</b><br>高对比度主题，适配大字体（已在 200% 下测试），为屏幕阅读器提供清晰的描述。如果在 Android 中关闭了动画，则不显示隧道效果。</td></tr>
  <tr><td><b>语言</b><br>支持十二种语言，可在应用内选择：简体中文、阿拉伯语、孟加拉语、德语、英语、法语、印地语、印度尼西亚语、葡萄牙语、俄语、西班牙语和乌尔都语。</td></tr>
  <tr><td><b>简单省心</b><br>无需账号，不联网，无广告。应用始终显示手机上的实际内容。只有文字识别会在后台读取新截图，并把文字加密保存在应用内部的一个文件中，进度显示在通知里。</td></tr>
</table>

## 安装

1. 从[最新版本](https://github.com/m41z3/screenshot-organizer-android/releases/latest)下载 APK。
2. 打开文件，并允许浏览器或文件管理器安装应用。在三星手机上，安装期间可能需要关闭<b>自动拦截功能</b>（Auto Blocker）。
3. 启动应用，并允许访问<b>所有</b>图片。如果只允许访问部分图片，会缺少截图和文件夹。

**系统要求：** Android 11 或更高版本。本应用为三星 Galaxy 手机开发，其文件名中包含截图的来源应用（`Screenshot_20261215_120500_Chrome.jpg`）。在其他手机上，时段功能同样可用，但可能缺少应用名称。此时，时光旅行无法找到相似图片。

## 隐私

本应用<b>没有联网权限</b>，无法上传任何内容，你的图片始终保留在手机上。开发者不会从应用中收到任何数据。详情请参阅[隐私政策](PRIVACY.md)（英文，[Deutsch](PRIVACY.de.md)）。

| 权限 | 用途 |
| --- | --- |
| 照片（所有图片） | 显示截图和文件夹 |
| 照片位置信息 | Android 要求具备此权限才能免确认移动图片；本应用不读取位置 |
| 媒体管理（可选） | 省去每次移动前的系统确认 |
| 通知（可选） | 显示文字识别的进度 |

## 透明度

### 为什么免费

我开发这款应用是为了解决自己的截图难题，分享出来是因为其他人可能也有同样的困扰。它不收费，没有广告，没有捐款链接，也没有跟踪，我也不打算用它赚钱。我利用业余时间维护它，因此请不要期待固定的发布日期或有保障的技术支持。根据 GPL 许可证，任何人都可以独立延续这个项目。

### 为什么选择 GPL

我选择 GNU 通用公共许可证（GPL），是为了不让这份善意被滥用。任何人都可以使用、研究、修改和分享本应用。但无论是否修改，凡是分发某个版本的人，都必须同时提供其源代码，并给予所有人同样的自由。收费并不被禁止，但任何人都不得把本应用变成封闭产品，将他人拒之门外来牟利。

### 本应用的开发方式

本应用借助人工智能开发。创意（时段、时光旅行和旅程记录）、决策以及在真实手机上的测试由我完成。大部分代码、测试、翻译、插图和本文档由 Anthropic 的人工智能模型 **Claude Opus 5.5**（`claude-opus-5-5`）按照我的要求编写。提交会将该模型列为共同作者（`Co-Authored-By: Claude Opus 5.5`）。应用在发布前以非公开方式开发，因此提交历史从首个公开版本开始。

**除可关闭的文字识别外，应用不包含人工智能。** 为了搜索，开源引擎 Tesseract 用一个小型神经网络读取截图中的文字，完全在你的手机上进行。关闭后会删除所有已识别的文字。时段仅根据截图时间划分，应用名称来自文件名。时光旅行也只比较这些名称。

### 哪些已经检查，哪些还没有

- 自动化测试涵盖分组、时光旅行、移动、撤销、文字搜索、设置、语言和大字体，在模拟的 Android 环境中运行。
- 在真实设备上，目前只在一部三星 Galaxy 手机上使用过。
- 代码尚未经过独立审查，非常欢迎你来审查。
- 除德语外，其他语言的文本尚未由母语人士校对。

### 验证下载文件

每个版本都使用同一密钥签名，其证书的 SHA-256 指纹为：

```
4f862c0e95e0782d9a8a63b92f9f2edcaa7160ac365ad9324040bee4a99449a3
```

如需比对，请对 APK 运行 `apksigner verify --print-certs`。该工具包含在 Android SDK 中。

## 注意事项

- **主题混杂：** 如果你同时查找了两件事，它们会出现在同一时段。请在移动前取消选择部分图片，或尝试更短的间隔。
- **来源文件夹：** 应用会读取所有名为 `Screenshots` 的文件夹。移到别处的图片不再出现在列表中，但仍可通过时光旅行找到。
- **空文件夹：** Android 只报告包含图片的文件夹。要使用 `DCIM` 中的空文件夹，请输入其名称。
- <b>备份：</b>应用只移动图片，不会删除图片。但经过测试的软件也可能存在错误，因此请事先备份重要图片。本应用不提供任何担保，详见[许可证](LICENSE)。

## 开发

使用 Kotlin、Jetpack Compose 和 Material 3 编写。除 Google 的 AndroidX 库和 Kotlin 自带的库外，只使用文字识别引擎 [Tesseract](https://github.com/tesseract-ocr/tesseract)，通过 [Tesseract4Android](https://github.com/adaptech-cz/Tesseract4Android) 从源代码构建。所有版本见 [`gradle/libs.versions.toml`](gradle/libs.versions.toml)。

<p align="center"><picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/zh/code-dark.svg">
  <img src="docs/zh/code-light.svg" width="560" alt="应用各部分如何协同工作。">
</picture></p>

| 路径 | 用途 |
| --- | --- |
| `data/Session.kt` | 解析文件名，将截图划分为时段 |
| `data/TimeTravel.kt` | 查找相似的截图和文件夹，将时间划分为柱形 |
| `data/Folder.kt` | 文件夹及新名称的规则 |
| `data/MediaRepository.kt` | 访问 Android 媒体库的唯一入口 |
| `data/TextSearch.kt`、`data/TextIndex.kt` | 简化识别出的文字，即使有少量识别错误也能找到结果，并保存文字 |
| `ocr/` | 在后台用 Tesseract 识别文字 |
| `data/SettingsRepository.kt` | 外观和时段间隔；语言由 Android 保存 |
| `MainViewModel.kt` | 加载、移动、撤销 |
| `ui/` | Compose 界面 |

### 构建和测试

在 Android Studio 中打开项目，或运行：

```
./gradlew testDebugUnitTest assembleDebug
```

Tesseract 以 Git 子模块形式位于 `third_party/`。请用 `git clone --recurse-submodules` 克隆，或之后运行 `git submodule update --init`。构建需要 Android NDK。

<details>
<summary><b>构建签名版本</b></summary>

将 `release.jks` 和包含 `storeFile`、`storePassword`、`keyAlias`、`keyPassword` 的 `keystore.properties` 文件放入项目根目录，然后运行 `./gradlew assembleRelease`。这两个文件已从 Git 中排除。

</details>

<details>
<summary><b>如果测试在启动时崩溃</b></summary>

界面测试使用 Robolectric。在 OpenJDK 21 下，它有时会在第一个测试之前因 `Class not found: java/nio/...Buffer` 而中止。重新运行测试即可。

</details>

<details>
<summary><b>添加语言</b></summary>

文本位于 `app/src/main/res/values*/strings.xml`，默认语言为英语。请为新语言添加文件夹，在 `localeFilters`（`app/build.gradle.kts`）中添加其代码，并在 `ui/SettingsScreen.kt` 中添加其名称。本 README 有各语言版本，以[英文版](README.md)为准。

</details>

<details>
<summary><b>更新本 README 中的图片</b></summary>

`ReadmeImagesTest` 使用虚构的示例图片渲染应用，[`docs/make_images.py`](docs/make_images.py) 再将其制作成上面的图片。两者涵盖所有语言。

</details>

### 参与贡献

欢迎报告问题、提出想法、审查代码和改进翻译，请尽量使用英语或德语。请注意，提交的问题是公开的，不要附上私人截图。[提交问题](https://github.com/m41z3/screenshot-organizer-android/issues)。

## 许可证

[GPL-3.0-or-later](LICENSE) © 2026 m41z3

本应用还包含来自 Google、JetBrains 等的库，以及 Google Material Icons 的图标，均采用 Apache 2.0 许可证。完整列表见应用设置中的“许可”。
