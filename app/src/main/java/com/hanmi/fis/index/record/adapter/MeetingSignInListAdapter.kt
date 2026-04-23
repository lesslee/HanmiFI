package com.hanmi.fis.index.record.adapter

import android.content.Context
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import com.bjhanmiit.MO.R
import com.chad.library.adapter4.BaseDifferAdapter
import com.chad.library.adapter4.viewholder.QuickViewHolder
import com.hanmi.fis.index.record.entity.SignInPersonnelInfo


class SignInPersonnelAdapter : BaseDifferAdapter<SignInPersonnelInfo, QuickViewHolder>(Differ()) {
    override fun onBindViewHolder(
        holder: QuickViewHolder,
        position: Int,
        item: SignInPersonnelInfo?
    ) {
        if (item == null) return
        holder.setText(R.id.name, item.username)
        holder.setText(R.id.hospital_name, item.hospital)
        holder.setText(R.id.hospital_dept, item.department)
        holder.setText(R.id.job_title, item.jobPosition)
        holder.setText(R.id.phone_number, item.mobile)

    }

    override fun onCreateViewHolder(
        context: Context,
        parent: ViewGroup,
        viewType: Int
    ): QuickViewHolder {
        return QuickViewHolder(R.layout.adapter_meeting_sign_in_item, parent)
    }

    private class Differ : DiffUtil.ItemCallback<SignInPersonnelInfo>() {
        override fun areItemsTheSame(
            oldItem: SignInPersonnelInfo,
            newItem: SignInPersonnelInfo
        ): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: SignInPersonnelInfo,
            newItem: SignInPersonnelInfo
        ): Boolean {
            return oldItem.username == newItem.username &&
                    oldItem.department == newItem.department &&
                    oldItem.jobPosition == newItem.jobPosition &&
                    oldItem.hospital == newItem.hospital &&
                    oldItem.mobile == newItem.mobile
        }

    }

}

class SignInPersonnelAdapter2 : BaseDifferAdapter<SignInPersonnelInfo, QuickViewHolder>(Differ()) {
    override fun onBindViewHolder(
        holder: QuickViewHolder,
        position: Int,
        item: SignInPersonnelInfo?
    ) {
        if (item == null) return
        holder.setText(R.id.name, item.username)
        holder.setText(R.id.hospital_name, item.hospital)
        holder.setText(R.id.hospital_dept, item.department)
//        holder.setText(R.id.job_title, item.jobPosition)
        holder.setText(R.id.phone_number, item.mobile)

    }

    override fun onCreateViewHolder(
        context: Context,
        parent: ViewGroup,
        viewType: Int
    ): QuickViewHolder {
        return QuickViewHolder(R.layout.adapter_meeting_sign_in_item2, parent)
    }

    private class Differ : DiffUtil.ItemCallback<SignInPersonnelInfo>() {
        override fun areItemsTheSame(
            oldItem: SignInPersonnelInfo,
            newItem: SignInPersonnelInfo
        ): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: SignInPersonnelInfo,
            newItem: SignInPersonnelInfo
        ): Boolean {
            return oldItem.username == newItem.username &&
                    oldItem.department == newItem.department &&
                    oldItem.jobPosition == newItem.jobPosition &&
                    oldItem.hospital == newItem.hospital &&
                    oldItem.mobile == newItem.mobile
        }
    }
}






