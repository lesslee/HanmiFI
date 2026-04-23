package com.hanmi.fis.index.record


import android.Manifest
import android.content.Context
import android.content.Intent
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.FileProvider
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.alibaba.sdk.android.vod.upload.VODUploadCallback
import com.alibaba.sdk.android.vod.upload.model.UploadFileInfo
import com.alibaba.sdk.android.vod.upload.model.VodUploadResult
import com.baidu.location.BDLocation
import com.baidu.location.LocationClient
import com.baidu.mapapi.model.LatLng
import com.baidu.mapapi.search.core.PoiInfo
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.ActivityRecordPhotoBinding
import com.blankj.utilcode.util.FileUtils
import com.blankj.utilcode.util.SizeUtils
import com.blankj.utilcode.util.TimeUtils
import com.blankj.utilcode.util.ToastUtils
import com.hanmi.common.base.BaseViewBindingActivity
import com.hanmi.common.extend.getParcelableData
import com.hanmi.common.extend.getStringExtraValue
import com.hanmi.common.net.await
import com.hanmi.common.net.retrofit
import com.hanmi.common.net.spawnScope
import com.hanmi.common.utils.BaiduLocationHelper
import com.hanmi.common.utils.DialogXUtils
import com.hanmi.common.utils.ImageHelper
import com.hanmi.common.utils.LocalStorage
import com.hanmi.common.utils.Offset
import com.hanmi.common.utils.StartActivityLauncher
import com.hanmi.common.utils.StatusBarUtils
import com.hanmi.common.utils.log.CaughtExceptionHelper
import com.hanmi.common.widgets.MessagePopup
import com.hanmi.fis.index.record.adapter.PhotoAdapter
import com.hanmi.fis.index.record.entity.MeetingRecordInfo
import com.hanmi.fis.index.record.event.RefreshEvent
import com.hanmi.fis.index.view.ImageGridDivider
import com.hanmi.fis.index.view.PreviewPhotoPopup
import com.hanmi.fis.utils.YunVodHelper
import com.hjq.bar.OnTitleBarListener
import com.hjq.bar.TitleBar
import com.hjq.permissions.OnPermissionCallback
import com.hjq.permissions.XXPermissions
import com.kongzue.dialogx.dialogs.WaitDialog
import com.lxj.xpopup.XPopup
import com.qmuiteam.qmui.kotlin.onClick
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import java.io.File
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class RecordPhotoActivity : BaseViewBindingActivity() {

    private lateinit var binding: ActivityRecordPhotoBinding

    private val imageGridAdapter by lazy { PhotoAdapter(3) }


    private var currentAddress = ""
    /* private val imageLauncher =
         StartActivityLauncher(this, SimpleActivityResultContracts.TakePicture())*/

    private val tempLauncher = StartActivityLauncher(this, ActivityResultContracts.GetContent())

    private lateinit var pictureLauncher: ActivityResultLauncher<Uri>
    private lateinit var albumLauncher: ActivityResultLauncher<PickVisualMediaRequest>
    private var imageUri: Uri = Uri.EMPTY


    private val activityLauncher =
        StartActivityLauncher(this, ActivityResultContracts.StartActivityForResult())

    private var isApplyCompleted = true//会议进行中还是已完成，默认已完成
    private var needGps = false //是否需要请求定位

    private var latlng = LatLng(0.0, 0.0)//当前位置经纬度
    private var poiId = ""

    private var applyId = ""
    private var typeId = ""


    override fun render(savedInstanceState: Bundle?): View {
        binding = ActivityRecordPhotoBinding.inflate(layoutInflater)
        return binding.root
    }



    override fun viewDidCreate() {
        super.viewDidCreate()

        val statusBarHeight= StatusBarUtils.getStatusBarHeight(this.baseContext)
        val param=binding.titleBar.layoutParams as ConstraintLayout.LayoutParams
        param.topMargin=statusBarHeight
        binding.titleBar.layoutParams=param

        needGps = intent.getBooleanExtra("need_gps", false)
        LocationClient.setAgreePrivacy(LocalStorage.getBoolean("agree_privacy", true))
        initRecyclerView()
        setTitle()
        needGpsBy(needGps)

        pictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) {
            if (it) {
                stepLog.append("完成拍摄($imageUri)")
                uploadImage(imageUri)

            }
        }

        albumLauncher = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) {

            it?.let { photo ->
                   uploadImage(photo)
                    stepLog.append("相册，")
            }
        }



        if ("samsung" == Build.BRAND ) {
            binding.titleBar.rightView.text = "相册"
        }



    }

    private fun needGpsBy(need: Boolean) {
        binding.nowLocationView.isVisible = need

        if (need) {
            checkGpsIsOpen {
                requestGpsPermission {
                    getBaiduLocation(this)
                }
            }
        }


    }

    private fun getBaiduLocation(context: Context) {
        lifecycleScope.launch {
            try {
                WaitDialog.show("定位中...")
                val loc = withContext(Dispatchers.IO) {
                    BaiduLocationHelper.awaitBaiduLocation(context)
                }
                WaitDialog.dismiss()
                //设置待上传的定位参数、显示定位信息
                setCurrentLocationAddress(loc)
                stepLog.append("获取到GPS(${loc.locType}),")
            } catch (e: Exception) {
                e.printStackTrace()
                WaitDialog.dismiss()
                ToastUtils.showLong(e.message)
                stepLog.append("获取GPS失败(${e.message}),")
            }
        }

    }


    override fun viewWillUpdate() {
        super.viewWillUpdate()
        applyId = intent.getStringExtraValue("apply_id")
        typeId = intent.getStringExtraValue("type_id")


        /*  lifecycleScope.launch {
              val loc = BaiduLocationHelper.awaitBaiduLocation(this@RecordPhotoActivity)
              getMeetingRecordInfo(applyId, typeId, loc.longitude, loc.latitude)
          }*/

        spawnScope(dialog = false) {
            if (needGps) {
                val loc = BaiduLocationHelper.awaitBaiduLocation(this@RecordPhotoActivity)
                getMeetingRecordInfo(applyId, typeId, loc.longitude, loc.latitude)
            } else {
                getMeetingRecordInfo(applyId, typeId)
            }

        }


    }


    private fun initRecyclerView() {
        binding.photoList.apply {
            val lm = GridLayoutManager(this@RecordPhotoActivity, 3)
            layoutManager = lm
            adapter = imageGridAdapter
            addItemDecoration(ImageGridDivider(SizeUtils.dp2px(12f)))
        }
    }

    private fun setTitle() {
        binding.titleBar.title = intent.getStringExtraValue("title")
    }


    override fun setViewListener() {
        super.setViewListener()
        binding.titleBar.setOnTitleBarListener(object : OnTitleBarListener {
            override fun onLeftClick(titleBar: TitleBar?) {
                finish()
            }

            override fun onRightClick(titleBar: TitleBar?) {

                if (isApplyCompleted) return

                albumLauncher.launch(
                    PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly).build()
                )


//                tempLauncher.launch("image/*") {
//                    lifecycleScope.launch {
//                        stepLog.append("相册：${it.toString()},")
//                        uploadImage(it ?: Uri.EMPTY)
//                    }
//                }
            }
        })

        imageGridAdapter.addOnItemChildClickListener(R.id.delete_photo) { _, _, position ->
            if (isApplyCompleted) return@addOnItemChildClickListener
            val item = imageGridAdapter.getItem(position) ?: return@addOnItemChildClickListener
            DialogXUtils.showMessageDialog(
                "确认要删除照片吗?",
                cancelText = "取消",
                confirmAction = {
                    deleteImage(applyId, item.mediaPath, position)
                })
        }
        imageGridAdapter.addOnItemChildClickListener(R.id.image) { _, _, position ->
            val item = imageGridAdapter.getItem(position) ?: return@addOnItemChildClickListener
            if (isApplyCompleted) return@addOnItemChildClickListener

            if ("ADD_BUTTON" == item.mediaId) {
                //添加照片
                requestPermissions {
                    //uploadImage()
                    stepLog.append("开始拍照,")
                    imageUri = getPictureUri()
                    pictureLauncher.launch(imageUri)
                }
            } else {
                XPopup.Builder(this).hasStatusBar(false)
                    .isViewMode(true)
                    .asCustom(
                        PreviewPhotoPopup(
                            this,
                            imageGridAdapter.getPhotoList(),
                            position
                        ).onDeleteMediaListener { pop, image, index ->
                            deleteImage(applyId, image.mediaPath, index) {
                                pop.deleteSuccess(index)
                            }

                        }).show()
            }
        }

        binding.nowLocationView.onClick {
            if (isApplyCompleted) return@onClick
            val i = Intent(this, MapActivity::class.java)
            i.putExtra("poi_id", poiId)
            activityLauncher.launch(i) {
                if (it.resultCode == RESULT_OK) {
                    it.data?.getParcelableData("poi", PoiInfo::class.java)?.let { poi ->
                        latlng = poi.location
                        binding.gpsAddress.text = poi.name
                        currentAddress = poi.name
                    }
                }
            }
        }

        binding.backBtn.onClick {
            finish()


        }

    }


    private val stepLog = StringBuffer()
    private fun uploadImage(imageUri: Uri) {
        stepLog.append("开始上传照片，")
        spawnScope(onError = {
            CaughtExceptionHelper.trace(
                IllegalArgumentException("${this.javaClass.simpleName} 拍照:$stepLog"),
                this,
                "uploadImage($imageUri)"
            )
        }) {
            stepLog.append("3,")
            if (imageUri.toString().isEmpty()) {
                ToastUtils.showLong("照片无效,请重新拍摄")
                stepLog.append("照片路径无效，")
                return@spawnScope
            }

            if (needGps) {
                //需要定位
                val result = BaiduLocationHelper.isValid(latlng)
                if (!result) {
                    DialogXUtils.showMessageDialog("未获取到定位，是否重新定位？", "确定", "取消", {
                        checkGpsIsOpen {
                            requestGpsPermission {
                                getBaiduLocation(this)
                            }
                        }

                    }, { finish() })
                    return@spawnScope
                }
            }


            val compressedImage = ImageHelper.awaitCompressImage(this@RecordPhotoActivity, imageUri)
            stepLog.append("图片压缩完成,")


            val offset = Offset(
                SizeUtils.dp2px(16F).toFloat(),
                SizeUtils.dp2px(16F).toFloat()
            )
            val waterImagePath =
                File(getImageCachePath(), "IMG_${formatDate()}.jpg").absolutePath
            val watermark = TimeUtils.getNowString()
            val watermarkImage =
                ImageHelper.addWatermark(this, compressedImage, watermark, offset, waterImagePath)
            stepLog.append("图片添加水印完成,")





            val authInfo = retrofit.getDefaultService().getAliYunAuthInfo()
            if (authInfo.isNotOk) {
                ToastUtils.showLong("图片服务身份认证失败，请重试")
                stepLog.append("阿里云服务身份认证失败,")
                return@spawnScope
            }

            val vodResult = YunVodHelper.awaitUploadMedia(
                this@RecordPhotoActivity,
                YunVodHelper.IMAGE,
                watermarkImage,
                authInfo.data,
                onProgress = {
                    WaitDialog.show(this, "上传进度${(it * 100).toInt()}%", it)
                })
            WaitDialog.show(this, "Loading...")


            if (vodResult.imageUrl.isNullOrEmpty()) {
                ToastUtils.showLong("图片上传失败，请重试")
                stepLog.append("图片上传阿里云服务器失败,")
                return@spawnScope
            }

            updateImageInfo(
                applyId,
                typeId,
                vodResult.imageUrl ?: "",
                latlng.longitude.toString(),
                latlng.latitude.toString(),
                currentAddress
            )

        }
    }


    private fun checkGpsIsOpen(block: (() -> Unit)? = null) {

        val lm = getSystemService(LocationManager::class.java)
        val isOpen = lm.isProviderEnabled(LocationManager.GPS_PROVIDER)

        if (isOpen) {
            block?.invoke()
        } else {
            DialogXUtils.showMessageDialog("打开定位服务来获取周围的位置信息", "确定", "取消", {

                val i = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                activityLauncher.launch(i) {
                    checkGpsIsOpen()
                    block?.invoke()
                }
            }, { finish() })
        }
    }


    private fun setCurrentLocationAddress(loc: BDLocation?) {
        if (loc == null) return
        latlng = LatLng(loc.latitude, loc.longitude)


        val poiList = loc.poiList ?: emptyList()
        if (poiList.isEmpty()) {
            binding.gpsAddress.text = loc.addrStr ?: "定位失败，重新选取"
            currentAddress = loc.addrStr ?: ""
        } else {
            val poi = poiList[0]
            binding.gpsAddress.text = poi.name
            currentAddress = poi.name ?: "定位失败，重新选取"

        }

    }


    private fun requestPermissions(block: () -> Unit) {
        val permissionList = mutableListOf<String>()

        permissionList.add(Manifest.permission.CAMERA)
        permissionList.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        permissionList.add(Manifest.permission.ACCESS_FINE_LOCATION)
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
                            "权限被永久拒绝了，需要您手动授予权限",
                            "是",
                            "否",
                            {
                                XXPermissions.startPermissionActivity(
                                    this@RecordPhotoActivity,
                                    permissions
                                )
                            })
                    } else {
                        ToastUtils.showShort("权限获取失败")
                    }
                }
            })

    }


    private fun requestGpsPermission(block: (() -> Unit)? = null) {

        val permissionList = mutableListOf<String>()
        permissionList.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        permissionList.add(Manifest.permission.ACCESS_FINE_LOCATION)
        XXPermissions.with(this)
            .permission(permissionList)
            .unchecked()
            .request(object : OnPermissionCallback {
                override fun onGranted(permissions: MutableList<String>, allGranted: Boolean) {
                    if (allGranted) {
                        block?.invoke()
                    }
                }

                override fun onDenied(permissions: MutableList<String>, doNotAskAgain: Boolean) {
                    if (doNotAskAgain) {
                        // 如果是被永久拒绝就跳转到应用权限系统设置页面
                        DialogXUtils.showMessageDialog(
                            "定位权限被永久拒绝了，需要您手动授予权限",
                            "是",
                            "否",
                            {
                                XXPermissions.startPermissionActivity(
                                    this@RecordPhotoActivity,
                                    permissions
                                )
                            })
                    } else {
                        ToastUtils.showShort("权限获取失败")
                    }
                }
            })


    }


    /**
     * @param imageUrl 多个地址用逗号隔开
     */
    private fun deleteImage(
        applyId: String,
        imageUrl: String,
        position: Int,
        onSuccess: (() -> Unit)? = null
    ) {

        spawnScope {
            val res = await { retrofit.getDefaultService().deleteImage(applyId, imageUrl) }
            if (res.ok()) {
                imageGridAdapter.removeAt(position)
                EventBus.getDefault().post(RefreshEvent())
                ToastUtils.showShort("删除成功")
                onSuccess?.invoke()
            } else {
                ToastUtils.showShort(res.msg)
            }
        }

    }


    //上传图片到阿里云服务器
    private fun uploadImageToAliYun(imagePath: String) {
        spawnScope(dialog = false) {
            val res = await { retrofit.getDefaultService().getAliYunAuthInfo() }

            if (res.ok()) {
                res.data?.let { auth ->
                    WaitDialog.show("开始上传")
                    YunVodHelper.uploadMedia(
                        YunVodHelper.IMAGE,
                        this,
                        imagePath,
                        auth.accessKeyId,
                        auth.accessKeySecret,
                        auth.securityToken,
                        auth.expiration,
                        vodUploadCallback
                    )


                }


            } else {
                ToastUtils.showShort(res.msg)
            }

        }

    }

    //将上传阿里服务器的图片信息更新到自己服务器
    private fun updateMediaInfo(
        applyId: String,
        typeId: String,
        mediaUrl: String,
        lng: String,
        lat: String,
        address: String
    ) {
        spawnScope(false) {
            val res = await {
                retrofit.getDefaultService().uploadMediaInfo(
                    applyId,
                    typeId,
                    mediaUrl,
                    longitude = lng,
                    latitude = lat,
                    address = address
                )
            }
            WaitDialog.dismiss()
            if (res.ok()) {
                imageGridAdapter.submitList(res.data.mediaList)
                ToastUtils.showShort("上传成功")
                EventBus.getDefault().post(RefreshEvent())
            } else {
                ToastUtils.showShort(res.msg)
            }
        }
    }

    //将上传阿里服务器的图片信息更新到自己服务器
    private suspend fun updateImageInfo(
        applyId: String,
        typeId: String,
        mediaUrl: String,
        lng: String,
        lat: String,
        address: String
    ) {

        val res = await {
            retrofit.getDefaultService().uploadMediaInfo(
                applyId,
                typeId,
                mediaUrl,
                longitude = lng,
                latitude = lat,
                address = address
            )
        }

        if (res.ok()) {
            imageGridAdapter.submitList(res.data.mediaList)
            ToastUtils.showShort("上传成功")
            EventBus.getDefault().post(RefreshEvent())
        } else {
            ToastUtils.showShort(res.msg)
            stepLog.append("阿里图片信息插入失败(${res.msg})")
        }

    }


    private fun getMeetingRecordInfo(
        applyId: String,
        typeId: String,
        longitude: Double? = null,
        latitude: Double? = null
    ) {

        spawnScope {
            val res =
                await {
                    retrofit.getDefaultService().getMeetingRecordInfo(
                        applyId,
                        typeId,
                        longitude = longitude,
                        latitude = latitude
                    )
                }
            if (res.ok()) {
                res.data?.let {

                    imageGridAdapter.setMaxPhotoSize(it.maxImageCount)
                    imageGridAdapter.submitList(it.mediaList)
                    binding.recordTips.text = it.uploadTips
                    isApplyCompleted = it.isApplyCompleted


                    if (isApplyCompleted) {
                        binding.gpsAddress.text = it.address
                    }
                    showLocationDialog(it)

                }
            } else {
                ToastUtils.showShort(res.msg)
            }
        }
    }

    private fun showLocationDialog(info: MeetingRecordInfo) {

        if (info.isShowDialog) {

            XPopup.Builder(this)
                .asCustom(
                    MessagePopup(this).setMessage(info.dialogMessageText, info.highlightText)
                        .setDismissListener {
                            if (!info.isClosedDialog) {
                                finish()
                            }
                        })
                .show()
        }
    }


    private val vodUploadCallback = object : VODUploadCallback() {


        override fun onUploadProgress(info: UploadFileInfo, uploadedSize: Long, totalSize: Long) {
            super.onUploadProgress(info, uploadedSize, totalSize)
            runOnUiThread {
                val progressValue =
                    DecimalFormat("0.0").format((uploadedSize.toDouble() / totalSize))
                val progress = progressValue.toFloat()

                WaitDialog.show("上传进度${(progress * 100).toInt()}%", progress)
            }


        }

        override fun onUploadSucceed(info: UploadFileInfo, result: VodUploadResult) {
            super.onUploadSucceed(info, result)

            runOnUiThread {
                val imageUrl = result.imageUrl ?: ""
                println("video_id:${result.videoid},url:${result.imageUrl}")
                updateMediaInfo(
                    applyId,
                    typeId,
                    imageUrl,
                    latlng.longitude.toString(),
                    latlng.latitude.toString(),
                    currentAddress
                )
            }


        }

        override fun onUploadFailed(info: UploadFileInfo, code: String?, message: String?) {
            super.onUploadFailed(info, code, message)


            runOnUiThread {
                WaitDialog.dismiss()
            }

        }


    }


    private fun getPictureUri(): Uri {
        val imageCachePath = getImageCachePath()
        val imageFile = File(imageCachePath, "IMG_${formatDate()}.jpg")
        return FileProvider.getUriForFile(this, "com.bjhanmiit.MO.FileProvider", imageFile)
            ?: Uri.EMPTY
    }

    private fun getImageCachePath(): String {
        val imageCachePath = File(cacheDir, "mo_images")
        imageCachePath.mkdirs()
        return imageCachePath.absolutePath
    }

    private fun formatDate(): String {
        val sdf = SimpleDateFormat("yyyy_MM_dd_HH_mm_ss", Locale.getDefault())
        return sdf.format(Date())
    }


    override fun onDestroy() {
        super.onDestroy()
        deleteCacheImages()
    }

    private fun deleteCacheImages() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                FileUtils.delete(File(cacheDir, "mo_images"))
            } catch (_: Exception) {
            }

        }

    }


}