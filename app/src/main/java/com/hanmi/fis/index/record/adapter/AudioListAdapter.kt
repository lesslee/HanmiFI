package com.hanmi.fis.index.record.adapter

import android.content.Context
import android.view.ViewGroup
import com.bjhanmiit.MO.R
import com.chad.library.adapter4.BaseDifferAdapter
import com.chad.library.adapter4.viewholder.QuickViewHolder
import com.hanmi.fis.index.record.entity.RecordMediaInfo
import com.qmuiteam.qmui.widget.QMUISlider

class AudioListAdapter:BaseDifferAdapter<RecordMediaInfo,QuickViewHolder>(RecordMediaDiffer()) {


   /* private var playProgress=0

    fun setPlayProgress(progress:Int){
        playProgress=progress

    }*/

    override fun onBindViewHolder(
        holder: QuickViewHolder,
        position: Int,
        item: RecordMediaInfo?,
        payloads: List<Any>
    ) {

        if (item==null)return
        if (payloads.isEmpty()){
            onBindViewHolder(holder, position, item)
        }

        payloads.forEach {
            when (it) {
                "playing" -> {

                    holder.setImageResource(R.id.play_status_btn,R.drawable.pause_audio)
                }
                "pause" -> {

                    holder.setImageResource(R.id.play_status_btn,R.drawable.play_audio)
                }
                "progress"->{
                    //播放进度
                    val qmuiSlider=holder.getView<QMUISlider>(R.id.audio_slider)
                    qmuiSlider.currentProgress=item.progress
                }
                "loading"->{
                    //播放器需要加载
                    holder.setImageResource(R.id.play_status_btn,R.drawable.audio_player_loading)

                }
                else -> {}
            }
        }
    }



    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: RecordMediaInfo?) {
            if (item==null)return

        holder.setText(R.id.audio_title,item.recordedTime)
        holder.setText(R.id.audio_text,item.content)
        holder.setText(R.id.duration_time,item.duration)

        val slider=holder.getView<QMUISlider>(R.id.audio_slider)
        slider.currentProgress=item.progress



    }

    override fun onCreateViewHolder(
        context: Context,
        parent: ViewGroup,
        viewType: Int
    ): QuickViewHolder {
        return QuickViewHolder(R.layout.adapter_audio_info,parent)
    }


}