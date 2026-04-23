package com.hanmi.fis.index.record

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import com.bjhanmiit.MO.R
import com.shuyu.gsyvideoplayer.video.StandardGSYVideoPlayer

class StandardAudioPlayer:StandardGSYVideoPlayer {

    constructor(context: Context?, fullFlag: Boolean?) : super(context, fullFlag)
    constructor(context: Context?) : super(context)
    constructor(context: Context?, attrs: AttributeSet?) : super(context, attrs)


    override fun getLayoutId(): Int {
//        return super.getLayoutId()
        return  R.layout.view_standard_audio_player
    }

    override fun touchSurfaceMove(deltaX: Float, deltaY: Float, y: Float) {
        super.touchSurfaceMove(deltaX, deltaY, y)
        mChangePosition=false
        mChangeVolume=false
        mBrightness=false
    }

    override fun touchDoubleUp(e: MotionEvent?) {
//        super.touchDoubleUp(e)
    }


    
}