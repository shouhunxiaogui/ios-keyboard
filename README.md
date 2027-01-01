# ios键盘

**给习惯了 iPhone 键盘的 Android 用户，一款支持离线拼音和听写的输入法。**

**[直接下载 Android 安装包（已签名 APK，271.5 MiB）](https://github.com/shouhunxiaogui/ios-keyboard/releases/download/by.sss.0101.12.16/ios-keyboard_by.sss.0101.12.16.apk)** · [全部版本](https://github.com/shouhunxiaogui/ios-keyboard/releases)

![项目插画：输入 ni hao，键盘上点亮对应的五个字母](docs/media/cover.png)

封面为项目插画，不是实机截图。

[使用指南](docs/USAGE.md) · [隐私说明](PRIVACY.md) · [本地构建](docs/BUILD.md) · [代码导航](docs/ARCHITECTURE.md) · [更新记录](CHANGELOG.md)

这款 Android 原生输入法提供经典和液态玻璃两套外观。中文全键盘输入 `nihao`，九宫格按 `64426`，都可以选出「你好」。

**应用名称：去他妈的安卓键盘** · **作者：酷安芷甜** · [酷安主页](https://www.coolapk.com/u/44410258) · [加入 QQ 交流群](https://qm.qq.com/q/O37tmX74wQ)

应用内入口：**键盘设置 → 作者信息 → 酷安主页 / 加入交流群**。

## 两套外观，一套输入习惯

| 经典 · iOS 18 风格 | 液态玻璃 · iOS 27 风格 |
| --- | --- |
| 更喜欢清晰、朴素的键面时使用 | 想调节玻璃底板、圆角与高光时使用 |
| 独立的背景模糊设置 | 底板与按键分层绘制，可实时预览材质 |
| 适合不支持新渲染效果的设备 | 完整着色器效果需要 Android 13 及以上 |

两个名字描述的是设计参考。玻璃效果由 Android 本地绘制，不读取或折射其他应用的窗口内容。

## 日常能做什么

- **拼音与英文**：全拼、简拼、部分混拼、九宫格、滑行输入、个人词频与自定义短语。
- **忘记读音时**：逐笔书写，或点选横、竖、撇、捺、折。五笔画按笔顺输入，不是五笔字型。
- **单手输入**：长按地球仪切换布局，键盘有四档尺寸，数字小键盘可以单独启用。
- **语音与表情**：使用 Vosk 在设备上完成中文或英文听写；输入 `qunzi` 试试表情候选 👗。
- **编辑手势**：可选双击删除键唤出剪贴板，或左滑清空当前输入框。两项默认都关闭。

## 输入内容去哪了？

应用主清单没有声明 `INTERNET` 权限。开启个人词频后，选词记录保存在应用私有目录，可以清除。只有使用听写才需要麦克风权限。剪贴板近期记录只保留在内存中。具体读取时机、上限与例外见 [隐私说明](PRIVACY.md)。

## 开发与反馈

工程基于 Kotlin、Jetpack Compose 和 Android `InputMethodService`。最低 Android 7.0（API 24），编译使用 SDK 36。想读代码可以从 [输入法入口](app/src/main/java/by/sss/shouhunxiaogui/IOSKeyboardService.kt) 或 [候选管理](app/src/main/java/by/sss/shouhunxiaogui/CandidateManager.kt) 开始。

反馈选词问题时，一句「九宫格输入 `64426`，候选里没有『你好』」比整张聊天截图更有用。请使用虚构例句，隐藏联系人、账号、验证码与剪贴板内容。提交前请阅读 [反馈与贡献](CONTRIBUTING.md)。

## 致谢与使用范围

感谢 Glasmio、AndroidLiquidGlass、Rime Ice、Rime Stroke、Vosk 以及相关项目的维护者。详见 [第三方来源与许可](THIRD_PARTY.md)。

本项目与 Apple 无隶属或背书关系。请勿倒卖，转载或录制演示请注明项目出处，计划二改请先联系作者。当前未为项目自有部分授予统一开源许可，第三方组件保留各自的授权与权利。
