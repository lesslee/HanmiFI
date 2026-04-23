package com.hanmi.fis.widgets.camerax

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.os.CountDownTimer
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View



import kotlin.math.min


class RecordButton : View {

    private val bgPaint by lazy { Paint(Paint.ANTI_ALIAS_FLAG) }
    private var recordClick: (() -> Unit)? = null
    private var isWorking=false



    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    )

    init {
        bgPaint.color = Color.parseColor("#f5f5f5")






        setOnClickListener {
            recordClick?.invoke()

        }


    }




    override fun onDraw(canvas: Canvas) {

        if (isWorking){
            drawWorkingState(canvas)
        }else{
            drawIdleState(canvas)
        }


    }

    private fun drawIdleState(canvas: Canvas) {

        val radius = min(width, height) / 2f
        val cx = width / 2f
        val cy = height / 2f
        canvas.drawCircle(cx, cy, radius, bgPaint)

        val offset = 20f
        canvas.drawCircle(cx, cy, radius - offset, Paint().apply { color = Color.RED })
    }


    private fun drawWorkingState(canvas: Canvas){
        val radius = min(width, height) / 2f
        val cx = width / 2f
        val cy = height / 2f
        canvas.drawCircle(cx, cy, radius, bgPaint)


        val offset = 40f
        val rectLeft=cx-offset
        val rectTop=cy-offset
        val rectRight=cx+offset
        val rectBottom=cy+offset
        val rect=RectF(rectLeft,rectTop,rectRight,rectBottom)
        canvas.drawRoundRect(rect,12f,12f,Paint(Paint.ANTI_ALIAS_FLAG).apply { color=Color.RED })
    }



    fun workingState(state: Boolean){
        isWorking=state
        invalidate()
    }




    fun setOnRecordClickListener(block: () -> Unit) {
        recordClick = block
    }


}