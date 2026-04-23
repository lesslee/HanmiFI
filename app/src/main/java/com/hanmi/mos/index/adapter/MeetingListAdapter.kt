package com.hanmi.mos.index.adapter

import com.chad.library.adapter4.viewholder.QuickViewHolder
import com.bjhanmiit.MO.R
import com.hanmi.common.base.HMAdapter
import com.hanmi.mos.index.entity.MeetingInfo

class MeetingListAdapter : HMAdapter<MeetingInfo>(R.layout.adapter_meeting) {

    private var status: String = ""


    fun setStatus(status:String){
        this.status=status
    }



    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: MeetingInfo?) {
        if (item == null) return

        holder.setText(R.id.activity_topic, item.title)
        holder.setText(R.id.activity_id, "活动编号：${item.applyCode}")
        holder.setText(R.id.total_money, "余额：￥${item.balance}")
        holder.setText(R.id.used_money, "已使用：￥${item.useMoney}")
        holder.setText(R.id.apply_date, "用餐日期：${item.lunchTime}")
        holder.setText(R.id.end_date, "结束日期：${item.endTime}")
        holder.setText(R.id.people_count, "人数：${item.applyMember}")


        holder.setGone(R.id.button_layout, status == "1")


    }
}