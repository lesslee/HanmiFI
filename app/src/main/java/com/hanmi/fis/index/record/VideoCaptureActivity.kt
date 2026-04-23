package com.hanmi.fis.index.record


import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Bundle
import android.os.CountDownTimer
import android.provider.MediaStore
import android.view.HapticFeedbackConstants
import android.view.View
import com.bjhanmiit.MO.databinding.ActivityVideoCaptureBinding
import com.blankj.utilcode.util.ToastUtils
import com.hanmi.common.base.BaseViewBindingActivity
import com.hanmi.common.utils.log.CaughtExceptionHelper
import com.hanmi.fis.widgets.camerax.CameraPreView
import com.hanmi.fis.widgets.camerax.CameraXController
import com.hanmi.fis.widgets.camerax.VideoCaptureListener
import com.hjq.bar.OnTitleBarListener
import com.hjq.bar.TitleBar
import com.qmuiteam.qmui.kotlin.onClick
import java.io.File


class VideoCaptureActivity : BaseViewBindingActivity() {
    private lateinit var binding: ActivityVideoCaptureBinding
    private lateinit var cameraController: CameraXController

    private var timer: CountDownTimer? = null

    private var currentVideoPath = ""//视频路径
    private var currentVideoCoverPath = ""//视频封面路径

    override fun render(savedInstanceState: Bundle?): View {
        binding = ActivityVideoCaptureBinding.inflate(layoutInflater)
        return binding.root

    }

    override fun viewDidCreate() {
        super.viewDidCreate()
        cameraController = CameraXController(this, binding.preview, null)
        cameraController.setVideoPath(File(cacheDir,"mo_video").absolutePath)
        cameraController.openCameraPreView()

    }


    override fun setViewListener() {
        super.setViewListener()

        binding.titleBar.setOnTitleBarListener(object : OnTitleBarListener {
            override fun onLeftClick(titleBar: TitleBar?) {
                super.onLeftClick(titleBar)
                finish()
            }
        })

        binding.controllerView.setOnCameraPreViewListener(object :
            CameraPreView.OnCameraPreViewListener {
            override fun previewFocus(x: Float, y: Float) {
                cameraController.focus(x, y, true)
            }

            override fun zoom(out: Boolean) {
                cameraController.zoom(out)
            }

        })

        binding.record.setOnRecordClickListener {
            binding.record.performHapticFeedback(
                HapticFeedbackConstants.LONG_PRESS,
                HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING
            )
            cameraController.takeVideo()


        }

        cameraController.setVideoCaptureListener(object : VideoCaptureListener {
            override fun onCaptureStart() {
                binding.record.workingState(true)
                startTimer()
                binding.recordTime.visibility = View.VISIBLE
                binding.uploadBtn.visibility = View.GONE
            }

            override fun onCaptureSuccess(uri: Uri) {
                binding.record.workingState(false)
                binding.recordTime.visibility = View.GONE
                binding.uploadBtn.visibility = View.VISIBLE

                currentVideoPath = getPathByUri(this@VideoCaptureActivity, uri)


                getVideoCoverImage(uri)?.let {
                    binding.videoCover.setImageBitmap(it)

                    currentVideoCoverPath = File(
                        cacheDir,
                        "mo_video/${File(currentVideoPath).name}.png"
                    ).absolutePath
                    /* val result =
                         ImageUtils.save(it, currentVideoCoverPath, Bitmap.CompressFormat.PNG)
                     println("封面结果:$result")*/
                }




                timer?.cancel()
            }

            override fun onCaptureFail(cause: Throwable?) {
                timer?.cancel()
                binding.record.workingState(false)
                binding.uploadBtn.visibility = View.GONE
                binding.recordTime.visibility = View.GONE
                ToastUtils.showShort("录制失败")
                cause?.printStackTrace()
            }

        })
        binding.uploadBtn.onClick {
            if (currentVideoPath.isEmpty()) {
                ToastUtils.showShort("当前拍摄的视频已经被删除了，请重新拍摄")
                return@onClick
            }
            val i = Intent()
            i.putExtra("video_path", currentVideoPath)
            i.putExtra("video_cover_path", currentVideoCoverPath)
            setResult(RESULT_OK, i)
            finish()
        }
    }

    private fun startTimer() {

        if (timer != null) {
            timer?.cancel()
            timer = null
        }
        var seconds = 0L
        timer = object : CountDownTimer(1 * 1000 * 60L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                seconds++
                binding.recordTime.text = formatSeconds(seconds)
            }

            override fun onFinish() {
                this.cancel()
                seconds = 0L
                cameraController.takeVideo()

            }
        }
        timer?.start()


    }

    override fun onPause() {
        super.onPause()


        binding.recordTime.visibility = View.GONE
        timer?.cancel()
    }

    private fun formatSeconds(seconds: Long): String {

        return if (seconds <= 0) {
            "00:00"
        } else if (seconds < 60) {
            String.format("00:%02d", seconds % 60)
        } else if (seconds < 3600) {
            String.format("%02d:%02d", seconds / 60, seconds % 60)
        } else {
            String.format("%02d:%02d:%02d", seconds / 3600, seconds % 3600, seconds % 60)
        }

    }


    private fun getVideoCoverImage(uri: Uri): Bitmap? {
        var bitmap: Bitmap? = null
        try {
            val media = MediaMetadataRetriever()
            media.setDataSource(this, uri)
            bitmap = media.frameAtTime
            media.release()
            return bitmap
        } catch (e: Exception) {
            CaughtExceptionHelper.trace(e,this,"getVideoCoverImage($uri)")
            e.printStackTrace()
        }

        return bitmap
    }


    private fun getPathByUri(context: Context, uri: Uri): String {
        var filePath = ""
        if (uri.scheme.equals("file", true)) {
            filePath = uri.path ?: ""
        } else if (uri.scheme.equals("content", true)) {
            val projection = arrayOf(MediaStore.Video.Media.DATA)
            context.contentResolver.query(uri, projection, null, null, null).use {

                if (it != null && it.moveToFirst()) {
                    val columnIndex = it.getColumnIndex(MediaStore.Video.Media.DATA)
                    if (columnIndex!=-1){
                        filePath = it.getString(columnIndex)
                    }

                }
            }
        }

        return filePath
    }


}