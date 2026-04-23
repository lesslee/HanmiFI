package com.hanmi.mos.work.adapter


import com.chad.library.adapter4.viewholder.QuickViewHolder
import com.bjhanmiit.MO.R
import com.hanmi.common.base.HMAdapter

class LocationListAdapter: HMAdapter</*Poi*/Int>(R.layout.adapter_location) {




    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: Int/*Poi*/?) {

        if (item==null)return

      /*  holder.setText(R.id.location,item.name)
        holder.setText(R.id.address,item.addr)
        holder.setText(R.id.distance,"rank:${item.rank}")*/


    }
}