package com.hanmi.common.base

import android.content.Context
import android.view.ViewGroup
import androidx.annotation.LayoutRes
import com.chad.library.adapter4.BaseQuickAdapter

import com.chad.library.adapter4.viewholder.QuickViewHolder

abstract class HMAdapter<T : Any>(@LayoutRes private val layoutRes: Int) :
    BaseQuickAdapter<T, QuickViewHolder>() {


    fun replace(index: Int, item: T?) {

        if (index >= items.size || item == null) {
            return
        }

        set(index, item)

    }

    open fun clearAll() {
        submitList(emptyList())
    }

    fun addList(list: List<T>?) {
        list?.let { addAll(it) }
    }

    fun setData(list: List<T>?) {
        list?.let { submitList(it) }
    }


    override fun onCreateViewHolder(
        context: Context,
        parent: ViewGroup,
        viewType: Int
    ): QuickViewHolder {

        val holder = QuickViewHolder(layoutRes, parent)
        onCreatedViewHolder(holder, parent, viewType)

        return holder
    }


    open fun onCreatedViewHolder(
        holder: QuickViewHolder,
        parent: ViewGroup,
        viewType: Int
    ) {

    }


}