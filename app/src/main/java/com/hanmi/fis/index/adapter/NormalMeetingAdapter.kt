package com.hanmi.fis.index.adapter

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.text.style.UnderlineSpan
import android.view.View
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.core.view.isVisible
import com.bjhanmiit.MO.R
import com.chad.library.adapter4.viewholder.QuickViewHolder
import com.hanmi.common.base.HMAdapter
import com.hanmi.common.widgets.RoundedTextView
import com.hanmi.fis.index.entity.FisMeetingInfo

class NormalMeetingAdapter : HMAdapter<FisMeetingInfo>(R.layout.adapter_normal_meeting) {


    fun removeBy(applyId: String?) {
        val target = items.find { it.applyId == applyId }

        target?.let {
            remove(it)
        }
    }


    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: FisMeetingInfo?) {
        if (item == null) return




        holder.setText(R.id.hospital_name, item.hospitalName)
        holder.setText(R.id.activity_id, "活动编号：${item.applyCode}")


        //  holder.setText(R.id.meeting_address, "会议地址：${item.applyAddress}")

        val addressStr = "会议地址：${item.applyAddress}"
        val span = SpannableStringBuilder(addressStr).apply {
//            setSpan(UnderlineSpan(), 5, addressStr.length, 0)
            setSpan(UnderlineSpan(), 5, addressStr.length, 0)
            setSpan(TextColorSpan("#5B8EFE"), 5, addressStr.length, 0)

        }

        holder.getView<TextView>(R.id.meeting_address).text = if (item.isMultiAddress) {
            span
        } else {
            addressStr
        }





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



        if (item.isProhibitedOperation){
            holder.setGone(R.id.end_btn, true)
            holder.setGone(R.id.record_btn, true)
        }else{
            holder.setGone(R.id.end_btn, false)
            holder.setGone(R.id.record_btn, false)
        }

        holder.setGone(R.id.entry_btn, !item.isMultiAddress)


    }

    class TextColorSpan(color: Int) : ForegroundColorSpan(color) {
        constructor(color: String) : this(Color.parseColor(color))
        constructor(
            context: Context,
            @ColorRes colorRes: Int
        ) : this(context.resources.getColor(colorRes, context.theme))
    }
}