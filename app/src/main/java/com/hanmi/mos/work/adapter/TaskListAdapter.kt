package com.hanmi.mos.work.adapter

import com.chad.library.adapter4.viewholder.QuickViewHolder
import com.bjhanmiit.MO.R
import com.hanmi.common.base.HMAdapter

class TaskListAdapter: HMAdapter<Int>(R.layout.adapter_task) {

    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: Int?) {
        if (item==null)return



    }
}