# 自己编译

只想用键盘的话，[直接下载 APK](https://github.com/shouhunxiaogui/ios-keyboard/releases/download/by.sss.0101.12.16/ios-keyboard_by.sss.0101.12.16.apk) 就行。

Linux 下准备好 JDK 21、Android SDK 36、Python 3.11 以上和支持 C++17 的 g++，设置 `JAVA_HOME` 和 `ANDROID_HOME`。词库和模型都带了，第一次编译还得联网下 Gradle 和依赖。

```bash
python3 tools/prepare.py
bash tools/test-linux.sh
./gradlew :app:assembleRelease
python3 tools/deliver.py
```

根目录生成的是 **未签名 APK**，自己签名后再装。签名文件别提交到仓库。

- 资源校验失败先看 [文件清单](../tools/inputs.json)。普通编译不用重做词库。
- `gradlew` 没执行权限就运行 `chmod +x gradlew`。Windows 编译用 `gradlew.bat`，上面的测试脚本只适用于 Linux。
- 依赖下不动可以给 Gradle 加 `-PuseMirrors=true`。Linux ARM64 如需指定 AAPT2，加 `-Pandroid.aapt2FromMavenOverride=/绝对路径/aapt2`。
- Git 克隆后可运行 `python3 tools/check_repo.py` 检查仓库。自动检查配置在 [CI 模板](ci/repository.yml)，目前没启用。

[源码目录](ARCHITECTURE.md) · [资源记录](../REFERENCE.md) · [原版构建说明](baseline/README.md)
