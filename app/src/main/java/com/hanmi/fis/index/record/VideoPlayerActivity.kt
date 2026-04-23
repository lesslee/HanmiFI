package com.hanmi.fis.index.record

import android.os.Bundle
import android.view.View
import coil.ImageLoader
import coil.decode.VideoFrameDecoder
import com.bjhanmiit.MO.databinding.ActivityVideoPlayerBinding
import com.hanmi.common.base.BaseViewBindingActivity

class VideoPlayerActivity : BaseViewBindingActivity() {
    private lateinit var binding:ActivityVideoPlayerBinding


    override fun render(savedInstanceState: Bundle?): View {
        binding=ActivityVideoPlayerBinding.inflate(layoutInflater)
        return binding.root
    }


    override fun viewDidCreate() {
        val url1="http://video.hanmiit.com.cn/sv/3f4e1392-18f27da56de/3f4e1392-18f27da56de.mp4"
        val url2="https://www.w3schools.com/html/movie.mp4"

        val imageLoader = ImageLoader.Builder(this)
            .components {
                add(VideoFrameDecoder.Factory())
            }
            .build()
        /*binding.coverView.load(url2,imageLoader){
            videoFrameMillis(1000)
        }*/




    }

    override fun setViewListener() {

    }



}