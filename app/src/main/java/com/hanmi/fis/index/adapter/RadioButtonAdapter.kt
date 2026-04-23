package com.hanmi.fis.index.adapter

import android.annotation.SuppressLint
import android.graphics.Color
import android.util.SparseBooleanArray
import com.bjhanmiit.MO.R
import com.chad.library.adapter4.viewholder.QuickViewHolder
import com.hanmi.common.base.HMAdapter
import com.hanmi.fis.index.entity.MeetingMenuInfo

class RadioButtonAdapter : HMAdapter<MeetingMenuInfo>(R.layout.adapter_radio_btn) {

    private val map = SparseBooleanArray()


    @SuppressLint("NotifyDataSetChanged")
    fun setChecked(position: Int, checked:Boolean){
        map.clear()
        map.put(position,checked)
        notifyDataSetChanged()
    }

    fun getChecked(position: Int):Boolean{
        return map.get(position,false)
    }

    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: MeetingMenuInfo?) {
        if (item == null) return

        val checked = map.get(position, false)
        holder.setText(R.id.text, item.title)

        if (checked) {
            holder.setBackgroundColor(R.id.container, Color.parseColor("#5B8EFE"))
            holder.setTextColor(R.id.text, Color.WHITE)
        } else {
            holder.setBackgroundColor(R.id.container, Color.parseColor("#F5F8FF"))
            holder.setTextColor(R.id.text, Color.parseColor("#A1ABC4"))
        }


    }

}