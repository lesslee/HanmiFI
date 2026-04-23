package com.hanmi.fis.index.adapter

import android.graphics.Color
import com.bjhanmiit.MO.R
import com.chad.library.adapter4.viewholder.QuickViewHolder
import com.hanmi.common.base.HMAdapter
import com.hanmi.fis.index.entity.InspectItemInfo

class InspectionItemAdapter: HMAdapter<InspectItemInfo>(R.layout.adapter_inspection_item) {


    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: InspectItemInfo?) {
        if (item==null)return

        holder.setText(R.id.inspection_name,item.name)
        holder.setText(R.id.inspection_content,item.content)
        holder.setText(R.id.inspection_result,item.resultName)
        holder.setTextColor(R.id.inspection_result,parseTextColor(item.textColor))


    }


    private fun parseTextColor(colorStr:String): Int {
        val color= Color.parseColor("#333333")
        return try {
            Color.parseColor(colorStr)
        }catch (_:Exception){
            color
        }
    }



}