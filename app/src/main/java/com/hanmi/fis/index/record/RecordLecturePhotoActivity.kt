package com.hanmi.fis.index.record


import android.Manifest
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.core.view.isGone
import androidx.recyclerview.widget.LinearLayoutManager
import com.baidu.location.BDLocation
import com.baidu.location.LocationClient
import com.baidu.mapapi.model.LatLng
import com.baidu.mapapi.search.core.PoiInfo
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.ActivityRecordLecturePhotoBinding
import com.blankj.utilcode.util.FileUtils
import com.blankj.utilcode.util.SizeUtils
import com.blankj.utilcode.util.TimeUtils
import com.blankj.utilcode.util.ToastUtils
import com.hanmi.common.base.BaseViewBindingActivity
import com.hanmi.common.extend.getParcelableData
import com.hanmi.common.extend.getStringExtraValue
import com.hanmi.common.extend.smoothScrollTo
import com.hanmi.common.net.await
import com.hanmi.common.net.retrofit
import com.hanmi.common.net.spawnScope
import com.hanmi.common.utils.BaiduLocationHelper
import com.hanmi.common.utils.DialogXUtils
import com.hanmi.common.utils.ImageHelper
import com.hanmi.common.utils.LocalStorage
import com.hanmi.common.utils.Offset
import com.hanmi.common.utils.StartActivityLauncher
import com.hanmi.common.utils.log.CaughtExceptionHelper
import com.hanmi.common.widgets.MessagePopup
import com.hanmi.fis.index.record.adapter.LecturePhotoListAdapter
import com.hanmi.fis.index.record.entity.RecordMediaInfo
import com.hanmi.fis.index.record.event.RefreshEvent
import com.hanmi.fis.index.view.PreviewPhotoPopup
import com.hanmi.fis.utils.YunVodHelper
import com.hanmi.login.entity.UserInfo
import com.hjq.bar.OnTitleBarListener
import com.hjq.bar.TitleBar
import com.hjq.permissions.OnPermissionCallback
import com.hjq.permissions.XXPermissions
import com.kongzue.dialogx.dialogs.WaitDialog
import com.lxj.xpopup.XPopup
import com.qmuiteam.qmui.kotlin.onClick
import com.rubensousa.decorator.LinearDividerDecoration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class RecordLecturePhotoActivity : BaseViewBindingActivity() {

    private lateinit var binding: ActivityRecordLecturePhotoBinding
    private val photoListAdapter by lazy { LecturePhotoListAdapter() }


    private var isApplyCompleted = true//会议进行中还是已完成，默认已完成

    private lateinit var pictureLauncher: ActivityResultLauncher<Uri>
    private lateinit var albumLauncher: ActivityResultLauncher<PickVisualMediaRequest>
    private val activityLauncher =
        StartActivityLauncher(this, ActivityResultContracts.StartActivityForResult())

    private var imageUri: Uri = Uri.EMPTY

    private var applyId = ""
    private var typeId = ""
    private var lecturerId = ""
    private var maxPhotoSize = 3
    private var latlng = LatLng(0.0, 0.0)//当前位置经纬度
    private var currentAddress = ""//当前地址
    private var needGps = false//是否需要请求gps


    override fun render(savedInstanceState: Bundle?): View {
        binding = ActivityRecordLecturePhotoBinding.inflate(layoutInflater)
        return binding.root
    }


    override fun viewDidCreate() {
        super.viewDidCreate()
        needGps = intent.getBooleanExtra("need_gps", false)
        LocationClient.setAgreePrivacy(LocalStorage.getBoolean("agree_privacy", true))
        initRecyclerView()
        setTitle()


        needGpsBy(needGps)



        // TODO
        LocalStorage.get<UserInfo>("user_info")?.let {
            //郑华倩  相册上传照片
            if ("274" == it.userId || "47" == it.userId || "50" == it.userId || "388" == it.userId) {
                binding.titleBar.rightView.text = "相册"
            }
        }
        if ("samsung"==Build.BRAND){
            binding.titleBar.rightView.text = "相册"
        }





        pictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) {
            stepLog.append("-2,")
            if (it) {
                uploadImage(imageUri)
                stepLog.append("-1,")
            }
        }

        albumLauncher = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) {
            it?.let {photo->
                stepLog.append("相册:${photo},")
                uploadImage(photo)
            }
        }


    }


    private fun needGpsBy(need: Boolean) {
        binding.nowLocationView.isGone = !needGps
        if (need) {
            checkGpsIsOpen {
                requestGpsPermission {
                    getBaiduLocation(this)
                }
            }
        }


    }


    override fun viewWillUpdate() {
        super.viewWillUpdate()
        applyId = intent.getStringExtraValue("apply_id")
        typeId = intent.getStringExtraValue("type_id")
        lecturerId = intent.getStringExtra("lecture_id") ?: ""
        getMeetingRecordInfo(applyId, typeId, lecturerId)
    }

    private fun initRecyclerView() {
        binding.recyclerView.apply {
            val lm = LinearLayoutManager(this@RecordLecturePhotoActivity)
            layoutManager = lm
            adapter = photoListAdapter
            addItemDecoration(
                LinearDividerDecoration.create(
                    Color.TRANSPARENT,
                    SizeUtils.dp2px(16f)
                )
            )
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

                if (photoListAdapter.itemCount >= maxPhotoSize) {
                    XPopup.Builder(this@RecordLecturePhotoActivity)
                        .asCustom(MessagePopup(this@RecordLecturePhotoActivity).setMessage("最多上传${maxPhotoSize}张照片"))
                        .show()
                    return
                }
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
        photoListAdapter.addOnItemChildClickListener(R.id.delete) { _, _, position ->
            val item = photoListAdapter.getItem(position) ?: return@addOnItemChildClickListener
            if (isApplyCompleted) return@addOnItemChildClickListener

            DialogXUtils.showMessageDialog(
                "确认要删除照片吗?",
                cancelText = "取消",
                confirmAction = {
                    deleteImage(applyId, item.mediaPath, position)
                })
        }
        photoListAdapter.addOnItemChildClickListener(R.id.image) { _, _, position ->
            val item = photoListAdapter.getItem(position) ?: return@addOnItemChildClickListener

            val list = mutableListOf<RecordMediaInfo>()
            list.addAll(photoListAdapter.items)
            XPopup.Builder(this).hasStatusBar(false).hasNavigationBar(false)
                .asCustom(PreviewPhotoPopup(this, item).isDeletePhoto(false)).show()


        }

        binding.nowLocationView.onClick {
            if (isApplyCompleted) return@onClick
            val i = Intent(this, MapActivity::class.java)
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

        binding.imageCapture.onClick {
            if (isApplyCompleted) return@onClick

            if (photoListAdapter.itemCount >= maxPhotoSize) {
                XPopup.Builder(this)
                    .asCustom(MessagePopup(this).setMessage("最多上传${maxPhotoSize}张照片")).show()
                return@onClick
            }

            requestCameraPermission {
                // uploadImage()
                stepLog.append("-6,")
                imageUri = getPictureUri()
                stepLog.append("-5,")
                pictureLauncher.launch(imageUri)
                stepLog.append("-4,")
            }
        }

        binding.backBtn.onClick {

            finish()

//            val uri =getAlbumUri()?:return@onClick
//            tempLauncher.launch(uri){
//                ToastUtils.showLong(it.toString())
//                binding.test.setImageURI(uri)
//                //android9以下更新相册
//                MediaScannerConnection.scanFile(this, arrayOf(uri.toString()),
//                    arrayOf("image/*"), ImageScanner())
//            }

        }


    }

    private val stepLog = StringBuffer()
    private fun uploadImage(imageUri: Uri) {
        spawnScope(onError = {
            CaughtExceptionHelper.trace(
                IllegalArgumentException("会议照片步骤:$stepLog"),
                this,
                "uploadImage($imageUri)"
            )
        }) {
            stepLog.append("0,")
            if (imageUri.toString().isEmpty()) {
                ToastUtils.showLong("照片无效,请重新拍摄")
                return@spawnScope
            }

            stepLog.append("1,")
            if (needGps) {
                val result = BaiduLocationHelper.isValid(latlng)
                stepLog.append("2,")
                if (!result) {
                    DialogXUtils.showMessageDialog("未获取到定位，是否重新定位？", "确定", "取消", {
                        checkGpsIsOpen {
                            requestGpsPermission {
                                getBaiduLocation(this)
                                stepLog.append("3,")
                            }
                        }

                    }, { finish() })
                    stepLog.append("4,")
                    return@spawnScope
                }
            }

            stepLog.append("5,")
            /*  val imageUri = cameraLauncher.awaitLaunch(getPictureUri())
              stepLog.append("6,")
              if (imageUri.toString().isEmpty()) {
                  stepLog.append("7,")
                  ToastUtils.showLong("拍照取消")
                  return@spawnScope
              }*/


            stepLog.append("8,")
            val compressedImage = ImageHelper.awaitCompressImage(this, imageUri)
            stepLog.append("9,")

            val offset = Offset(
                SizeUtils.dp2px(16F).toFloat(),
                SizeUtils.dp2px(16F).toFloat()
            )
            stepLog.append("10,")
            val waterImagePath =
                File(getImageCachePath(), "IMG_${formatDate()}.jpg").absolutePath
            stepLog.append("11,")
            val watermark = TimeUtils.getNowString()
            stepLog.append("12,")


            val watermarkImage =
                ImageHelper.addWatermark(this, compressedImage, watermark, offset, waterImagePath)
            stepLog.append("13,")


            val authInfo = retrofit.getDefaultService().getAliYunAuthInfo()
            stepLog.append("14,")
            if (authInfo.isNotOk) {
                ToastUtils.showLong("图片服务身份认证失败，请重试")
                stepLog.append("15,")
                return@spawnScope
            }



            stepLog.append("16,")
            val vodResult = YunVodHelper.awaitUploadMedia(
                this@RecordLecturePhotoActivity,
                YunVodHelper.IMAGE,
                watermarkImage,
                authInfo.data,
                onProgress = {
                    WaitDialog.show(this, "上传进度${(it * 100).toInt()}%", it)
                })
            stepLog.append("17,")
            WaitDialog.show(this, "Loading...")


            if (vodResult.imageUrl.isNullOrEmpty()) {
                ToastUtils.showLong("图片上传失败，请重试")
                stepLog.append("18,")
                return@spawnScope
            }

            stepLog.append("19,")
            updateImageInfo(applyId, typeId, vodResult.imageUrl)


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
                                    this@RecordLecturePhotoActivity,
                                    permissions
                                )
                            })
                    } else {
                        ToastUtils.showShort("权限获取失败")
                    }
                }
            })


    }

    private fun getBaiduLocation(context: Context) {
        spawnScope {
            val loc = BaiduLocationHelper.awaitBaiduLocation(context)
            //设置待上传的定位参数、显示定位信息
            setCurrentLocationAddress(loc)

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

    /*  class ImageScanner : MediaScannerConnection.OnScanCompletedListener {
          override fun onScanCompleted(path: String?, uri: Uri?) {
              println("扫描：$path,$uri")
          }

      }*/

    private val tempLauncher = StartActivityLauncher(this, ActivityResultContracts.GetContent())

//    private fun getAlbumUri(): Uri? {
//        val filename = "IMG_${System.currentTimeMillis()}.png"
//        val mimetype = "image/*"
//        val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
//            val values = contentValuesOf(
//                Pair(MediaStore.MediaColumns.DISPLAY_NAME, filename),
//                Pair(MediaStore.MediaColumns.MIME_TYPE, mimetype),
//                Pair(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_DCIM}/MO")
//            )
//            contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
//        } else {
//            val picturePath =
//                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM)
//            val filePath = File(picturePath, "MO")
//            filePath.mkdirs()
//            val file = File(filePath, filename)
//            FileProvider.getUriForFile(this, "${BuildConfig.APPLICATION_ID}.FileProvider", file)
//        }
//        return uri
//    }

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


    /**
     * @param imageUrl 多个地址用逗号隔开
     */
    private fun deleteImage(applyId: String, imageUrl: String, position: Int) {

        spawnScope {
            val res = await { retrofit.getDefaultService().deleteImage(applyId, imageUrl) }
            if (res.ok()) {
                photoListAdapter.removeAt(position)
                EventBus.getDefault().post(RefreshEvent())
                ToastUtils.showShort("删除成功")
            } else {
                ToastUtils.showShort(res.msg)
            }
        }

    }


    //将上传阿里服务器的图片信息更新到自己服务器
    private suspend fun updateImageInfo(applyId: String, typeId: String, mediaUrl: String) {
        stepLog.append("20,")
        val res = await {
            retrofit.getDefaultService()
                .uploadMediaInfo(
                    applyId = applyId,
                    typeId = typeId,
                    latitude = latlng.latitude.toString(),
                    longitude = latlng.longitude.toString(),
                    address = currentAddress,
                    mediaUrl = mediaUrl,
                    lecturerId = lecturerId
                )
        }

        stepLog.append("21,")
        if (res.ok()) {
            photoListAdapter.submitList(res.data.mediaList)
            ToastUtils.showShort("上传成功")
            EventBus.getDefault().post(RefreshEvent())
            binding.recyclerView.smoothScrollTo(0)
            stepLog.append("22")

        } else {
            ToastUtils.showShort(res.msg)
            stepLog.append("23")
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
                    maxPhotoSize = it.maxImageCount
                    photoListAdapter.submitList(it.mediaList)
                    binding.recordTips.apply {
                        text = it.uploadTips
                        isGone = it.uploadTips.isNullOrEmpty()
                    }
                    isApplyCompleted = it.isApplyCompleted

                    if (isApplyCompleted) {
                        binding.gpsAddress.text = it.address
                    }


                }
            } else {
                ToastUtils.showShort(res.msg)
            }
        }
    }


    private fun requestCameraPermission(block: () -> Unit) {

        val permissionList = mutableListOf<String>()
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
                                    this@RecordLecturePhotoActivity,
                                    permissions
                                )
                            })
                    } else {
                        ToastUtils.showShort("相机权限获取失败")
                    }
                }
            })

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
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


}