package com.hanmi.common.widgets

import android.content.Context
import android.content.res.Resources
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet

import androidx.appcompat.widget.AppCompatTextView
import com.bjhanmiit.MO.R


import kotlin.math.min


class RoundedTextView : AppCompatTextView {
    //---------style attr----------------

    private var clipBgColor = Color.LTGRAY

    private var radius = 0f
    private var leftTopRadius = 0f
    private var leftBottomRadius = 0f
    private var rightTopRadius = 0f
    private var rightBottomRadius = 0f
    private var leftRadius = 0f//左侧半径
    private var rightRadius = 0f
    private var topRadius = 0f
    private var bottomRadius = 0f

    private var borderWidth = 0f
    private var borderColor = Color.LTGRAY

    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private var isCircle = false //是否为圆形

    //---------style attr----------------

    private var radii = floatArrayOf(radius, radius, radius, radius, radius, radius, radius, radius)

    private val clipPath = Path()

    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet) : super(context, attrs) {
        obtainStyledAttributes(context, attrs)
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    )




    override fun onDraw(canvas: Canvas) {
        clippedDraw(canvas)
        super.onDraw(canvas)

    }


    private fun clippedDraw(canvas: Canvas) {

        if (isCircle) {
            clipCircle(canvas)
        } else {
            clipRound(canvas)
        }


        canvas.drawColor(clipBgColor)

        drawBorder(canvas)
    }

    //使用TextView 圆形显示
    private fun clipCircle(canvas: Canvas) {
        val circleRadius = min(width, height) / 2
        val circlePath = Path()
        circlePath.addCircle(width / 2f, height / 2f, circleRadius.toFloat(), Path.Direction.CW)
        canvas.clipPath(circlePath)
    }


    //裁剪圆角矩形
    private fun clipRound(canvas: Canvas) {
        val rect = RectF(0f, 0f, width.toFloat(), height.toFloat())
        clipPath.addRoundRect(rect, radii, Path.Direction.CW)
        canvas.clipPath(clipPath)
    }

    fun setClipBackgroundColor(color :Int){

        clipBgColor=color
        invalidate()
    }


    private fun drawBorder(canvas: Canvas) {

        if (borderWidth > 0) {
            borderPaint.style = Paint.Style.STROKE
            borderPaint.strokeWidth = borderWidth
            borderPaint.color = borderColor
            canvas.drawPath(clipPath, borderPaint)
        }

    }

    private fun obtainStyledAttributes(context: Context, attrs: AttributeSet) {

        val ta = context.obtainStyledAttributes(attrs, R.styleable.RoundedTextView)

        //背景色
        clipBgColor = ta.getColor(R.styleable.RoundedTextView_hm_clip_bg_color, clipBgColor)

        //圆角半径
        radius = ta.getDimension(R.styleable.RoundedTextView_hm_radius, radius)
        leftTopRadius = ta.getDimension(R.styleable.RoundedTextView_hm_left_top_radius, 0f)
        leftBottomRadius = ta.getDimension(R.styleable.RoundedTextView_hm_left_bottom_radius, 0f)
        rightTopRadius = ta.getDimension(R.styleable.RoundedTextView_hm_right_top_radius, 0f)
        rightBottomRadius = ta.getDimension(R.styleable.RoundedTextView_hm_right_bottom_radius, 0f)
        leftRadius = ta.getDimension(R.styleable.RoundedTextView_hm_left_radius, 0f)
        rightRadius = ta.getDimension(R.styleable.RoundedTextView_hm_right_radius, 0f)
        topRadius = ta.getDimension(R.styleable.RoundedTextView_hm_top_radius, 0f)
        bottomRadius = ta.getDimension(R.styleable.RoundedTextView_hm_bottom_radius, 0f)

        //边框
        borderColor = ta.getColor(R.styleable.RoundedTextView_hm_border_color, Color.LTGRAY)
        borderWidth = ta.getDimension(R.styleable.RoundedTextView_hm_border_width, borderWidth)

        isCircle = ta.getBoolean(R.styleable.RoundedTextView_hm_circle, false)


        ta.recycle()


        setRadiiByStyledAttributes()

    }

    private fun setRadiiByStyledAttributes() {

        if (radius > 0f) {
            radii = floatArrayOf(radius, radius, radius, radius, radius, radius, radius, radius)
        }

        if (leftRadius > 0) {
            radii[0] = leftRadius
            radii[1] = leftRadius
            radii[6] = leftRadius
            radii[7] = leftRadius
        }
        if (rightRadius > 0) {
            radii[2] = rightRadius
            radii[3] = rightRadius
            radii[4] = rightRadius
            radii[5] = rightRadius
        }
        if (topRadius > 0) {
            radii[0] = topRadius
            radii[1] = topRadius
            radii[2] = topRadius
            radii[3] = topRadius
        }
        if (bottomRadius > 0) {
            radii[4] = bottomRadius
            radii[5] = bottomRadius
            radii[6] = bottomRadius
            radii[7] = bottomRadius
        }

        if (leftTopRadius > 0) {
            radii[0] = leftTopRadius
            radii[1] = leftTopRadius
        }
        if (leftBottomRadius > 0) {
            radii[6] = leftBottomRadius
            radii[7] = leftBottomRadius
        }

        if (rightTopRadius > 0) {
            radii[2] = rightTopRadius
            radii[3] = rightTopRadius
        }
        if (rightBottomRadius > 0) {
            radii[4] = rightBottomRadius
            radii[5] = rightBottomRadius
        }

    }


    private fun dp2px(dpValue: Float): Int {
        val scale = Resources.getSystem().displayMetrics.density
        return (dpValue * scale + 0.5f).toInt()
    }


}