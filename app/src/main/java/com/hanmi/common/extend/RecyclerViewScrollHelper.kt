package com.hanmi.common.extend

import android.view.View
import androidx.annotation.IntDef
import androidx.recyclerview.widget.LinearSmoothScroller
import androidx.recyclerview.widget.RecyclerView


class Rangefinder(private val layoutManager: RecyclerView.LayoutManager?) {

    fun calculateDyToMakeVisible(view: View, snap: Int): Int {

        if (layoutManager == null || !layoutManager.canScrollVertically()) {
            return 0
        }
        val params = view.layoutParams as RecyclerView.LayoutParams
        val top = layoutManager.getDecoratedTop(view) - params.topMargin
        val bottom = layoutManager.getDecoratedBottom(view) + params.bottomMargin
        val start = layoutManager.paddingTop
        val end = layoutManager.height - layoutManager.paddingBottom
        return calculateDtToFit(top, bottom, start, end, snap)
    }


    fun calculateDxToMakeVisible(view: View, snapPreference: Int): Int {

        if (layoutManager == null || !layoutManager.canScrollHorizontally()) {
            return 0
        }
        val params = view.layoutParams as RecyclerView.LayoutParams
        val left = layoutManager.getDecoratedLeft(view) - params.leftMargin
        val right = layoutManager.getDecoratedRight(view) + params.rightMargin
        val start = layoutManager.paddingLeft
        val end = layoutManager.width - layoutManager.paddingRight
        return calculateDtToFit(left, right, start, end, snapPreference)
    }


    fun calculateDtToFit(
        viewStart: Int, viewEnd: Int, boxStart: Int, boxEnd: Int,
        @SNAP snap: Int
    ): Int {
        when (snap) {
            SNAP.TO_START -> return boxStart - viewStart
            SNAP.TO_END -> return boxEnd - viewEnd
            SNAP.TO_ANY -> {
                val dtStart = boxStart - viewStart
                if (dtStart > 0) {
                    return dtStart
                }
                val dtEnd = boxEnd - viewEnd
                if (dtEnd < 0) {
                    return dtEnd
                }
            }

            SNAP.TO_CENTER -> return (boxStart + (boxEnd - boxStart) / 2) - (viewStart + (viewEnd - viewStart) / 2)
        }
        return 0
    }
}


@Retention(AnnotationRetention.SOURCE)
@IntDef(
    value = [SNAP.TO_START, SNAP.TO_ANY, SNAP.TO_END, SNAP.TO_CENTER
    ]
)
annotation class SNAP {
    companion object {
        const val TO_START: Int = LinearSmoothScroller.SNAP_TO_START
        const val TO_ANY: Int = LinearSmoothScroller.SNAP_TO_ANY
        const val TO_END: Int = LinearSmoothScroller.SNAP_TO_END
        const val TO_CENTER: Int = 2
    }
}


fun RecyclerView.smoothScrollTo(targetPosition: Int, @SNAP snap: Int = SNAP.TO_START) {

    val scroller = object : LinearSmoothScroller(context) {
        override fun getHorizontalSnapPreference(): Int {
            return snap
        }

        override fun getVerticalSnapPreference(): Int {
            return snap
        }

        override fun calculateDtToFit(
            viewStart: Int,
            viewEnd: Int,
            boxStart: Int,
            boxEnd: Int,
            snapPreference: Int
        ): Int {
            if (snapPreference == SNAP.TO_CENTER) {
                return (boxStart + (boxEnd - boxStart) / 2) - (viewStart + (viewEnd - viewStart) / 2)
            }
            return super.calculateDtToFit(viewStart, viewEnd, boxStart, boxEnd, snapPreference)
        }
    }
    scroller.targetPosition = targetPosition
    post {
        //添加完Item立刻滚动，可能Item没渲染导，致滚动不起作用所以放到了post中
    layoutManager?.startSmoothScroll(scroller)
    }


}


fun RecyclerView.immediateScrollTo(targetPosition: Int, @SNAP snap: Int = SNAP.TO_START) {


    scrollToPosition(targetPosition)
    this.post {
        val targetView = layoutManager?.findViewByPosition(targetPosition)
        if (targetView != null) {
            val rangefinder = Rangefinder(layoutManager)
            val dx = rangefinder.calculateDxToMakeVisible(targetView, snap)
            val dy = rangefinder.calculateDyToMakeVisible(targetView, snap)
            if (dx != 0 || dy != 0) {
                this.scrollBy(-dx, -dy)
            }
        }
    }
}

