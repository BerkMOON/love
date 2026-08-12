package com.berkmoon.love.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.berkmoon.love.domain.usecase.CompleteOnboardingUseCase
import com.berkmoon.love.domain.usecase.ObserveOnboardingUseCase
import com.berkmoon.love.ui.theme.BrandFont
import com.berkmoon.love.ui.theme.DefaultBgBrush
import com.berkmoon.love.ui.theme.DisplayFont
import com.berkmoon.love.ui.theme.Ivory
import com.berkmoon.love.ui.theme.OverlayDark
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    observeOnboarding: ObserveOnboardingUseCase,
    private val completeOnboarding: CompleteOnboardingUseCase
) : ViewModel() {

    val onboardingShown: StateFlow<Boolean?> = observeOnboarding()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun complete() {
        viewModelScope.launch { completeOnboarding() }
    }
}

private data class Page(val title: String, val body: String)

@Composable
fun OnboardingScreen(onFinished: () -> Unit) {
    val pages = listOf(
        Page("查看纪念日", "相识、订婚、结婚等重要日子，一眼看到已经走过多少天。"),
        Page("设置背景", "从相册挑选合影作为首页背景，让每一天的打开都有纪念感。"),
        Page("添加桌面小组件", "把「相识天数」放到桌面，不必打开 App 也能感受到陪伴。")
    )
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DefaultBgBrush)
    ) {
        Box(modifier = Modifier.fillMaxSize().background(OverlayDark))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))
            Text(
                text = "夫妻纪念日",
                fontFamily = BrandFont,
                color = Ivory,
                fontSize = 40.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = pages[page].title,
                        fontFamily = DisplayFont,
                        color = Ivory,
                        fontSize = 28.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = pages[page].body,
                        fontFamily = DisplayFont,
                        color = Ivory.copy(alpha = 0.88f),
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(pages.size) { index ->
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                if (pagerState.currentPage == index) Ivory
                                else Color.White.copy(alpha = 0.35f)
                            )
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            if (pagerState.currentPage < pages.lastIndex) {
                Button(
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("下一步") }
                TextButton(onClick = onFinished) { Text("跳过", color = Ivory) }
            } else {
                Button(
                    onClick = onFinished,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("开始使用") }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
