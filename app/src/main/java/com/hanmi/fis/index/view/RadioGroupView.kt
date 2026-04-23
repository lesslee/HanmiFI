package com.hanmi.fis.index.view

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.blankj.utilcode.util.SizeUtils
import com.hanmi.fis.index.adapter.RadioButtonAdapter
import com.hanmi.fis.index.entity.MeetingMenuInfo
import com.rubensousa.decorator.LinearDividerDecoration

class RadioGroupView : RecyclerView {

    private val radioAdapter = RadioButtonAdapter()
    private var itemSelectedListener: ((position: Int, item: MeetingMenuInfo) -> Unit)? = null

    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    )


    init {

        layoutManager = LinearLayoutManager(context, HORIZONTAL, false)
        adapter = radioAdapter
        addItemDecoration(
            LinearDividerDecoration.create(
                Color.TRANSPARENT,
                SizeUtils.dp2px(20f),
                orientation = HORIZONTAL
            )
        )

        radioAdapter.setOnItemClickListener { _, _, position ->

            checkedItem(position)
        }

    }

    fun checkedItem(position: Int) {
        if (radioAdapter.itemCount == 0) return
        val item = radioAdapter.getItem(position) ?: return
        val checked = radioAdapter.getChecked(position)
        if (checked) return
        radioAdapter.setChecked(position, true)
        itemSelectedListener?.invoke(position, item)
    }

    fun setData(list: List<MeetingMenuInfo>?) {
        radioAdapter.setData(list)
    }

    fun setOnItemSelectedListener(block: (position: Int, item: MeetingMenuInfo) -> Unit) {
        itemSelectedListener = block
    }
}