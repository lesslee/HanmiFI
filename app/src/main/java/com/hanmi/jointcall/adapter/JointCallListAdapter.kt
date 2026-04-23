package com.hanmi.jointcall.adapter

import com.bjhanmiit.MO.R
import com.chad.library.adapter4.viewholder.QuickViewHolder
import com.hanmi.common.base.HMAdapter
import com.hanmi.jointcall.entity.JointCallInfo

class JointCallListAdapter : HMAdapter<JointCallInfo>(R.layout.adapter_joint_call) {




    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: JointCallInfo?) {
        if (item == null) return

        holder.setText(R.id.apply_id,"活动编号：${item.applyCode}")
        holder.setText(R.id.take_photo,item.buttonName)

    }
}