package com.hanmi.fis.index.record.adapter

import android.content.Context
import android.view.ViewGroup
import android.widget.ImageView
import coil.load
import coil.transform.RoundedCornersTransformation
import com.bjhanmiit.MO.R
import com.blankj.utilcode.util.SizeUtils
import com.chad.library.adapter4.BaseDifferAdapter
import com.chad.library.adapter4.viewholder.QuickViewHolder
import com.hanmi.fis.index.record.entity.RecordMediaInfo

class LecturePhotoListAdapter:BaseDifferAdapter<RecordMediaInfo,QuickViewHolder>(RecordMediaDiffer()) {


    override fun onCreateViewHolder(
        context: Context,
        parent: ViewGroup,
        viewType: Int
    ): QuickViewHolder {
        return QuickViewHolder(R.layout.adapter_record_lecture_photo,parent)
    }




    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: RecordMediaInfo?) {
        if (item==null)return


        holder.getView<ImageView>(R.id.image).load(item.mediaPath){
            transformations(RoundedCornersTransformation(SizeUtils.dp2px(15f).toFloat()))
        }

        holder.setText(R.id.number_people,"检测到${item.number}")
        holder.setText(R.id.time,item.recordedTime)
        holder.setText(R.id.address,item.address)




    }




}