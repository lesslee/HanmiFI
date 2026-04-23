package com.hanmi.fis.index.record


import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.core.graphics.drawable.toBitmap
import androidx.core.graphics.toColorInt
import androidx.lifecycle.lifecycleScope
import coil.load
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.ActivityMeetingSignInBinding
import com.blankj.utilcode.util.ImageUtils
import com.blankj.utilcode.util.ToastUtils
import com.hanmi.common.base.BaseViewBindingActivity
import com.hanmi.common.net.await
import com.hanmi.common.net.retrofit
import com.hanmi.common.net.spawnScope
import com.hanmi.fis.index.record.entity.SignInInfo
import com.hjq.permissions.Permission
import com.hjq.permissions.XXPermissions
import com.qmuiteam.qmui.kotlin.onClick
import com.qmuiteam.qmui.util.QMUIDisplayHelper.dpToPx
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class MeetingSignInActivity : BaseViewBindingActivity() {

    private lateinit var binding: ActivityMeetingSignInBinding

    private var qrcodeBmp: Bitmap? = null

    private var applyId = ""


    override fun render(savedInstanceState: Bundle?): View {
        binding = ActivityMeetingSignInBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun viewDidCreate() {
        super.viewDidCreate()

        applyId = intent.getStringExtra("apply_id") ?: ""
        getSignInInfo(applyId)


    }

    override fun setViewListener() {
        super.setViewListener()
        binding.navBack.onClick {
            finish()
        }

        binding.signInList.onClick {
            //查看签到人员
            val intent = Intent(this, MeetingSignInListActivity::class.java)
            intent.putExtra("apply_id", applyId)
            startActivity(intent)
        }

        binding.applyQrCodeBtn.onClick {
            //保存二维码
            applySignInInfo(applyId = applyId)
        }

        binding.saveQrCodeBtn.onClick {
            //保存二维码
            qrcodeBmp?.let {
                requestPermission {
                    ToastUtils.showShort("正在保存...")
                    saveImage()
                }
            }
        }
    }


    private fun saveImage() {
        try {

            binding.root.setLayerType(View.LAYER_TYPE_SOFTWARE, null)
            val bitmap = convertToBitmap(binding.contentView)
            binding.root.setLayerType(View.LAYER_TYPE_NONE, null)
            saveBitmapToGallery(bitmap)
        } catch (e: Exception) {
            e.printStackTrace()
            qrcodeBmp?.let { saveBitmapToGallery(it) }

        }
    }

    private fun convertToBitmap(view: View): Bitmap {
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)
        val imageBmp = BitmapFactory.decodeResource(resources, R.drawable.signin_bg)
        canvas.drawBitmap(imageBmp, 0f, 0f, null)
        view.draw(canvas)
        return bitmap
    }


    private fun getSignInInfo(applyId: String) {
        spawnScope {
            val res = await { retrofit.getDefaultService().getSignInInfo(applyId) }
            if (res.ok()) {
                setData(res.data)
            } else {
                ToastUtils.showShort(res.msg)
            }
        }
    }

    private fun applySignInInfo(applyId: String) {
        spawnScope {
            val res = await { retrofit.getDefaultService().applySignInInfo(applyId) }
            if (res.ok()) {
                setData(res.data)
            } else {
                ToastUtils.showShort(res.msg)
            }
        }
    }

    private fun setData(data: SignInInfo?) {
        data?.let {
            binding.qrCodeText.text=it.applyTitle
            binding.meetingTitle.text = "会议主题：${it.title}"
            binding.applyTime.text = "会议时间：${it.applyTime}"
            binding.applyAddress.text = "会议地址：${it.applyAddress}"
            if(data.bigQrcodeUrl2==""){

                binding.tipText1.visibility=View.INVISIBLE
                binding.tipText.text=it.dayTitle
                binding.tipText.setTextColor("#FF7200".toColorInt())

                binding.qrCode.visibility=View.INVISIBLE
                binding.overlayLayout.visibility=View.VISIBLE

                val gradient = GradientDrawable(
                    GradientDrawable.Orientation.LEFT_RIGHT,
                    intArrayOf("#5185FF".toColorInt(), "#5A94FA".toColorInt())
                )
                gradient.setCornerRadius(dpToPx(22).toFloat())
                binding.applyQrCodeBtn.background=gradient


                val gradient2 = GradientDrawable(
                    GradientDrawable.Orientation.LEFT_RIGHT,
                    intArrayOf("#C2C2C2".toColorInt(), "#C2C2C2".toColorInt())
                )
                gradient2.setCornerRadius(dpToPx(22).toFloat())
                binding.saveQrCodeBtn.background=gradient2;
                binding.saveQrCodeBtn.isEnabled=false
            }else{
                binding.tipText.text="请让参会人员用微信扫描二维码"
                binding.tipText.setTextColor("#333333".toColorInt())

                binding.tipText1.visibility=View.VISIBLE
                binding.tipText1.text=it.dayTitle

                binding.qrCode.visibility=View.VISIBLE
                binding.overlayLayout.visibility=View.INVISIBLE

                val gradient = GradientDrawable(
                    GradientDrawable.Orientation.LEFT_RIGHT,
                    intArrayOf("#5185FF".toColorInt(), "#5A94FA".toColorInt())
                )

                gradient.setCornerRadius(dpToPx(22).toFloat())

                binding.saveQrCodeBtn.background=gradient;
                binding.saveQrCodeBtn.isEnabled=true

                binding.qrCode.load(it.smallQrcodeUrl) {
                    allowHardware(false)
                    target { drawable ->
                        qrcodeBmp = drawable.toBitmap()
                        binding.qrCode.setImageDrawable(drawable)
                    }
                }
            }
        }
    }


    private fun saveBitmapToGallery(bitmap: Bitmap) {
        lifecycleScope.launch {
            try {
                val file = withContext(Dispatchers.IO) {
                    ImageUtils.save2Album(bitmap, Bitmap.CompressFormat.PNG)
                }
                if (file == null) {
                    ToastUtils.showShort("保存失败！")
                } else {
                    ToastUtils.showShort("保存成功！")
                }
            } catch (e: Exception) {
                e.printStackTrace()
                ToastUtils.showShort("保存失败")
            }
        }


    }


    private fun requestPermission(block: (() -> Unit)? = null) {

        if (Build.VERSION.SDK_INT > 28) {
            block?.invoke()
            return
        }

        XXPermissions.with(this)
            .unchecked()
            .permission(Permission.WRITE_EXTERNAL_STORAGE)
            .request { permissions, allGranted ->
                if (allGranted) {
                    block?.invoke()
                } else {
                    ToastUtils.showShort("您拒绝了存储权限,")
                }

            }
    }
}