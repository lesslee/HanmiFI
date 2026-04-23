package com.hanmi.fis.index.adapter

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import androidx.core.view.isVisible
import com.bjhanmiit.MO.R
import com.chad.library.adapter4.viewholder.QuickViewHolder
import com.hanmi.common.base.HMAdapter
import com.hanmi.common.widgets.RoundedTextView
import com.hanmi.fis.index.entity.FisMeetingInfo

class MultiAddressMeetingAdapter :
    HMAdapter<FisMeetingInfo>(R.layout.adapter_multi_address_meeting) {


    fun removeBy(applyId: String?) {
        val target = items.find { it.applyId == applyId }

        target?.let {
            remove(it)
        }
    }


    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: FisMeetingInfo?) {
        if (item == null) return


        holder.setVisible(R.id.operate_view, !item.isProhibitedOperation)

        holder.setText(R.id.hospital_name, item.hospitalName)
        holder.setText(R.id.activity_id, "活动编号：${item.applyCode}")


        holder.setText(R.id.meeting_address, "会议地址：${item.applyAddress}")



        holder.setText(R.id.date_time, "时间：${item.approveTime}")
        holder.setText(R.id.record_btn, item.usedName)
        if (item.isRecorded) {
            holder.getView<RoundedTextView>(R.id.record_btn)
                .setClipBackgroundColor(Color.parseColor("#FD8D2B"))
        } else {
            holder.getView<RoundedTextView>(R.id.record_btn)
                .setClipBackgroundColor(Color.parseColor("#5B8EFE"))
        }
        holder.setText(R.id.risk_status, item.inspectName)

        val riskStatusImage = when (item.inspectId) {
            1 -> R.drawable.risk_low
            2 -> R.drawable.risk_medium
            3 -> R.drawable.risk_high
            else -> 0
        }
        holder.setBackgroundResource(R.id.risk_status, riskStatusImage)


        // 飞检状态 测试
        val view = holder.getView<View>(R.id.fj_state)
        val bg = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(Color.parseColor("#005BAAFE"), Color.parseColor("#995B8EFE"))
        )
        view.background = bg
        view.isVisible = item.isSpotCheck



        holder.setGone(R.id.risk_status, true)
        holder.setGone(R.id.lecturer_name, true)


        /*
                if (item.isCompleted){
                    holder.setGone(R.id.end_btn,true)
                    holder.setGone(R.id.record_btn,true)
                    holder.setGone(R.id.continue_meeting,item.isProhibitedOperation)
                }else{
                    holder.setGone(R.id.end_btn,false)
                    holder.setGone(R.id.record_btn,false)
                    holder.setGone(R.id.continue_meeting,true)
                }*/


    }
}