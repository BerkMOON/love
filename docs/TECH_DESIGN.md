# 技术方案：夫妻纪念日安卓 App

对应 PRD v1.0。实现采用单模块 `:app` + 包级分层。

## 技术选型

| 层级 | 选型 |
| --- | --- |
| UI | Jetpack Compose + Material 3 |
| 架构 | MVVM + UseCase + Repository |
| DI | Hilt |
| DB | Room（种子数据） |
| 配置 | DataStore |
| 图片 | Coil + 私有目录压缩副本 |
| Widget | AppWidgetProvider + RemoteViews |

## 包结构

`com.berkmoon.love` 下：`ui` / `domain` / `data` / `widget` / `di`

## 构建

```bash
./gradlew assembleDebug test
```
