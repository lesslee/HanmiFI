package com.hanmi.fis

import android.graphics.Canvas
import android.view.View
import com.blankj.utilcode.util.ConvertUtils.dp2px
import com.qmuiteam.qmui.widget.tab.QMUITabIndicator

class MyTabSegmentIndicator(indicatorHeight: Int, top:Boolean, followContent:Boolean, private val indicatorColor: Int):
    QMUITabIndicator(indicatorHeight,top,followContent) {


    override fun updateColor(color: Int) {
        super.updateColor(indicatorColor)
    }

    override fun draw(hostView: View, canvas: Canvas, viewTop: Int, viewBottom: Int) {
        super.draw(hostView, canvas, viewTop, viewBottom)
    }

    override fun updateInfo(left: Int, width: Int, color: Int, offsetPercent: Float) {
        val pointX=left+(width-dp2px(25F))/2
        val newWidth = dp2px(25F)
        super.updateInfo(pointX, newWidth, color, offsetPercent)
    }

}