package com.hanmi.fis.index.record.adapter

import androidx.recyclerview.widget.DiffUtil
import com.hanmi.fis.index.record.entity.RecordMediaInfo

class RecordMediaDiffer:DiffUtil.ItemCallback<RecordMediaInfo>() {
    override fun areItemsTheSame(oldItem: RecordMediaInfo, newItem: RecordMediaInfo): Boolean {
        return  oldItem.mediaPath==newItem.mediaPath
    }

    override fun areContentsTheSame(
        oldItem: RecordMediaInfo,
        newItem: RecordMediaInfo
    ): Boolean {

        return  oldItem.mediaPath==newItem.mediaPath &&
                oldItem.recordedTime==newItem.recordedTime &&
                oldItem.mediaType==newItem.mediaType
    }

}