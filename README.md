# 夫妻纪念日

面向夫妻二人的轻量 Android 纪念日应用：本地管理纪念日、自定义背景，并通过桌面小组件展示相识天数。

## 功能

- 预置相识 / 订婚 / 结婚纪念日
- 新增、编辑、删除纪念日（删除二次确认）
- 首页突出「相识天数」+ 全出血背景
- 相册选图作为背景（压缩存入应用私有目录）
- 桌面小组件展示相识天数，点击打开 App
- 首次引导与设置页说明
- 纯本地存储，无网络权限

## 环境要求

- Android Studio Ladybug+ / JDK 17+
- minSdk 26（Android 8.0+）
- Android SDK 35

## 构建

```bash
./gradlew assembleDebug test
```

Debug APK：`app/build/outputs/apk/debug/app-debug.apk`

## 模块结构

单模块 `:app`，包级分层：`ui` / `domain` / `data` / `widget`。

详见 `docs/PRD.md`、`docs/TECH_DESIGN.md`。
