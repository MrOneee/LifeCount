# LifeCount 安卓 App 设计文档

日期：2026-07-01

## 1. 目标

LifeCount 是一个用于桌面游戏的本地生命计数器 Android App。它的核心目标是让 2 人或 4 人围坐时，可以把手机放在桌面中央，每位玩家都能从自己的方向看到并操作自己的生命值。

本版本只做 MVP，不做账号、联网、云同步、复杂战报、皮肤商店或规则数据库。所有状态都在本机维护。

## 2. 功能范围

必须实现：

- 2 人模式和 4 人模式。
- 每个玩家都有独立生命值显示，字号足够大。
- 生命值左右两侧提供单击 `-` / `+`，每次改变 1 点生命。
- 生命值小于等于 0 时，该玩家显示“阵亡”。
- 只剩 1 位玩家存活时，该玩家显示“胜利”。
- 指挥官模式：记录某玩家受到“某个对手指挥官”造成的累计伤害，达到阈值时立即阵亡。默认阈值为 21，可配置。
- 可以开局、配置、对局中打开菜单、重新开始、返回主界面。

建议暂不实现：

- 多套规则模板。
- 生命变化历史记录。
- 长按加减 5 或 10。
- 玩家头像、复杂自定义主题。
- 多设备同步。

这些功能不是不能做，而是会明显增加 UI 和状态管理复杂度，和“非常简单”的目标不一致。

## 3. 默认规则与假设

### 3.1 对局配置

主界面提供以下配置：

- 玩家人数：`2` / `4`。
- 初始生命：数字输入或步进器。默认建议：
  - 普通模式：20。
  - 指挥官模式：40。
- 指挥官模式：开关。
- 指挥官伤害阈值：默认 21，仅在指挥官模式开启时显示。

### 3.2 玩家死亡判定

玩家是否存活由当前状态实时计算：

```text
alive = life > 0 && max(commanderDamageReceivedBySource) < commanderDamageLimit
```

这样做的好处是允许误操作后撤销。例如玩家因为指挥官伤害达到 21 阵亡，但后来发现多点了一次，可以把对应指挥官伤害减回 20，玩家会自动恢复为存活，只要生命值也大于 0。

### 3.3 指挥官伤害规则

指挥官伤害按“受伤玩家 + 伤害来源玩家”分别记录：

```text
Player 2 received:
  from Player 1 commander: 7
  from Player 3 commander: 12
  from Player 4 commander: 0
```

任一来源达到阈值时，受伤玩家立即阵亡。不是所有指挥官伤害相加达到 21 才死；这是为了贴近常见指挥官规则，也更符合“来自某个指挥官的伤害”的描述。

## 4. 用户界面设计

### 4.1 主界面

主界面只保留必要配置：

- App 名称：LifeCount。
- 玩家人数选择：2 / 4。
- 初始生命设置。
- 指挥官模式开关。
- 指挥官伤害阈值设置。
- `开始游戏` 按钮。

主界面不需要做成宣传页，也不需要解释大量规则。这个 App 的主要使用场景是开局前快速设置。

### 4.2 对局界面

进入对局后隐藏复杂导航，把屏幕最大面积给玩家面板。

2 人模式：

- 屏幕上下分为两块。
- 上方玩家面板旋转 180 度，朝向对面的玩家。
- 下方玩家面板正常方向。

4 人模式：

- 屏幕分为 2x2 四块。
- 下方玩家面板正常方向。
- 上方玩家面板旋转 180 度。
- 左侧玩家面板旋转 90 度。
- 右侧玩家面板旋转 -90 度。

每个玩家面板包含：

- 玩家标签，例如 `P1`。
- 当前生命值，大字号居中。
- 左侧 `-` 大点击区。
- 右侧 `+` 大点击区。
- 指挥官按钮，仅在指挥官模式开启时显示。
- 状态标志：
  - 阵亡：覆盖或贴近生命值显示“阵亡”。
  - 胜利：只剩该玩家存活时显示“胜利”。

建议视觉策略：

- 每位玩家用不同但低饱和的背景色区分。
- `-` / `+` 区域必须大，不依赖精细点击。
- 状态文案用中文，按钮图标可以用 Material Icons 或简单文字。
- 对局中保持屏幕常亮，并启用沉浸式显示，减少系统栏误触。

### 4.3 指挥官伤害面板

每个玩家面板内有一个“指挥官”按钮。点击后，在该玩家面板内部展开一个小面板，而不是跳转页面。

面板内容：

- 标题：`受到的指挥官伤害`。
- 对每个其他玩家显示一行：
  - 来源：`来自 P1`、`来自 P3` 等。
  - 当前累计伤害。
  - `-` / `+` 按钮。

操作语义：

- 点击某来源的指挥官伤害 `+`：
  - 该玩家生命值减少 1。
  - 该来源指挥官伤害增加 1。
- 点击某来源的指挥官伤害 `-`：
  - 该来源指挥官伤害减少 1，最低为 0。
  - 该玩家生命值增加 1。

这里的 `+` 指“增加指挥官伤害”，不是增加生命。为了减少误解，UI 上建议写成 `伤害 +` / `伤害 -`，而不是孤立的 `+` / `-`。

## 5. 技术选型

### 5.1 最小开发工具

推荐最小工具链：

- Android Studio Stable 版。官方 Android Studio 页面显示它是 Android App 开发的官方 IDE，并包含 Compose 预览、Gradle 构建、模拟器等工具。
- Kotlin。
- Jetpack Compose + Material 3。
- Android SDK，`minSdk` 设为 21 或更高。Compose 官方新项目说明要求 Kotlin，并选择 API 21 或更高。
- Android Emulator 或一台真实 Android 手机。
- Git 建议使用，但不是运行 App 的硬性要求。

截至本文日期，Android Studio 下载页显示 Stable 包为 `Android Studio Quail 1 | 2026.1.1 Patch 2`。实际开发时应安装官网 Stable 最新版，不建议用 Canary 版本做这个小项目。

### 5.2 不推荐的技术

- React Native / Flutter：可以做，但为了一个非常简单、只面向 Android 的工具，额外运行时和跨平台抽象收益不高。
- Room 数据库：当前数据量极小，没必要。
- 后端服务：完全不需要。
- 游戏引擎：没有动画、物理、实时渲染需求，不合适。

## 6. 实现方案

### 6.1 项目结构

建议使用单 Activity + Compose：

```text
app/
  src/main/java/.../
    MainActivity.kt
    ui/
      AppRoot.kt
      SetupScreen.kt
      GameScreen.kt
      PlayerPanel.kt
      CommanderDamagePanel.kt
    state/
      GameModels.kt
      GameReducer.kt
      GameViewModel.kt
    data/
      SettingsStore.kt
```

### 6.2 数据模型

核心模型保持简单：

```kotlin
data class GameSettings(
    val playerCount: Int,
    val startingLife: Int,
    val commanderModeEnabled: Boolean,
    val commanderDamageLimit: Int
)

data class PlayerState(
    val id: Int,
    val name: String,
    val life: Int,
    val commanderDamageBySourcePlayerId: Map<Int, Int>
)

data class GameState(
    val settings: GameSettings,
    val players: List<PlayerState>,
    val openedCommanderPanelPlayerId: Int? = null
)
```

派生状态不建议存储，而是实时计算：

- `isDead(player)`。
- `deathReason(player)`。
- `winnerPlayerId`。
- `alivePlayers`。

这样可以避免“生命值已经恢复但仍显示阵亡”这类状态不一致。

### 6.3 状态更新

所有操作通过 ViewModel 调用纯函数处理：

```text
StartGame(settings)
AdjustLife(playerId, delta)
AdjustCommanderDamage(targetPlayerId, sourcePlayerId, delta)
OpenCommanderPanel(playerId)
CloseCommanderPanel
ResetGame
ReturnToSetup
```

关键逻辑：

- 普通生命 `+1/-1` 只改变 `life`。
- 指挥官伤害 `+1` 同时执行：
  - `target.life -= 1`
  - `target.commanderDamage[source] += 1`
- 指挥官伤害 `-1` 同时执行：
  - 若当前来源伤害大于 0，则 `target.life += 1`
  - `target.commanderDamage[source] -= 1`
- 指挥官伤害不得小于 0。
- 生命值允许小于 0，因为桌游中负生命可以帮助表达“已经被打穿”。如果希望更简单，也可以限制最低 0，但不建议，因为会让撤销逻辑更别扭。

### 6.4 本地存储

MVP 建议分两级：

第一级必须做：

- 保存用户最近一次配置，例如玩家人数、初始生命、是否开启指挥官模式、阈值。
- 使用 Preferences DataStore。

第二级可选但推荐：

- 自动保存当前对局状态。
- 用 DataStore 保存一个 JSON 字符串即可，不需要 Room。
- App 被系统杀掉后再次打开时，主界面显示 `继续上一局`。

如果只追求最快实现，可以先不做“继续上一局”，但这会降低桌面实用性。客观上，我建议做自动保存，因为数据模型很小，复杂度可控。

## 7. 错误处理与边界情况

- 初始生命必须大于 0。
- 指挥官伤害阈值必须大于 0，默认 21。
- 玩家人数只允许 2 或 4。
- 指挥官伤害不能记录自己对自己的来源。
- 指挥官伤害减少时不能低于 0。
- 如果所有玩家同时阵亡，显示“无人存活”，不显示胜利。
- 阵亡玩家仍允许操作加减，便于纠错。
- 重新开始或返回主界面前弹出确认，避免误触。

## 8. 测试方案

单元测试优先覆盖规则函数：

- 普通生命减少到 0 时阵亡。
- 生命从 0 加回 1 时恢复存活。
- 某来源指挥官伤害达到 21 时阵亡。
- 指挥官伤害减少到 20 后恢复存活。
- 多个来源分别记录，不能把不同来源相加误判为阵亡。
- 只剩 1 个存活玩家时产生胜利者。
- 0 个存活玩家时不产生胜利者。

Compose UI 测试覆盖：

- 2 人模式显示 2 个玩家面板。
- 4 人模式显示 4 个玩家面板。
- 点击生命 `+` / `-` 后数值变化。
- 指挥官面板中点击 `伤害 +` 同时改变生命和指挥官伤害。
- 达到阈值后显示“阵亡”。

手动测试覆盖：

- 真机上放桌面，检查 2 人和 4 人方向是否可读。
- 检查大拇指点击区域是否足够大。
- 检查系统栏、返回键、屏幕锁定对对局体验的影响。
- 长时间亮屏后电量和发热是否可接受。

## 9. 开发步骤建议

1. 用 Android Studio 创建 `Empty Activity` Compose 项目。
2. 建立数据模型和纯 Kotlin reducer。
3. 先写规则单元测试。
4. 实现主界面配置。
5. 实现 2 人 / 4 人对局布局。
6. 实现普通生命加减、死亡、胜利。
7. 实现指挥官面板和指挥官伤害规则。
8. 加入 DataStore 保存配置；如时间允许，加对局自动保存。
9. 做 Compose UI 测试和真机桌面测试。

## 10. 验收标准

达到以下条件即可认为 MVP 完成：

- 用户可以在 30 秒内完成配置并开局。
- 2 人和 4 人模式都能在同一手机上围桌使用。
- 每个玩家都能独立加减生命。
- 生命归零立即显示阵亡。
- 指挥官伤害达到阈值立即显示阵亡。
- 只剩最后一位存活者时显示胜利。
- 对局中可以返回菜单、重新开始、回主界面。
- 误点后可以通过反向操作修正。

## 11. 参考资料

- Android Studio 官方下载页：https://developer.android.com/studio
- Jetpack Compose 官方介绍：https://developer.android.com/compose
- Jetpack Compose 快速开始：https://developer.android.com/develop/ui/compose/setup
- Jetpack DataStore：https://developer.android.com/topic/libraries/architecture/datastore
- Compose UI 测试：https://developer.android.com/develop/ui/compose/testing
