package com.hanmi.mos.work.adapter

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.ImageView
import coil.load
import com.bjhanmiit.MO.R
import com.chad.library.adapter4.viewholder.QuickViewHolder
import com.hanmi.common.base.HMAdapter
import com.hanmi.fis.index.entity.MeetingMenuInfo

class RecordsMenuAdapter : HMAdapter<MeetingMenuInfo>(R.layout.adapter_records) {

    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: MeetingMenuInfo?) {
        if (item == null) return


        holder.setText(R.id.menu_name, item.title)
        if (item.tagImageUrl.isNotEmpty()){
        holder.getView<ImageView>(R.id.tag_image).load(item.tagImageUrl)
        }



        setMenuDesc(holder, position, item)

        val iconUrl = if (item.isExist) item.imageUrl else item.defaultImageUrl
        holder.getView<ImageView>(R.id.icon).load(iconUrl)

        setMenuIconCircleBg(holder, position, item)



    }

    private fun setMenuDesc(holder: QuickViewHolder, position: Int, item: MeetingMenuInfo) {

        val textColor =
            if (item.isExist) Color.parseColor("#A1ABC4") else Color.parseColor("#BFBFBF")
        holder.setText(R.id.desc, item.content)
        holder.setTextColor(R.id.desc, textColor)
    }

    private fun setMenuIconCircleBg(holder: QuickViewHolder, position: Int, item: MeetingMenuInfo){

        val colorArray = if (item.isExist) intArrayOf(
            Color.parseColor("#F4F8FB"),
            Color.parseColor("#EEF0FD")
        ) else intArrayOf(Color.parseColor("#F4F4F4"), Color.parseColor("#EFEFEF"))
        val bg = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, colorArray)
        holder.getView<View>(R.id.container).background = bg

        val circleBg =
            if (item.isExist) R.drawable.menu_item_icon_bg_light else R.drawable.menu_item_icon_bg_gray
        holder.setImageResource(R.id.icon_bg, circleBg)
    }


}

