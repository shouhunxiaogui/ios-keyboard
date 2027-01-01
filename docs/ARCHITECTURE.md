# 源码在哪

键盘主要代码在 [by.sss.shouhunxiaogui](../app/src/main/java/by/sss/shouhunxiaogui)。

- 输入法入口：`IOSKeyboardService.kt`，输入会话看 `KeyboardInput.kt`。
- 布局和按键：`IOSKeyboard.kt`、`KeySurface.kt`、`FooterKeys.kt`。
- 拼音、九宫格和候选：`PinyinEngine.kt`、`NineDecoder.kt`、`CandidateManager.kt`、`Prediction.kt`。
- 玻璃底板和边缘：`LiquidGlass.kt`、`KeyboardRim.kt`。键帽单独画，见 `KeyboardCrystal.kt`。
- 听写和剪贴板：`Dictation.kt`、`Editing.kt`。

[玻璃组件](../app/src/main/java/io/github/neoruaa/glasmio) · [C++](../app/src/main/cpp) · [词库](../dictionary-source) · [单元测试](../app/src/test/java/by/sss/shouhunxiaogui)
