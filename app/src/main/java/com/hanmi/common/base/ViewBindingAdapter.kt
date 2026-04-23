package com.hanmi.common.base

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.LayoutRes
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding
import com.chad.library.adapter4.BaseQuickAdapter

abstract class ViewBindingAdapter<T : Any, V : ViewBinding>(@LayoutRes private val layoutRes: Int) :
    BaseQuickAdapter<T, ViewBindingAdapter.ViewBindingHolder<V>>() {

    fun replace(index: Int, item: T?) {
        if (index >= items.size || item == null) {
            return
        }
        set(index, item)
    }

    open fun clearAll() {
        submitList(emptyList())
    }

    fun add(list: List<T>?) {
        list?.let { addAll(it) }
    }

    fun setData(list: List<T>?) {
        list?.let { submitList(it) }
    }

    abstract fun onCreateViewBinding(itemView: View): V

    override fun onCreateViewHolder(
        context: Context,
        parent: ViewGroup,
        viewType: Int
    ): ViewBindingHolder<V> {
        val itemView = LayoutInflater.from(context).inflate(layoutRes, parent, false)
        val binding = onCreateViewBinding(itemView)
        return ViewBindingHolder(binding)
    }

    class ViewBindingHolder<V : ViewBinding>(val binding: V) : RecyclerView.ViewHolder(binding.root)
}

