# 读代码，从一次按键开始

业务代码位于 [by.sss.shouhunxiaogui](../app/src/main/java/by/sss/shouhunxiaogui)。下面以输入 `nihao` 为例。

1. `IOSKeyboardService.kt` 在切换输入框时建立会话，`KeyboardInput.kt` 根据编辑器类型确定是否允许联想、学习或组合输入。
2. `IOSKeyboard.kt` 管理布局与按键动作。中文全键盘接收字母，九键布局通过 `NineDecoder.kt` 解析数字组合。
3. `CandidateManager.kt` 调度查询，`PinyinEngine.kt` 和 `Prediction.kt` 负责词表匹配及排序。`Candidates.kt` 负责展示，选字后由会话向宿主提交文本。
4. 选择「你」后若仍有未提交拼音，会话可继续处理剩余部分。切换输入框时，旧会话的结果不应污染新输入框。

## 从哪里改

| 想调整 | 入口 | 建议一起检查 |
| --- | --- | --- |
| 布局、长按、单手模式 | `IOSKeyboard.kt`、`KeySurface.kt`、`FooterKeys.kt` | 横竖屏、数字框、长按预览 |
| 底板与触摸透镜 | `GlassOptics.kt`、`LiquidGlass.kt`、`KeyboardRim.kt` | 空候选、满候选、深色、不同圆角 |
| 键帽与设置预览 | `KeyboardCrystal.kt`、`MaterialSettings.kt` | 同一参数在预览与实际键盘中的表现 |
| 听写与剪贴板 | `Dictation.kt`、`Editing.kt` | 拒绝权限、切换输入框、敏感文本 |

底板、按键和触摸透镜分层绘制。外沿只处理底板，避免把键缝复制到顶边。Glasmio 适配代码在 [io.github.neoruaa.glasmio](../app/src/main/java/io/github/neoruaa/glasmio)，原生菜单计算在 [cpp](../app/src/main/cpp)。

## 测试边界

[业务测试](../app/src/test/java/by/sss/shouhunxiaogui) 包括模拟输入连接、候选、拼音、笔画、材质与布局检查。部分用例检查源代码约束，不等于 GPU 实机渲染。语音权限、宿主兼容性和输入法切换需要在设备上验证。
