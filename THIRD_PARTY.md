# 第三方来源与许可

本仓库保留构建使用的源码、数据、预编译文件与许可文本。原始材料记录见 [资源记录](REFERENCE.md) 和 [NOTICE](app/src/main/assets/licenses/NOTICE.txt)。列出来源不等于获得公开再分发授权。

## 仓库中保留的实现与声明

- [Glasmio](https://github.com/NEORUAA/Glasmio) 0.1.8，提交 `ee1e02054de7e70339ee43f25a3efb5885c18350`，Copyright 2026 NEORUAA，Apache-2.0。含 Kotlin、C++ 与部分测试。适配包括玻璃折射和深度调节、控件与菜单接入、符号状态裁剪。详细归属见 [Glasmio NOTICE](LICENSES/Glasmio-NOTICE.txt) 和 [Apache-2.0](LICENSES/Apache-2.0.txt)。
- [AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass)、Capsule、Shapes 与其他 UI 上游见上述 NOTICE。第三方源文件中的版权和许可证声明继续适用。
- [Gradle Wrapper](https://github.com/gradle/gradle) 使用 Gradle 9.1.0 分发版内的 Wrapper JAR，Apache-2.0。AndroidX、Compose 等通过 Gradle 解析。

## 随完整工程保留的本地依赖与数据

| 项目 | 用途及说明 |
| --- | --- |
| [Rime Ice](https://github.com/iDvel/rime-ice) | 基础词表经转换用于独立词典。参见 [GPL-3.0](dictionary-source/COPYING) 与 [转换脚本](dictionary-source/compile.py)。 |
| [Rime Stroke](https://github.com/rime/rime-stroke) | 笔画数据及排序。参见 [原许可](dictionary-source/stroke.LICENSE) 与 [转换脚本](dictionary-source/strokes.py)。 |
| jieba、pinyin-data、phrase-pinyin-data、Unicode、CLDR | 拼音、基础词频、表情与标注。上游见 [数据工具](tools/lexicon.py)，声明见 [许可目录](app/src/main/assets/licenses)。 |
| [Vosk](https://alphacephei.com/vosk/models)、[JNA](https://github.com/java-native-access/jna) | 本地识别；Vosk Android 0.3.75、中文 small 0.22、英语 small 0.15、JNA 5.18.1。授权以对应文件为准。 |
| 补充词库、九键派生索引、滑行模块、图片与音效 | 项目保留了原始构建输入，部分材料的再分发权限尚待核实。请勿将本仓库视为额外授权。 |

如另行发布带词库的制品，需逐项检查对应版本的许可证、署名、修改标记、完整对应源数据和构建脚本等要求。请遵守各许可中的源码提供义务。

## 项目自有部分

本项目公开展示完整工程，自有部分尚未选定统一许可证。第三方许可证只覆盖各自授权的部分。仓库名称及 iOS 风格表述不表示与任何商标权利人合作。
