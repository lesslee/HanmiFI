package com.hanmi.fis.index.record.adapter

import android.widget.ImageView
import coil.load
import coil.transform.RoundedCornersTransformation
import com.bjhanmiit.MO.R
import com.blankj.utilcode.util.SizeUtils
import com.chad.library.adapter4.viewholder.QuickViewHolder
import com.hanmi.common.base.HMAdapter
import com.hanmi.fis.index.record.entity.RecordMediaInfo

class PhotoAdapter(private var maxCount: Int = 3) : HMAdapter<RecordMediaInfo>(R.layout.adapter_image_item) {

 private val addBtn = RecordMediaInfo("ADD_BUTTON", "")


    init {
        add(addBtn)
    }

    fun setMaxPhotoSize(size:Int){
        maxCount=size
    }


    override fun add(data: RecordMediaInfo) {

        val index = items.indexOf(addBtn)
        if (index != -1) {
            add(index, data)
        } else {
            super.add(data)
        }

        if (getPhotoList().size == maxCount) {
            remove(addBtn)
        }

    }

    override fun removeAt(position: Int) {
        super.removeAt(position)

        if (getPhotoList().size < maxCount) {
            if (!items.contains(addBtn)) {
                add(addBtn)
            }
        }
    }

    override fun remove(data: RecordMediaInfo) {
        super.remove(data)
        if (getPhotoList().size < maxCount) {
            if (!items.contains(addBtn)) {
                add(addBtn)
            }
        }

    }


    override fun submitList(list: List<RecordMediaInfo>?) {
        super.submitList(list)

        add(addBtn)


    }







    fun getPhotoList(): List<RecordMediaInfo> {
        val list = mutableListOf<RecordMediaInfo>()
        list.addAll(items)
        list.remove(addBtn)
        return list
    }

    fun getPhotoListStr():List<String>{
        val list = mutableListOf<String>()
        getPhotoList().forEach {
            list.add(it.mediaPath)
        }

        return list
    }




    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: RecordMediaInfo?) {
        if (item == null) return

        val image = holder.getView<ImageView>(R.id.image)

        if ("ADD_BUTTON"==item.mediaId) {
//            image.setImageResource(R.drawable.add_photo_icon)
            image.load(R.drawable.add_photo_icon)
            holder.setGone(R.id.delete_photo, true)

        } else {
            holder.setGone(R.id.delete_photo, false)
            image.load(item.mediaPath) {
                transformations(RoundedCornersTransformation(SizeUtils.dp2px(6f).toFloat()))
            }
        }


    }
}

