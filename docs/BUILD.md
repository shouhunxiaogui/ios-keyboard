# 从源码到未签名 APK

基线 `by.sss.0101.12.16`，`versionCode 22`，应用 ID `by.sss.shouhunxiaogui`。最低 API 24，目标 API 35，编译 API 36。

## 构建前准备

- Linux、JDK 21、Android SDK Platform 36、Python 3.11 或更新版本。设置 `JAVA_HOME` 与 `ANDROID_HOME`。运行主机 JNI 测试需要支持 C++17 的 `g++`。
- Gradle 9.1.0、AGP 9.0.0、Kotlin Compose 插件 2.3.10。首次构建会下载 Gradle 和 Maven 依赖。
- 本地资源均随 Git 版本管理，不需要 Git LFS 或另找私有包。用 Git 克隆后在仓库根目录执行：

```bash
python3 tools/check_repo.py
python3 tools/prepare.py
```

第一条检查 Git 清单、文档链接、权限与资源完整性，第二条按 [inputs.json](../tools/inputs.json) 校验 48 项资源。使用下载的 ZIP 时可跳过依赖 Git 索引的第一条命令。若本地文件损坏请先备份并重新获取原文件，不要为绕过检查而修改摘要。

## 验证与构建

```bash
bash tools/test-linux.sh
./gradlew :app:assembleRelease
python3 tools/deliver.py
```

- 测试脚本用仓库中的 C++ 源码为 Linux 主机编译 JNI 测试库，再运行 `:app:testDebugUnitTest`。这不是 Android 设备库。报告位于 `app/build/reports/tests/testDebugUnitTest/`。
- `assembleRelease` 的常规产物在 `app/build/outputs/apk/release/`。最后一步按本项目规则检查资源与 DEX 并对齐，输出到项目根目录，名称为 `去他妈的安卓键盘_by.sss.0101.12.16_unsigned.apk`。脚本依赖当前 AGP 的中间目录，不使用 `python -O`。
- 产物没有签名，不会自动安装。签名文件、口令和令牌请始终留在仓库外。
- 若默认仓库不可达，可向 Gradle 或测试脚本追加 `-PuseMirrors=true`，启用阿里云和华为云镜像。在 Linux ARM64 环境还可能需要 `-Pandroid.aapt2FromMavenOverride=/absolute/path/to/aapt2` 指向适用的本机可执行文件。
- 解压 ZIP 后没有执行权限时，先运行 `chmod +x gradlew`。Windows 上可用 `gradlew.bat` 执行 Android 构建，主机 JNI 脚本只针对 Linux。

## 数据维护

`dictionary-source/compile.py` 和 `strokes.py` 使用本地源表生成对应索引；`nine.py` 还需要 `wetype.lex` 与 `pinyin.bin`。`tools/lexicon.py` 会访问上游并改写本地数据，不属于常规构建步骤。请在独立副本内运行，并遵守各数据源的条款。

原始 12.16 的构建配置和说明保存在 `docs/baseline/`，其中的旧 Wrapper 使用开发机环境，常规构建请始终使用项目根目录配置。

## 自动检查

完整的仓库检查配置保存在 [CI 模板](ci/repository.yml)。当前版本未启用 GitHub Actions。可以在本机运行 `python3 tools/check_repo.py`，检查文档、源文件和资源摘要。
