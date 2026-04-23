package com.hanmi.fis.index.record

import android.Manifest
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.ActivityRecordVideoBinding
import com.blankj.utilcode.util.FileUtils
import com.blankj.utilcode.util.SizeUtils
import com.blankj.utilcode.util.TimeUtils
import com.blankj.utilcode.util.ToastUtils
import com.hanmi.common.base.BaseViewBindingActivity
import com.hanmi.common.extend.smoothScrollTo
import com.hanmi.common.net.await
import com.hanmi.common.net.spawnScope
import com.hanmi.common.net.retrofit
import com.hanmi.common.utils.DialogXUtils
import com.hanmi.common.utils.StartActivityLauncher
import com.hanmi.fis.index.record.adapter.VideoListAdapter
import com.hanmi.fis.index.record.event.RefreshEvent
import com.hanmi.fis.utils.YunVodHelper
import com.hjq.bar.OnTitleBarListener
import com.hjq.bar.TitleBar
import com.hjq.permissions.OnPermissionCallback
import com.hjq.permissions.XXPermissions
import com.kongzue.dialogx.dialogs.WaitDialog
import com.qmuiteam.qmui.kotlin.onClick
import com.rubensousa.decorator.LinearDividerDecoration
import com.shuyu.gsyvideoplayer.GSYVideoManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import java.io.File
import java.util.Date

class RecordVideoActivity : BaseViewBindingActivity() {
    private lateinit var binding: ActivityRecordVideoBinding
    private val videoAdapter by lazy { VideoListAdapter() }
    private lateinit var launcher: ActivityResultLauncher<Intent>


    private val imageLauncher =
        StartActivityLauncher(this, ActivityResultContracts.StartActivityForResult())
    private var isApplyCompleted = true//会议进行中还是已完成，默认已完成
    private val viewModel: VodViewModel by viewModels()

    private var applyId = ""
    private var typeId = ""
    private var lectureId = ""

    override fun render(savedInstanceState: Bundle?): View {
        binding = ActivityRecordVideoBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun viewWillCreate() {
        super.viewWillCreate()


        applyId = intent.getStringExtra("apply_id") ?: ""
        typeId = intent.getStringExtra("type_id") ?: ""
        lectureId = intent.getStringExtra("lecture_id") ?: ""
    }

    override fun viewDidCreate() {
        super.viewDidCreate()
        initRecyclerView()
       // registerActivityResult()


        getRecordMediaList(applyId, typeId, lectureId)

    }


    private fun initRecyclerView() {
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@RecordVideoActivity)
            adapter = videoAdapter
            addItemDecoration(
                LinearDividerDecoration.create(
                    Color.TRANSPARENT,
                    SizeUtils.dp2px(26f)
                )
            )
        }
    }


    private fun registerActivityResult() {
        launcher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == RESULT_OK) {
                val videoPath = it.data?.getStringExtra("video_path") ?: ""

                println("视频地址:$videoPath")

                // uploadVideoToAliYun(videoPath)
                uploadVideo(videoPath)


            }
        }
    }


    override fun setViewListener() {
        super.setViewListener()
        binding.titleBar.setOnTitleBarListener(object : OnTitleBarListener {
            override fun onLeftClick(titleBar: TitleBar?) {
                finish()
            }

        })

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (GSYVideoManager.backFromWindowFull(this@RecordVideoActivity)) {
                    return
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }


            }
        })

        binding.videoCapture.onClick {

            if (isApplyCompleted) return@onClick

            requestCameraPermission {
                val i = Intent(this, VideoCaptureActivity::class.java)
                //launcher.launch(i)
                imageLauncher.launch(i) {
                    if (it.resultCode == RESULT_OK) {
                        val videoPath = it.data?.getStringExtra("video_path") ?: ""
                        uploadVideo(videoPath)
                    }
                }
            }


        }

        videoAdapter.addOnItemChildClickListener(R.id.video_delete) { _, _, position ->
            val item = videoAdapter.getItem(position) ?: return@addOnItemChildClickListener
            if (isApplyCompleted) return@addOnItemChildClickListener

            DialogXUtils.showMessageDialog("确定要删除该视频？", "确定", "取消", {

                deleteVideo(applyId, item.mediaId, position)
            })
        }

        binding.recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {

                val playPosition = GSYVideoManager.instance().playPosition
                if (playPosition < 0) return
                val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()
                val lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition()

                if (playPosition in firstVisibleItemPosition..lastVisibleItemPosition) {
                    GSYVideoManager.onResume()
                } else {
                    GSYVideoManager.onPause()
                }

            }
        })
    }

    override fun onPause() {
        super.onPause()
        GSYVideoManager.onPause()
    }

    override fun onResume() {
        super.onResume()
        GSYVideoManager.onResume()
    }

    override fun onDestroy() {
        super.onDestroy()
        GSYVideoManager.releaseAllVideos()
        deleteCacheVideos()
    }

    private fun deleteCacheVideos() {

        CoroutineScope(Dispatchers.IO).launch {
            try {

             FileUtils.delete(File(cacheDir, "mo_video"))
            }catch (_:Exception){

            }

        }


    }


    private fun uploadVideoToAliYun(videoPath: String) {

        viewModel.uploadMediaToAliYun(this, YunVodHelper.VIDEO, videoPath, { _, _, message ->
            ToastUtils.showShort("上传失败:$message")
        }, { _, result ->
            val time = TimeUtils.date2String(Date(), "yyyy-MM-dd HH:mm:ss")
            updateMediaInfo(
                applyId,
                typeId,
                result.videoid ?: "",
                result.imageUrl ?: "",
                time,
                lectureId
            )
        })
    }


    private fun uploadVideo(videoPath: String) {
        //DialogX 获取Activity栈最上方的Activity作为context调用show()的，
        // 频繁打开关闭Activity导致context失效而无法显示loading(当前场景拍摄视频打了Activity又关闭了)，
        // 此时调用show()需要单独传入Activity作为context
        spawnScope(dialog = false, onComplete = { WaitDialog.dismiss(this) }) {


            if (videoPath.isEmpty()) {
                ToastUtils.showLong("视频不存在")
                return@spawnScope
            }
            WaitDialog.show(this, "Loading")
            val authInfo = await { retrofit.getDefaultService().getAliYunAuthInfo() }
            if (authInfo.isNotOk) {
                ToastUtils.showShort("视频服务身份认证失败,请重试")
                return@spawnScope
            }

            val result =
                YunVodHelper.awaitUploadMedia(this, YunVodHelper.VIDEO, videoPath, authInfo.data,
                    onProgress = { WaitDialog.show(this, "上传进度${(it * 100).toInt()}%", it) })
            WaitDialog.show(this, "Loading...")


            if (result.videoid.isNullOrEmpty()) {
                ToastUtils.showShort("视频上传失败，请重试")
                return@spawnScope
            }

            val res = await {
                retrofit.getDefaultService().uploadMediaInfo(
                    applyId,
                    typeId,
                    result.imageUrl ?: "",
                    result.videoid ?: "",
                    mediaCreatedTime = TimeUtils.getNowString(),
                    null,
                    null,
                    null,
                    lectureId
                )
            }
            if (res.ok()) {
                videoAdapter.submitList(res.data.mediaList)
                ToastUtils.showShort("上传成功")
                EventBus.getDefault().post(RefreshEvent())
                binding.recyclerView.smoothScrollTo(0)
            } else {
                ToastUtils.showShort(res.msg)
            }
        }
    }


    //将上传阿里服务器的视频信息更新到自己服务器
    private fun updateMediaInfo(
        applyId: String,
        typeId: String,
        videoId: String,
        videoUrl: String,
        time: String,
        lectureId: String
    ) {
        spawnScope(false) {
            val res = await {
                retrofit.getDefaultService().uploadMediaInfo(
                    applyId,
                    typeId,
                    videoUrl,
                    videoId,
                    mediaCreatedTime = time,
                    null,
                    null,
                    null,
                    lectureId
                )
            }
            WaitDialog.dismiss()
            if (res.ok()) {
                videoAdapter.submitList(res.data.mediaList)
                ToastUtils.showShort("上传成功")
                EventBus.getDefault().post(RefreshEvent())
                binding.recyclerView.smoothScrollTo(0)
            } else {

                ToastUtils.showShort(res.msg)
            }
        }
    }


    private fun getRecordMediaList(applyId: String, typeId: String, lectureId: String) {

        spawnScope {
            val res =
                await {
                    retrofit.getDefaultService().getMeetingRecordInfo(applyId, typeId, lectureId)
                }
            if (res.ok()) {
                res.data?.let {
                    videoAdapter.submitList(it.mediaList)
                    isApplyCompleted = it.isApplyCompleted
                }
            } else {
                ToastUtils.showShort(res.msg)
            }
        }
    }


    private fun deleteVideo(applyId: String, videoId: String, position: Int) {
        spawnScope {
            val res = await { retrofit.getDefaultService().deleteVideo(applyId, videoId) }
            if (res.ok()) {

                videoAdapter.removeAt(position)

            } else {
                ToastUtils.showShort(res.msg)
            }
        }
    }


    private fun requestCameraPermission(block: () -> Unit) {

        val permissionList = mutableListOf<String>()

        if (Build.VERSION.SDK_INT <= 28) {
            permissionList.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }

        permissionList.add(Manifest.permission.RECORD_AUDIO)
        permissionList.add(Manifest.permission.CAMERA)

        XXPermissions.with(this)
            .permission(permissionList)
            .unchecked()
            .request(object : OnPermissionCallback {

                override fun onGranted(permissions: MutableList<String>, allGranted: Boolean) {
                    if (!allGranted) {
                        ToastUtils.showShort("获取部分权限成功，但部分权限未正常授予")
                        return
                    }
                    block()
                }

                override fun onDenied(permissions: MutableList<String>, doNotAskAgain: Boolean) {

                    if (doNotAskAgain) {
                        // 如果是被永久拒绝就跳转到应用权限系统设置页面
                        DialogXUtils.showMessageDialog(
                            "相机权限被永久拒绝了，需要您手动授予权限",
                            "是",
                            "否",
                            {
                                XXPermissions.startPermissionActivity(
                                    this@RecordVideoActivity,
                                    permissions
                                )
                            })
                    } else {
                        ToastUtils.showShort("相机权限获取失败")
                    }
                }
            })

    }
}
