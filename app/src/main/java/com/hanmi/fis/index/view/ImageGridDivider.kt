package com.hanmi.fis.index.view

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView

class ImageGridDivider(private val dividerHeight: Int) : RecyclerView.ItemDecoration()  {
    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        val size = dividerHeight / 2
        outRect.set(size, size, size, size)

    }


}