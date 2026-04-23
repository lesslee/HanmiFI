package com.hanmi.fis.index.record

import android.Manifest
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.WindowManager
import androidx.activity.viewModels
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.ActivityRecordAudioBinding
import com.blankj.utilcode.util.FileUtils
import com.blankj.utilcode.util.TimeUtils
import com.blankj.utilcode.util.ToastUtils
import com.hanmi.common.base.BaseViewBindingActivity
import com.hanmi.common.extend.getStringExtraValue
import com.hanmi.common.net.await
import com.hanmi.common.net.spawnScope
import com.hanmi.common.net.retrofit
import com.hanmi.common.utils.DialogXUtils
import com.hanmi.fis.index.record.adapter.AudioListAdapter
import com.hanmi.fis.index.record.event.RefreshEvent
import com.hanmi.fis.utils.AudioRecordManager
import com.hanmi.fis.utils.DynamicCountDownTimer
import com.hanmi.fis.utils.YunVodHelper
import com.hjq.bar.OnTitleBarListener
import com.hjq.bar.TitleBar
import com.hjq.permissions.OnPermissionCallback
import com.hjq.permissions.XXPermissions
import com.kongzue.dialogx.dialogs.WaitDialog
import com.qmuiteam.qmui.kotlin.onClick
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import java.io.File


class RecordAudioActivity : BaseViewBindingActivity() {

    private lateinit var binding: ActivityRecordAudioBinding
    private lateinit var audioManager: AudioRecordManager
    private val audioAdapter by lazy { AudioListAdapter() }
    private var currentPlayingPosition = -1
    private lateinit var exoPlayer: ExoPlayer

    private var isApplyCompleted = true//会议进行中还是已完成，默认已完成
    private val viewModel: VodViewModel by viewModels()
    private var applyId = ""
    private var typeId = ""
    private var lecturerId = ""


    private val timer by lazy { DynamicCountDownTimer(60 * 1000L, 1000L) }

    override fun render(savedInstanceState: Bundle?): View {
        binding = ActivityRecordAudioBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun viewDidCreate() {
        super.viewDidCreate()

        keepCurrentScreenOn()

        initExoPlayer()

        initAudio()
        initCountDownTimer()
        initRecyclerView()





    }

    override fun viewWillUpdate() {
        super.viewWillUpdate()
        applyId = intent.getStringExtraValue("apply_id")
        typeId = intent.getStringExtraValue("type_id")
        lecturerId = intent.getStringExtra("lecture_id") ?: ""
        getMeetingRecordInfo(applyId, typeId, lecturerId)
    }


    private fun initExoPlayer() {
        exoPlayer = ExoPlayer.Builder(this).build()
        exoPlayer.prepare()

    }

    private fun keepCurrentScreenOn() {
        //保持当前Activity屏幕长亮
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

    }

    private fun initAudio() {

        val audioPath = File(cacheDir, "mo_audio").absolutePath
        audioManager = AudioRecordManager.getInstance(audioPath)
    }

    private fun initCountDownTimer() {
        timer.onTick {
            binding.audioDesc.text = "${it / 1000} 秒后自动结束录制"

        }
        timer.onFinish {
            audioRecordStop()
            uploadAudio()
        }
    }

    private fun initRecyclerView() {

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@RecordAudioActivity)
            adapter = audioAdapter
            /*addItemDecoration(
                LinearDividerDecoration.create(
                    Color.TRANSPARENT,
                    SizeUtils.dp2px(10f)
                )
            )*/
        }

    }

    private fun audioRecordStop() {
        if (audioManager.isRecording) {
            audioManager.stop()
            timer.cancel()
            binding.audioRipple.stopRippleAnimation()
            binding.audioDesc.text = "点击开始录制"
        }
    }

    private fun audioRecordStart() {


        if (!audioManager.isRecording) {
            if (exoPlayer.isPlaying) {
                //如果正在播放录音则暂停
                stopCurrentPlayingAudio()
            }
            audioManager.prepareAudio()
            timer.setMillisInFuture(60 * 1000L)
            timer.start()
        }
    }

    override fun setViewListener() {
        super.setViewListener()
        binding.titleBar.setOnTitleBarListener(object : OnTitleBarListener {
            override fun onLeftClick(titleBar: TitleBar?) {


                if (audioManager.isRecording) {
                    DialogXUtils.showMessageDialog(
                        "现在正在录音，确定要退出吗？",
                        cancelText = "取消",
                        confirmAction = {
                            audioRecordStop()
                            finish()

                        })
                } else {
                    finish()
                }


            }
        })
        binding.audioBtn.onClick {
            if (isApplyCompleted) return@onClick

            requestAudioPermission {
                if (audioManager.isRecording) {

                    audioRecordStop()
                    uploadAudio()
                } else {
                    audioRecordStart()
                }
            }
        }

        audioManager.setOnAudioStateListener {
            binding.audioRipple.startRippleAnimation()
        }

        audioAdapter.addOnItemChildClickListener(R.id.play_status_btn) { _, _, position ->
            //播放&暂停
            if (audioManager.isRecording) return@addOnItemChildClickListener


            if (exoPlayer.isPlaying) {
                //暂停
                exoPlayer.pause()
                stopCurrentPlayingAudio()
            } else {
                //播放
                val audioItem = audioAdapter.getItem(position) ?: return@addOnItemChildClickListener
                exoPlayer.setMediaItem(MediaItem.fromUri(audioItem.mediaPath))
                exoPlayer.play()
                currentPlayingPosition = position
            }


        }
        audioAdapter.addOnItemChildClickListener(R.id.delete_audio) { _, _, position ->
            // 删除
            if (audioManager.isRecording) return@addOnItemChildClickListener

            val item = audioAdapter.getItem(position) ?: return@addOnItemChildClickListener
            if (isApplyCompleted) return@addOnItemChildClickListener

            if (exoPlayer.isPlaying) {
                exoPlayer.pause()
            }
            DialogXUtils.showMessageDialog("确定要删除该音频？", "确定", "取消", {

                deleteAudio(applyId, item.mediaId, position)
            })


        }


        exoPlayer.addListener(object : Player.Listener {


            override fun onIsLoadingChanged(isLoading: Boolean) {
                super.onIsLoadingChanged(isLoading)
                if (isLoading) {
                    audioAdapter.notifyItemChanged(currentPlayingPosition, "loading")
                } else {
                    audioAdapter.notifyItemChanged(currentPlayingPosition, "playing")
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    audioAdapter.notifyItemChanged(currentPlayingPosition, "playing")
                    //更新播放进度
                    updateAudioProgress()
                } else {
                    audioAdapter.notifyItemChanged(currentPlayingPosition, "pause")
                }

            }


            override fun onPlayerError(error: PlaybackException) {
                when (error.cause) {
                    is HttpDataSource.InvalidResponseCodeException -> {}
                    is HttpDataSource.HttpDataSourceException -> {}
                    else -> {}
                }
            }

        })

        binding.recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {


                if (!exoPlayer.isPlaying) return
                val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()
                val lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition()

                if (currentPlayingPosition !in firstVisibleItemPosition..lastVisibleItemPosition) {
                    //滑出屏幕了

                    if (exoPlayer.isPlaying) {
                        exoPlayer.pause()
                        stopCurrentPlayingAudio()

                    }
                }

            }
        })


    }

    private fun updateAudioProgress() {


        Handler(Looper.getMainLooper()).post(object : Runnable {
            override fun run() {


                val item = audioAdapter.getItem(currentPlayingPosition) ?: return
                val progress = exoPlayer.currentPosition.toFloat() / exoPlayer.duration
                item.progress = (progress * 100).toInt()

                audioAdapter.notifyItemChanged(currentPlayingPosition, "progress")
                if (exoPlayer.isPlaying) {
                    Handler(Looper.myLooper()!!).postDelayed(this, 1000)
                } else {

                    stopCurrentPlayingAudio()
                }


            }

        })


    }


    override fun onPause() {
        super.onPause()

        if (exoPlayer.isPlaying) {
            stopCurrentPlayingAudio()
            exoPlayer.pause()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        exoPlayer.release()
        deleteCacheAudio()
    }

    private fun deleteCacheAudio() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                FileUtils.delete(File(cacheDir, "mo_audio"))
            }catch (_:Exception){
            }

        }

    }


    private fun stopCurrentPlayingAudio() {
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
        }

        val item = audioAdapter.getItem(currentPlayingPosition) ?: return
        item.progress = 0

        audioAdapter.notifyItemChanged(currentPlayingPosition, "pause")
        audioAdapter.notifyItemChanged(currentPlayingPosition, "progress")
        currentPlayingPosition = -1

    }

    private fun uploadAudio() {
        val audioFile = File(audioManager.currentFilePath)
//        if (!audioFile.exists()) return

//        val audioTitle = TimeUtils.millis2String(audioFile.lastModified(), "MM月dd日 HH点mm分ss秒")
//        val duration = AudioHelper.getDuration(audioFile.absolutePath)

        // uploadAliYun(audioFile.absolutePath)

        uploadAudio(audioFile.absolutePath)

    }

    private fun uploadAudio(audioPath: String) {
        spawnScope {
            if (audioPath.isEmpty()) {
                ToastUtils.showLong("音频不存在，请重新录制")
                return@spawnScope
            }


            val authInfo = await { retrofit.getDefaultService().getAliYunAuthInfo() }
            if (authInfo.isNotOk) {
                ToastUtils.showShort("音频服务身份认证失败,请重试")
                return@spawnScope
            }

            val result =
                YunVodHelper.awaitUploadMedia(this, YunVodHelper.AUDIO, audioPath, authInfo.data,
                    onProgress = { WaitDialog.show(this, "上传进度${(it * 100).toInt()}%", it) })

            WaitDialog.show(this, "Loading...")

            if (result.videoid.isNullOrEmpty()) {
                ToastUtils.showShort("音频上传失败，请重试")
                return@spawnScope
            }

            val res = await {
                retrofit.getDefaultService().uploadMediaInfo(
                    applyId,
                    typeId,
                    "",
                    result.videoid ?: "",
                    lecturerId = lecturerId,
                    mediaCreatedTime = TimeUtils.getNowString()
                )
            }
            if (res.ok()) {
                audioAdapter.submitList(res.data.mediaList)
                ToastUtils.showShort("上传成功")
                EventBus.getDefault().post(RefreshEvent())
            } else {
                ToastUtils.showLong(res.msg)
            }

        }
    }


    private fun uploadAliYun(audioPath: String) {
        viewModel.uploadMediaToAliYun(
            this,
            YunVodHelper.AUDIO,
            audioPath,
            onFailed = { _, _, message ->

                ToastUtils.showShort("上传失败:$message")
            },
            onSuccess = { _, result ->
                println("${result.videoid},${result.imageUrl}")
                updateMediaInfo(applyId, typeId, result.videoid)
            })

    }

    //将上传阿里服务器的音频信息更新到自己服务器
    private fun updateMediaInfo(applyId: String, typeId: String, mediaId: String) {
        spawnScope(false) {
            val res = await {
                retrofit.getDefaultService()
                    .uploadMediaInfo(applyId, typeId, "", mediaId, lecturerId = lecturerId)
            }
            WaitDialog.dismiss()
            if (res.ok()) {
                audioAdapter.submitList(res.data.mediaList)
                ToastUtils.showShort("上传成功")
                EventBus.getDefault().post(RefreshEvent())
            } else {
                ToastUtils.showShort(res.msg)
            }
        }
    }

    private fun getMeetingRecordInfo(applyId: String, typeId: String, lecturerId: String) {

        spawnScope {
            val res =
                await {
                    retrofit.getDefaultService().getMeetingRecordInfo(applyId, typeId, lecturerId)
                }
            if (res.ok()) {
                res.data?.let {
                    audioAdapter.submitList(it.mediaList)
                    isApplyCompleted = it.isApplyCompleted
                }
            } else {
                ToastUtils.showShort(res.msg)
            }
        }
    }


    private fun deleteAudio(applyId: String, videoId: String, position: Int) {
        spawnScope {
            val res = await { retrofit.getDefaultService().deleteVideo(applyId, videoId) }
            if (res.ok()) {

                audioAdapter.removeAt(position)

            } else {
                ToastUtils.showShort(res.msg)
            }
        }
    }


    private fun requestAudioPermission(block: (allGranted: Boolean) -> Unit) {
        val permissionList = mutableListOf<String>()
        permissionList.add(Manifest.permission.RECORD_AUDIO)

        XXPermissions.with(this).permission(permissionList)
            .unchecked()
            .request(object : OnPermissionCallback {

                override fun onGranted(permissions: MutableList<String>, allGranted: Boolean) {
                    if (!allGranted) {
                        return
                    }
                    block(true)
                }

                override fun onDenied(permissions: MutableList<String>, doNotAskAgain: Boolean) {
                    block(false)
                    if (doNotAskAgain) {
                        // 如果是被永久拒绝就跳转到应用权限系统设置页面
                        DialogXUtils.showMessageDialog(
                            "录音权限被永久拒绝了，需要您手动授予权限",
                            "是",
                            "否",
                            {
                                XXPermissions.startPermissionActivity(
                                    this@RecordAudioActivity,
                                    permissions
                                )
                            })
                    } else {
                        ToastUtils.showShort("录音权限获取失败")
                    }
                }
            })
    }
}