package com.berkmoon.love.data.local.image

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max

interface BackgroundImageStore {
    suspend fun importFromUri(uri: Uri): String
    suspend fun clear()
    fun currentPath(): String?
    fun widgetThumbnailPath(): String?
}

@Singleton
class BackgroundImageStoreImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : BackgroundImageStore {

    private val dir: File
        get() = File(context.filesDir, "backgrounds").also { if (!it.exists()) it.mkdirs() }

    private val currentFile: File
        get() = File(dir, "current.jpg")

    private val widgetFile: File
        get() = File(dir, "widget_bg.png")

    override fun currentPath(): String? =
        currentFile.takeIf { it.exists() }?.absolutePath

    override fun widgetThumbnailPath(): String? =
        widgetFile.takeIf { it.exists() }?.absolutePath

    override suspend fun importFromUri(uri: Uri): String = withContext(Dispatchers.IO) {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, bounds)
        } ?: error("无法读取图片")

        val sample = calculateInSampleSize(bounds.outWidth, bounds.outHeight, MAX_SIDE)
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        val bitmap = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: error("无法解码图片")

        try {
            val scaled = scaleToMaxSide(bitmap, MAX_SIDE)
            if (scaled !== bitmap) bitmap.recycle()

            FileOutputStream(currentFile).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }

            val widgetBmp = scaleToMaxSide(scaled, WIDGET_MAX_SIDE)
            FileOutputStream(widgetFile).use { out ->
                widgetBmp.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            if (widgetBmp !== scaled) widgetBmp.recycle()
            scaled.recycle()

            currentFile.absolutePath
        } catch (e: Exception) {
            throw e
        }
    }

    override suspend fun clear() = withContext(Dispatchers.IO) {
        if (currentFile.exists()) currentFile.delete()
        if (widgetFile.exists()) widgetFile.delete()
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxSide: Int): Int {
        var sample = 1
        var w = width
        var h = height
        while (max(w, h) / sample > maxSide * 2) {
            sample *= 2
        }
        return sample.coerceAtLeast(1)
    }

    private fun scaleToMaxSide(source: Bitmap, maxSide: Int): Bitmap {
        val longest = max(source.width, source.height)
        if (longest <= maxSide) return source
        val ratio = maxSide.toFloat() / longest
        val w = (source.width * ratio).toInt().coerceAtLeast(1)
        val h = (source.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, w, h, true)
    }

    companion object {
        private const val MAX_SIDE = 2160
        private const val WIDGET_MAX_SIDE = 1080
    }
}
