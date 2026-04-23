package com.hanmi.fis.index.record.adapter

import android.content.Context
import android.view.ViewGroup
import androidx.core.view.isGone
import com.bjhanmiit.MO.R
import com.chad.library.adapter4.BaseDifferAdapter
import com.chad.library.adapter4.viewholder.QuickViewHolder
import com.hanmi.fis.index.record.VideoCoverPlayer
import com.hanmi.fis.index.record.entity.RecordMediaInfo
import com.qmuiteam.qmui.kotlin.onClick

class VideoListAdapter:BaseDifferAdapter<RecordMediaInfo,QuickViewHolder>(RecordMediaDiffer()) {




    override fun onCreateViewHolder(
        context: Context,
        parent: ViewGroup,
        viewType: Int
    ): QuickViewHolder {

        return QuickViewHolder(R.layout.adapter_record_video,parent)
    }



    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: RecordMediaInfo?) {
        if (item==null)return

        val player=holder.getView<VideoCoverPlayer>(R.id.video_player)
//        val player=holder.getView<StandardGSYVideoPlayer>(R.id.video_player)


        holder.setText(R.id.video_name,item.recordedTime )


        player.apply {
            setUpLazy(item.mediaPath,true,null,null,null)
            loadCoverImageByVideoFrame(item.mediaPath)
            initUIState()//防止播放进度错位
            backButton.isGone=true
            fullscreenButton.onClick {
                startWindowFullscreen(context,false,true)
                isReleaseWhenLossAudio=true
            }
        }
        player.playTag=this.javaClass.simpleName
        player.playPosition=position

    }





}

