package com.hanmi.jointcall

import android.Manifest
import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.GridLayoutManager
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.ActivityJointCallPhotoBinding
import com.blankj.utilcode.util.SizeUtils
import com.blankj.utilcode.util.TimeUtils
import com.blankj.utilcode.util.ToastUtils
import com.hanmi.common.base.BaseViewBindingActivity
import com.hanmi.common.net.spawnScope
import com.hanmi.common.utils.DialogXUtils
import com.hanmi.common.utils.ImageHelper
import com.hanmi.common.utils.Offset
import com.hanmi.common.utils.SimpleActivityResultContracts
import com.hanmi.common.utils.StartActivityLauncher
import com.hanmi.fis.index.record.adapter.PhotoAdapter
import com.hanmi.fis.index.record.entity.RecordMediaInfo
import com.hanmi.fis.index.view.ImageGridDivider
import com.hanmi.fis.index.view.PreviewPhotoPopup
import com.hjq.bar.OnTitleBarListener
import com.hjq.bar.TitleBar
import com.hjq.permissions.OnPermissionCallback
import com.hjq.permissions.XXPermissions
import com.lxj.xpopup.XPopup
import java.io.File

@Deprecated("删除")
class JointCallPhotoActivity : BaseViewBindingActivity() {
    private lateinit var binding: ActivityJointCallPhotoBinding
    private val imageGridAdapter by lazy { PhotoAdapter(Int.MAX_VALUE) }

    private val imageLauncher =
        StartActivityLauncher(this, SimpleActivityResultContracts.TakePicture())


    override fun render(savedInstanceState: Bundle?): View {
        binding = ActivityJointCallPhotoBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun viewDidCreate() {
        super.viewDidCreate()
        recyclerViewAndAdapterSetting()



    }

    private fun recyclerViewAndAdapterSetting() {
        binding.recyclerView.apply {
            val lm = GridLayoutManager(this@JointCallPhotoActivity, 3)
            layoutManager = lm
            adapter = imageGridAdapter
            addItemDecoration(ImageGridDivider(SizeUtils.dp2px(12f)))
        }

        imageGridAdapter.isStateViewEnable = true
        imageGridAdapter.setStateViewLayout(this, R.layout.list_empty_content)

    }

    override fun setViewListener() {
        super.setViewListener()
        binding.titleBar.setOnTitleBarListener(object : OnTitleBarListener {
            override fun onLeftClick(titleBar: TitleBar?) {
                finish()

            }
        })

        imageGridAdapter.addOnItemChildClickListener(R.id.delete_photo) { _, _, position ->

            val item = imageGridAdapter.getItem(position) ?: return@addOnItemChildClickListener
            DialogXUtils.showMessageDialog(
                "确认要删除照片吗?",
                cancelText = "取消",
                confirmAction = {
                   // deleteImage(applyId, item.mediaPath, position)
                })
        }
        imageGridAdapter.addOnItemChildClickListener(R.id.image) { _, _, position ->
            val item = imageGridAdapter.getItem(position) ?: return@addOnItemChildClickListener


            if ("ADD_BUTTON" == item.mediaId) {
                //添加照片
                requestPermissions {
                    uploadImage()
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
                           /* deleteImage(applyId, image.mediaPath, index) {
                                pop.deleteSuccess(index)
                            }*/

                        }).show()
            }
        }
    }



    private fun uploadImage(){
        spawnScope {

            val imageUri = imageLauncher.awaitLaunch(ImageHelper.getImageUri(this))
            if (imageUri.toString().isEmpty()) {
                ToastUtils.showLong("拍摄的照片不可用，请重新拍摄")
                return@spawnScope
            }

            val compressedImage = ImageHelper.awaitCompressImage(this@JointCallPhotoActivity, imageUri)
            val offset = Offset(
                SizeUtils.dp2px(16F).toFloat(),
                SizeUtils.dp2px(16F).toFloat()
            )

            val waterImagePath =
                File(ImageHelper.getImageCachePath(this), "IMG_${ImageHelper.formatDate()}.jpg").absolutePath
            val watermark = TimeUtils.getNowString()


            val watermarkImage =
                ImageHelper.addWatermark(this, compressedImage, watermark, offset, waterImagePath)

          /*  val authInfo = retrofit.getDefaultService().getAliYunAuthInfo()
            if (authInfo.isNotOk) {
                ToastUtils.showLong("图片服务身份认证失败，请重试")
                return@spawnScope
            }
            val vodResult = YunVodHelper.awaitUploadMedia(
                this,
                YunVodHelper.IMAGE,
                watermarkImage,
                authInfo.data,
                onProgress = {
                    WaitDialog.show(this, "上传进度${(it * 100).toInt()}%", it)
                })
            WaitDialog.show(this, "Loading...")


            if (vodResult.imageUrl.isNullOrEmpty()) {
                ToastUtils.showLong("图片上传失败，请重试")
                return@spawnScope
            }*/

            imageGridAdapter.add(RecordMediaInfo("${System.currentTimeMillis()}",watermarkImage))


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
                                    this@JointCallPhotoActivity,
                                    permissions
                                )
                            })
                    } else {
                        ToastUtils.showShort("权限获取失败")
                    }
                }
            })

    }



}