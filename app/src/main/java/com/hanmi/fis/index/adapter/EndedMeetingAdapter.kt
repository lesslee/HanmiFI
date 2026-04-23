package com.hanmi.fis.index.adapter

import com.bjhanmiit.MO.R
import com.chad.library.adapter4.viewholder.QuickViewHolder
import com.hanmi.common.base.HMAdapter
import com.hanmi.fis.index.entity.FisMeetingInfo

class EndedMeetingAdapter : HMAdapter<FisMeetingInfo>(R.layout.adapter_ended_meeting) {


    fun removeBy(applyId:String?){
      val target= items.find { it.applyId==applyId }

        target?.let {
            remove(it)
        }
    }


    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: FisMeetingInfo?) {
        if (item == null) return

        holder.setText(R.id.hospital_name, item.hospitalName)
        holder.setText(R.id.activity_id, "活动编号：${item.applyCode}")
        holder.setText(R.id.approveTime, "时间：${item.approveTime}")
        holder.setText(R.id.picCount, "${item.picCount}")
        holder.setGone(R.id.continue_meeting,item.isProhibitedOperation)
        holder.setGone(R.id.entry_btn,!item.isMultiAddress)


       /* if (item.isMultiAddress){
            holder.setGone(R.id.entry_btn,false)
        }else{
            holder.setGone(R.id.entry_btn,true)
        }*/

    }
}