package com.berkmoon.love.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.widget.RemoteViews
import com.berkmoon.love.MainActivity
import com.berkmoon.love.R
import com.berkmoon.love.data.repo.AnniversaryRepository
import com.berkmoon.love.domain.calculator.DayCalculator
import com.berkmoon.love.domain.model.DayCountResult
import com.berkmoon.love.data.local.image.BackgroundImageStore
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

interface WidgetUpdater {
    fun refreshAll()
    fun refreshAll(context: Context)
}

@Singleton
class WidgetUpdaterImpl @Inject constructor(
    @dagger.hilt.android.qualifiers.ApplicationContext private val appContext: Context
) : WidgetUpdater {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun refreshAll() = refreshAll(appContext)

    override fun refreshAll(context: Context) {
        scope.launch {
            WidgetRenderer.render(context.applicationContext)
        }
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun anniversaryRepository(): AnniversaryRepository
    fun backgroundImageStore(): BackgroundImageStore
}

object WidgetRenderer {

    fun render(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val component = ComponentName(context, DaysWidgetReceiver::class.java)
        val ids = manager.getAppWidgetIds(component)
        if (ids.isEmpty()) return

        val entry = EntryPointAccessors.fromApplication(context, WidgetEntryPoint::class.java)
        val source = runBlocking { entry.anniversaryRepository().resolveWidgetSource() }
        val bgPath = entry.backgroundImageStore().widgetThumbnailPath()
            ?: entry.backgroundImageStore().currentPath()

        val today = DayCalculator.today()
        val dayCount = source?.let { DayCalculator.dayCount(it.date, today) }

        val (daysText, subtitle) = when {
            dayCount is DayCountResult.Passed ->
                dayCount.days.toString() to "相识第 ${dayCount.days} 天"
            dayCount is DayCountResult.Upcoming ->
                dayCount.days.toString() to "还有 ${dayCount.days} 天"
            else ->
                "—" to "添加纪念日"
        }

        val titleLabel = source?.title?.take(4)?.let {
            if (source.title.contains("相识")) "相识" else it
        } ?: "纪念日"

        ids.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.widget_days)
            views.setTextViewText(R.id.widget_title, titleLabel)
            views.setTextViewText(R.id.widget_days, daysText)
            views.setTextViewText(R.id.widget_subtitle, subtitle)

            if (bgPath != null) {
                val bitmap = BitmapFactory.decodeFile(bgPath)
                if (bitmap != null) {
                    views.setImageViewBitmap(R.id.widget_background, bitmap)
                } else {
                    views.setImageViewResource(R.id.widget_background, R.drawable.widget_default_bg)
                }
            } else {
                views.setImageViewResource(R.id.widget_background, R.drawable.widget_default_bg)
            }

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pending = PendingIntent.getActivity(
                context,
                id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pending)
            manager.updateAppWidget(id, views)
        }
    }
}
