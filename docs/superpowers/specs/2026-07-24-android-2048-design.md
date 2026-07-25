# 安卓原生 2048 游戏 — 设计文档（v2 竣工版）

日期：2026-07-24（初稿）/ 2026-07-25（v2，对齐竣工实现）
状态：已实现并验收。本文档描述**当前真实实现**，而非原始计划；实现过程中的偏差明细见实现计划文末的《实施后变更与迭代记录》。

## 目标

开发一个原生安卓 2048 游戏，核心诉求：**好玩、酷炫**。在经典合成玩法之上提供丰富的动效、多主题、多模式与反馈感。

## 技术栈

- Kotlin 2.0.21 + Jetpack Compose（BOM 2024.12.01），AGP 8.7.3，Gradle 8.9
- 单模块 Gradle 工程，`minSdk 26`，`targetSdk 35`，JDK 17
- MVVM：`GameViewModel` + `StateFlow<GameUiState>`
- 持久化：Jetpack DataStore 1.1.1（仅本地，无网络权限，唯一权限为 VIBRATE）
- 测试：JUnit 4.13.2，40 个单测全绿
- 包名：`com.cool2048`

## 架构总览

```
core/     纯 Kotlin 游戏引擎（无 Android 依赖，可完整单元测试）
  GameLogic       纯函数：slideLine / canMove / emptyCells / moveGrid / lineCoords
  GameEngine      移动/合并/生成新块/胜负判定/悔棋快照栈，按 gridSize 参数化
  Tile / TileEvent / MoveResult / GameSnapshot  事件流契约（Moved/Merged/Spawned）
ai/       AutoPlayer — expectimax 两步前瞻（见下）
ui/       GameScreen（顶栏 + HUD + 棋盘 + 粒子 Canvas 叠加层 + AI 控制条）、
          GameBoard（方块动画）、SettingsSheet（设置弹层）、GameDialogs、
          AchievementBanner、ShakeEffect
theme/    4 套主题定义 + Themes 注册表
data/     SaveCodec（存档文本编解码）+ GameRepository（DataStore）
fx/       SoundManager（程序合成音效，零音频资源文件）、HapticsManager
```

渲染方案：**混合式** —— 方块用 Compose 声明式动画（每块一个 Composable，按 `key(tile.id)` 匹配身份，`animateDpAsState` 驱动位置、`Animatable` 驱动缩放），棋盘上方叠加透明 Canvas 层专职绘制粒子爆炸。

## 动画与数据流

每个方块持有唯一 ID，UI 按 ID 追踪其生命周期：

1. `GameEngine.move(direction)` 返回 `MoveResult` 事件流（Moved/Merged/Spawned + 得分 + 连击数）
2. ViewModel 的 `publish()` 将事件转化为 UI 状态，`moveCounter` 单调递增作为特效脉冲
3. 动画表现：
   - 方块按 ID 平滑滑动（tween 120ms）
   - 合并：新块弹跳 1.25→1.0 + 发光脉冲（shadow ambientColor/spotColor）
   - 新生块：弹性缩放弹入（MediumBouncy）
   - 得分：HUD 上 `+N` 飘字上浮渐隐
   - **连击（单步 ≥2 次合并）**：粒子 Canvas 在各合并格中心爆发主题色粒子
     （数量 6+log2(值)，6~24 颗，带重力衰减），屏幕横向震动（12→-9→0px）
4. 悔棋：引擎保存 `(tiles, score, gameOver, won, nextId)` 快照栈；撤销后**同步持久化存档**

粒子帧循环采用 `snapshotFlow` 挂起等待模式：有粒子时逐帧更新，空时休眠（修掉了 Boolean-key 竞态导致的永久冻结）。

## 游戏模式

- **经典**：4×4 / 5×5 / 6×6 可选，合成 2048 后可继续
- **计时挑战**：3 分钟限时冲分，最后 10 秒滴答提示
- **无尽**：无目标上限，里程碑驱动
- **AI 演示**：expectimax AI 自动对弈。**AI 不自动启动**（新局/切模式/冷启动均不接管）；
  主屏棋盘下方直接提供「▶ 启动 / ⏸ 暂停」按钮与 慢600ms/中350ms/快150ms 三档速度
  （内存态，不持久化）；任意滑动屏幕即刻接管

## AI 实现（expectimax）

`AutoPlayer.bestMove(grid, depth = 2)`：

- **玩家层**：四方向中取「本步得分 + 后续期望」最大者（死路方向直接排除）
- **随机层**：枚举空格 × 生成 2（90%）/ 4（10%），按概率取期望值
- **性能剪枝**：depth 耗尽立即评估（两个节点都短路）；空格 >10 时均匀抽样 10 个并重算概率
- **启发式评估** `evaluate`：空格数×270 + 平滑度（对数空间相邻差）×0.1 + 单调性×1.0 + 大数靠角 ln(最大值)×10
- 平局加 1e-6 随机抖动；每步约 2.5 万次评估，桌面 30-50ms

行为测试：模拟完整对局稳定合成 ≥128（40 个单测之一）。

## 手势

全屏任意位置滑动均可移动方块（手势挂在屏幕根容器，阈值 40dp，取主轴方向）；
设置弹层为独立窗口不受影响；按钮点击与滑动互不干扰。

## 主题系统（4 套，设置弹层切换）

1. 暗夜霓虹 — 深色底 + 霓虹发光数字，发光强度随数值 log2 递增
2. 玻璃拟态 — 渐变背景 + 磨砂玻璃方块
3. 经典暖色 Plus — 原版配色升级，立体阴影质感
4. 赛博像素 — 像素描边 + 高饱和霓虹，街机复古风

`GameTheme` 统一约定：背景 Brush、棋盘/空格色、按数值的方块色/文字色/描边色/发光强度、
粒子色板、HUD 前景色（contentColor）。选择持久化到 DataStore。

## 音效与震动

全部**程序实时合成**（正弦波 + 线性衰减包络，22050Hz 单声道，峰值振幅 20000/32767），
APK 零音频资源。移动端音效基频全部 ≥400Hz（手机扬声器 300Hz 以下几乎不发声，
低频方案曾在真机上表现为无声，见 commit `29147e3`）：

| 场景 | 声音 | 震动 |
|---|---|---|
| 移动 | 520Hz / 40ms | 18ms / 60 |
| 撞墙（无效滑动） | 滑音 320→180Hz / 90ms | 双震 [25,50,25]ms |
| 合并 | 五声音阶随连击爬升（基准 440Hz） | 30ms，振幅 60+log2(最大合并值)×20（封顶 255） |
| 大合并 ≥256 | 合并音 + 纯五度和声 | 同上 |
| 悔棋 | 滑音 660→330Hz / 90ms | — |
| 新局按钮 | 900Hz / 30ms | — |
| 成就解锁 | 风铃 1046.5→1318.5Hz | 40ms / 160 |
| 计时最后 10 秒 | 1200Hz / 25ms，每秒一次 | — |
| 胜利 | 琶音 523→659→784→1046Hz | — |
| 失败 | 440→294Hz | 280ms / 200 |

设置弹层可分别开关音效与震动；`release()` 后再调用静默忽略（runCatching 包裹 execute）。

## 成就系统（本地，8 项）

首次合成 128 / 512 / 2048 / 4096、单局 1 万 / 5 万分、单步 3 连击、6×6 合成 2048。
达成时顶部滑入徽章横幅（2.5 秒自动消失 + 风铃音效），已获成就持久化去重。

## 持久化与边界情况

- 每次移动及悔棋后自动存档（`gridSize|score|value:row:col,...` 文本编码），杀进程可续玩
- 恢复存档时**重算 gameOver**（修复死局存档恢复后软锁）；恢复已胜利存档时不再播放胜利音效/弹窗
- 无合法移动 → 失败对话框（得分/最高分，只能"再来一局"）
- 达成 2048 → 胜利对话框（继续 / 重新开始），每局只弹一次
- 最高分按「模式 × 棋盘尺寸」分别记录（`best_{mode}_{size}`）
- 计时模式的剩余时间不持久化，续玩从 180 秒重计（已知取舍）

## 应用图标

自适应图标（API 26+）：前景为 2×2 霓虹方块拼出 "2048"（432×432 PNG，程序生成），
背景为深海军蓝对角渐变的矢量 Drawable。`mipmap-anydpi-v26` 单套定义覆盖所有密度。

## 测试

40 个 JUnit 单测全绿：GameLogicTest(13) + GameEngineTest(10) + GridSizeTest(3) +
AutoPlayerTest(6，含 expectimax 模拟对局) + SaveCodecTest(3) + AchievementCheckerTest(5)。
UI 层以 `assembleDebug` 构建验证 + 真机验收。

## 明确排除（YAGNI）

- 在线排行榜 / Google Play 游戏服务（用户选择仅本地）
- 账号系统、云同步、广告、内购
- 第三方游戏引擎（LibGDX 等）
