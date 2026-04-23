package com.hanmi.fis.index.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.widget.ImageView
import androidx.core.view.updateLayoutParams
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.bjhanmiit.MO.R
import com.donkingliang.groupedadapter.adapter.GroupedRecyclerViewAdapter
import com.donkingliang.groupedadapter.holder.BaseViewHolder
import com.hanmi.fis.index.entity.LectureInfo
import com.qmuiteam.qmui.layout.QMUIConstraintLayout
@Deprecated("不在使用")
class LectureListAdapter(context: Context) : GroupedRecyclerViewAdapter(context) {

    private val list = mutableListOf<LectureInfo>()


    @SuppressLint("NotifyDataSetChanged")
    fun setData(list: List<LectureInfo>?) {
        list?.let {
            this.list.clear()
            this.list.addAll(it)
        }

        notifyDataSetChanged()
    }

    override fun getGroupCount(): Int {

        return list.size
    }

    fun getGroupItem(groupPosition: Int):LectureInfo?{
        return list.getOrNull(groupPosition)
    }



    override fun getChildrenCount(groupPosition: Int): Int {
        if (list.isEmpty()) return 0

        return list[groupPosition].dataList.size
    }

    override fun hasHeader(groupPosition: Int): Boolean {
        return true
    }

    override fun hasFooter(groupPosition: Int): Boolean {
        return false
    }

    override fun getHeaderLayout(viewType: Int): Int {
        return R.layout.adapter_lecture_item
    }

    override fun getFooterLayout(viewType: Int): Int {
        return 0
    }

    override fun getChildLayout(viewType: Int): Int {
        return R.layout.adapter_lecture_record_item
    }

    override fun onBindHeaderViewHolder(holder: BaseViewHolder, groupPosition: Int) {
        val item = list[groupPosition]
        holder.setText(R.id.lecturer_name, "讲师：${item.lecturedName}")
        val lecturerAvatar=holder.get<ImageView>(R.id.lecturer_icon)


        if (!item.isShowLecturer){
            holder.itemView.updateLayoutParams<RecyclerView.LayoutParams> {
                height=0
            }
        }



        if (item.isExist){
            lecturerAvatar.setImageResource(R.drawable.lecture_icon)
        }else{
            lecturerAvatar.setImageResource(R.drawable.lecture_icon_gray)
        }



    }

    override fun onBindFooterViewHolder(holder: BaseViewHolder, groupPosition: Int) {

    }

    override fun onBindChildViewHolder(
        holder: BaseViewHolder,
        groupPosition: Int,
        childPosition: Int
    ) {
       val item= list[groupPosition].dataList[childPosition]
        holder.setText(R.id.menu_text,item.title)
        holder.setText(R.id.menu_desc,item.content)
        holder.setText(R.id.action_btn,item.buttonName)



        if (item.isExist){
            //上传过数据
            holder.get<ImageView>(R.id.icon).load(item.imageUrl)
            holder.setBackgroundColor(R.id.action_btn,Color.parseColor("#5B8EFE"))
            val containerBg= GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(Color.parseColor("#F4F8FB"),Color.parseColor("#EEF0FD")))
            holder.get<QMUIConstraintLayout>(R.id.container).background=containerBg
            holder.setImageResource(R.id.icon_bg,R.drawable.menu_item_icon_bg_light)
        }else{
            //未上传过数据
            holder.get<ImageView>(R.id.icon).load(item.defaultImageUrl)
            holder.setBackgroundColor(R.id.action_btn,Color.parseColor("#AAAAAA"))
            holder.get<QMUIConstraintLayout>(R.id.container).setBackgroundColor(Color.parseColor("#F1F1F1"))
            holder.setImageResource(R.id.icon_bg,R.drawable.menu_item_icon_bg_gray)
        }


    }
}