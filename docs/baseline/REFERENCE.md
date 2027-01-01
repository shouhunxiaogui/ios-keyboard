# ios18键盘：资源记录

从本次提供的 Miku 输入法_Miku！.apk 的 assets/config/beta/bwcn.bin 读取结构化中文词条，校验分桶、长度和汉字范围，去重并标注拼音后得到 458728 条中文词条。275712 条不在本次比对的 Rime Ice base 与 jieba 源词表中。编译统计及源数据摘要见 dictionary-source/wetype.json。未运行附件程序，未嵌入原始 APK、插件或运行库，未导入任何用户历史。词典授权范围未核实，公开分发前应确认相关权利。

读音优先使用已有词库和短语数据，缺失部分按字补音；排序结合本地词频、短语上下文、用户选词记录，非原厂引擎或原厂模型。少数多音字、同音词仍需手选。全拼、简拼、前缀及续写分别构建索引，同时重新生成九键索引。开发时可用 tools/lexicon.py 准备发音及基础词频源文件，运行 python3 dictionary-source/wetype.py 附件APK路径，再运行 python3 dictionary-source/nine.py。普通构建直接使用已编译资产。

视频 Video_1797778217404_698.mp4 中音频为 44100 Hz 双声道 AAC，浮点解码后左右各 459390 个样本，均为零。听写音效取自 https://github.com/extratone/iOSSystemSounds/tree/main/caf 中的 begin_record.caf 和 end_record.caf，保留原 PCM 数据仅转换容器，不能确定与 iOS 18 听写按钮相同。实际播放还受设备音量与静音设置影响。
