package com.fakers.safetalkapp.feature.journal

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import com.fakers.safetalkapp.R

data class EmotionItem(
    val id: Int,
    val drawableRes: Int,
    val label: String,
    val color: Color
)

object EmotionRepository {
    fun getAll(context: Context): List<EmotionItem> {
        val drawables = context.resources.obtainTypedArray(R.array.journal_emotions)
        val labels = context.resources.getStringArray(R.array.journal_emotion_labels)
        val colors = context.resources.obtainTypedArray(R.array.journal_emotion_colors)

        val emotions = mutableListOf<EmotionItem>()
        for (i in 0 until drawables.length()) {
            val drawableRes = drawables.getResourceId(i, 0)
            val colorRes = colors.getResourceId(i, 0)
            val color = Color(ContextCompat.getColor(context, colorRes))
            emotions.add(EmotionItem(i, drawableRes, labels[i], color))
        }

        drawables.recycle()
        colors.recycle()
        return emotions
    }
}