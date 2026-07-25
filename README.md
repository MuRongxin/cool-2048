# Cool 2048

一款原生 Android 2048 游戏 —— Kotlin + Jetpack Compose，主打"好玩、酷炫"。

## 特性

- **玩法**：经典 2048 合成，支持 4×4 / 5×5 / 6×6 棋盘，悔棋，合成 2048 后可继续
- **四种模式**：经典 ｜ 计时挑战（3 分钟）｜ 无尽 ｜ AI 演示（expectimax 两步前瞻，三档速度，滑动即接管）
- **四套主题**：暗夜霓虹 / 玻璃拟态 / 经典暖色 / 赛博像素，即时切换
- **动效**：方块滑动、合并弹跳、出生弹入、粒子爆发、连击震屏、得分飘字、霓虹发光
- **音效震动**：全程序实时合成（零音频资源文件）——五声音阶合并音、大合并五度和声、撞墙/悔棋滑音、成就风铃、计时滴答
- **本地系统**：8 项成就、按模式×尺寸记录最高分、每步自动存档断线续玩

## 构建

要求：JDK 17、Android SDK（platform 34+）。

```bash
./gradlew assembleDebug          # 构建 APK
./gradlew :app:testDebugUnitTest # 40 个单元测试
```

## 架构

```
core/   纯 Kotlin 游戏引擎（零 Android 依赖，全单测覆盖）
ai/     expectimax AI（随机层概率期望 + 启发式评估）
ui/     Compose 界面（MVVM + StateFlow 单向数据流）
theme/  四套主题参数
data/   DataStore 持久化 + 存档编解码
fx/     程序合成音效 + 震动
```

设计规格与实现计划见 `docs/superpowers/`（环境无关，可作为复刻蓝图）。

## 许可

MIT
