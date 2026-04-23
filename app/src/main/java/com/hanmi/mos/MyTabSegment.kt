package com.hanmi.mos

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.util.AttributeSet
import androidx.core.graphics.toColorInt
import com.qmuiteam.qmui.util.QMUIDisplayHelper.dpToPx
import com.qmuiteam.qmui.widget.tab.QMUITabSegment2

class ShadowTabSegment @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : QMUITabSegment2(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        // 在顶部绘制渐变阴影
        val shadowHeight = dpToPx(2).toFloat()
        val shader = LinearGradient(
            0f, -dpToPx(2).toFloat(), 0f, shadowHeight,
            "#12000000".toColorInt(),
            Color.TRANSPARENT,
            Shader.TileMode.CLAMP
        )
        paint.shader = shader
        canvas.drawRect(0f, 0f, width.toFloat(), shadowHeight, paint)
    }
}