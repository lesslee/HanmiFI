package com.hanmi.fis.index.adapter

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Space
import androidx.core.view.isGone
import androidx.core.view.setPadding
import coil.load
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.AdapterLectureRecordItemBinding
import com.blankj.utilcode.util.SizeUtils
import com.chad.library.adapter4.viewholder.QuickViewHolder
import com.hanmi.common.base.HMAdapter
import com.hanmi.fis.index.entity.LectureInfo

//测试
class LecturerAdapter : HMAdapter<LectureInfo>(R.layout.adapter_lecturer_container_item) {

    private var childClickListener: ((groupPosition: Int, childPosition: Int) -> Unit)? = null


    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: LectureInfo?) {
        if (item == null) return

        val container = holder.getView<LinearLayout>(R.id.container)
        container.removeAllViews()
        holder.setText(R.id.lecturer_name, item.lecturedName)
        holder.getView<View>(R.id.title_view).isGone = !item.isShowLecturer

        holder.getView<ImageView>(R.id.lecturer_icon).load(item.avatarUrl)


        holder.itemView.setPadding(SizeUtils.dp2px(24f))

        item.dataList.forEachIndexed { index, child ->

            val binding = AdapterLectureRecordItemBinding.inflate(LayoutInflater.from(context))
            binding.menuText.text = child.title
            binding.menuDesc.text = child.content
            binding.actionBtn.text = child.buttonName

            if (child.isExist) {
                binding.icon.load(child.imageUrl)
                binding.actionBtn.setBackgroundColor(Color.parseColor("#5B8EFE"))
                val containerBg = GradientDrawable(
                    GradientDrawable.Orientation.LEFT_RIGHT,
                    intArrayOf(Color.parseColor("#F4F8FB"), Color.parseColor("#EEF0FD"))
                )
                binding.container.background = containerBg
                binding.iconBg.setImageResource(R.drawable.menu_item_icon_bg_light)
            } else {
                binding.icon.load(child.defaultImageUrl)
                binding.actionBtn.setBackgroundColor(Color.parseColor("#AAAAAA"))
                binding.container.setBackgroundColor(Color.parseColor("#F1F1F1"))
                binding.iconBg.setImageResource(R.drawable.menu_item_icon_bg_gray)
            }

            binding.root.setOnClickListener {
                childClickListener?.invoke(position, index)
            }


            container.addView(binding.root)

            if (index!=item.dataList.size-1){
                val space = Space(context)
                space.minimumHeight = SizeUtils.dp2px(10f)
                container.addView(space)
            }

        }


    }

    fun setOnChildClickListener(block: (groupPosition: Int, childPosition: Int) -> Unit) {
        childClickListener = block
    }


}