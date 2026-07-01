# LifeCount

LifeCount 是一个面向安卓手机的桌面游戏生命计数器。目标是用尽量简单的方式支持 2 人 / 4 人围桌计分、生命加减、阵亡 / 胜利标记，以及指挥官模式下的累计指挥官伤害判定。

当前仓库已包含 Android MVP 工程，使用 Kotlin、Jetpack Compose、Material 3 和 Preferences DataStore。

## 开发命令

```powershell
.\gradlew.bat check
.\gradlew.bat :app:assembleDebug
```

生成的 debug APK 位于：

```text
app/build/outputs/apk/debug/app-debug.apk
```

详细方案见：

- [LifeCount 安卓 App 设计文档](docs/superpowers/specs/2026-07-01-life-counter-app-design.md)

