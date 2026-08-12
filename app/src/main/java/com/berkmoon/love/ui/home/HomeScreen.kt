package com.berkmoon.love.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.berkmoon.love.domain.model.AnniversaryUiModel
import com.berkmoon.love.domain.model.DayCountResult
import com.berkmoon.love.ui.theme.BrandFont
import com.berkmoon.love.ui.theme.DefaultBgBrush
import com.berkmoon.love.ui.theme.DisplayFont
import com.berkmoon.love.ui.theme.Ivory
import com.berkmoon.love.ui.theme.OverlayDark
import com.berkmoon.love.ui.theme.OverlaySoft
import java.io.File
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    onAdd: () -> Unit,
    onEdit: (Long) -> Unit,
    onBackground: () -> Unit,
    onSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var pendingDeleteId by remember { mutableStateOf<Long?>(null) }
    var heroVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { heroVisible = true }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (state.backgroundPath != null) {
            AsyncImage(
                model = File(state.backgroundPath!!),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DefaultBgBrush)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(OverlayDark)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onBackground) {
                    Icon(Icons.Outlined.Image, contentDescription = "背景", tint = Ivory)
                }
                IconButton(onClick = onSettings) {
                    Icon(Icons.Outlined.Settings, contentDescription = "设置", tint = Ivory)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                item {
                    AnimatedVisibility(
                        visible = heroVisible,
                        enter = fadeIn(tween(700)) + slideInVertically(tween(700)) { it / 6 }
                    ) {
                        HeroSection(
                            brand = state.brandTitle,
                            primaryTitle = state.primaryTitle,
                            dayCount = state.primaryDayCount,
                            onAdd = onAdd
                        )
                    }
                }

                if (state.isEmpty) {
                    item {
                        Text(
                            text = "还没有纪念日，点击添加我们的专属日子",
                            color = Ivory.copy(alpha = 0.85f),
                            fontFamily = DisplayFont,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    itemsIndexed(state.items, key = { _, item -> item.anniversary.id }) { index, item ->
                        AnniversaryRow(
                            model = item,
                            delayIndex = index,
                            onClick = { onEdit(item.anniversary.id) },
                            onLongClickDelete = { pendingDeleteId = item.anniversary.id }
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbar,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        )
    }

    pendingDeleteId?.let { id ->
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            title = { Text("删除纪念日") },
            text = { Text("确定删除该纪念日吗？删除后不可恢复") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.delete(id)
                    pendingDeleteId = null
                }) { Text("删除") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun HeroSection(
    brand: String,
    primaryTitle: String,
    dayCount: DayCountResult?,
    onAdd: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(top = 12.dp, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = brand,
            fontFamily = BrandFont,
            color = Ivory,
            fontSize = 42.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(28.dp))

        val (number, caption) = when (dayCount) {
            is DayCountResult.Passed -> dayCount.days.toString() to "相识第 ${dayCount.days} 天"
            is DayCountResult.Upcoming -> dayCount.days.toString() to "还有 ${dayCount.days} 天 · 未开始"
            null -> "—" to primaryTitle
        }

        Text(
            text = number,
            fontFamily = DisplayFont,
            color = Ivory,
            fontSize = 88.sp,
            lineHeight = 92.sp
        )
        Text(
            text = caption,
            fontFamily = DisplayFont,
            color = Ivory.copy(alpha = 0.92f),
            fontSize = 20.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "记录我们一起走过的日子",
            fontFamily = DisplayFont,
            color = Ivory.copy(alpha = 0.75f),
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(24.dp))
        TextButton(onClick = onAdd) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Add, contentDescription = null, tint = Ivory)
                Text("添加纪念日", color = Ivory, fontFamily = DisplayFont)
            }
        }
    }
}

@Composable
private fun AnniversaryRow(
    model: AnniversaryUiModel,
    delayIndex: Int,
    onClick: () -> Unit,
    onLongClickDelete: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(80L * delayIndex)
        visible = true
    }
    val dateText = model.anniversary.date.format(DateTimeFormatter.ISO_LOCAL_DATE)
    val dayText = when (val c = model.dayCount) {
        is DayCountResult.Passed -> "已走过 ${c.days} 天"
        is DayCountResult.Upcoming -> "还有 ${c.days} 天"
    }
    val next = model.daysToNextAnniversary?.let { " · 距下一周年 $it 天" }.orEmpty()

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(450)) + slideInVertically(tween(450)) { it / 4 }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 10.dp)
                .background(OverlaySoft)
                .clickable(onClick = onClick)
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Text(
                text = model.anniversary.title,
                color = Ivory,
                fontFamily = DisplayFont,
                fontSize = 20.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$dateText  ·  $dayText$next",
                color = Ivory.copy(alpha = 0.8f),
                fontFamily = DisplayFont,
                fontSize = 13.sp
            )
            TextButton(onClick = onLongClickDelete) {
                Text("删除", color = Color(0xFFFFC9C9), fontFamily = DisplayFont)
            }
        }
    }
}
