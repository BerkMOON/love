package com.berkmoon.love.ui.settings

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.berkmoon.love.BuildConfig
import com.berkmoon.love.widget.DaysWidgetReceiver

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onBackground: () -> Unit,
    onWidgetGuide: () -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("设置") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "返回")
                    }
                },
                modifier = Modifier.statusBarsPadding()
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            ListItem(
                headlineContent = { Text("背景管理") },
                supportingContent = { Text("更换首页与小组件背景") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onBackground)
            )
            HorizontalDivider()
            ListItem(
                headlineContent = { Text("桌面小组件说明") },
                supportingContent = { Text("如何添加「相识天数」小组件") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onWidgetGuide)
            )
            HorizontalDivider()
            ListItem(
                headlineContent = { Text("一键添加小组件") },
                supportingContent = { Text("若系统支持，将弹出固定到桌面请求") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        requestPinWidget(context as? Activity)
                    }
            )
            HorizontalDivider()
            ListItem(
                headlineContent = { Text("默认纪念日") },
                supportingContent = {
                    Text("预置相识 2024-06-08、订婚 2025-05-02、结婚 2026-02-14，可编辑或删除")
                }
            )
            HorizontalDivider()
            ListItem(
                headlineContent = { Text("关于") },
                supportingContent = {
                    Text("夫妻纪念日 v${BuildConfig.VERSION_NAME} · 数据仅保存在本机")
                },
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
    }
}

private fun requestPinWidget(activity: Activity?) {
    if (activity == null) return
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val manager = AppWidgetManager.getInstance(activity)
    if (!manager.isRequestPinAppWidgetSupported) return
    val provider = ComponentName(activity, DaysWidgetReceiver::class.java)
    manager.requestPinAppWidget(provider, null, null)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetGuideScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("如何添加小组件") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "返回")
                    }
                },
                modifier = Modifier.statusBarsPadding()
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
        ) {
            Text("1. 长按手机桌面空白处，选择「小组件 / 小工具 / 插件」。")
            Text("\n2. 找到「夫妻纪念日」，拖拽「相识天数」到桌面。")
            Text("\n3. 也可在设置页点击「一键添加小组件」（部分厂商支持）。")
            Text("\n4. 小组件会展示相识天数；点击可打开 App。")
            Text("\n5. 更换背景后，小组件会同步尝试展示背景图。")
        }
    }
}
