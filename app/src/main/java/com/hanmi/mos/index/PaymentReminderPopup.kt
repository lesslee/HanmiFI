package com.hanmi.mos.index


import android.content.Context
import android.widget.ImageView
import coil.load
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.PopupPaymentReminderBinding
import com.blankj.utilcode.util.SizeUtils
import com.hanmi.common.widgets.EdgeToEdgeUtils
import com.lxj.xpopup.core.CenterPopupView
import com.qmuiteam.qmui.kotlin.onClick


class PaymentReminderPopup(context: Context) :CenterPopupView(context) {


     var imgUrl=""
     var imgWidth = 0;
     var imgHeight = 0;
    private lateinit var binding:PopupPaymentReminderBinding
    private  var onGotoViewListener:(()->Unit)?=null
    override fun getImplLayoutId(): Int {
        return R.layout.popup_payment_reminder
    }

    override fun onCreate() {
        super.onCreate()
        EdgeToEdgeUtils.applyEdgeToEdge(hostWindow, true)
        binding = PopupPaymentReminderBinding.bind(popupImplView)

        val imageView: ImageView = binding.popImageView
        val layoutParams = imageView.layoutParams
        layoutParams.width = SizeUtils.dp2px(imgWidth.toFloat())  // 设置宽度为100dp，注意这里已经是像素值，不是dp值，如果需要dp转px可以使用资源转换方法
        layoutParams.height = SizeUtils.dp2px(imgHeight.toFloat())
        imageView.layoutParams = layoutParams

        imageView.load(imgUrl)

        binding.popImageView.onClick {
            onGotoViewListener?.invoke()
        };

//        binding.clickViewBtn.onClick {
//            onGotoViewListener?.invoke()
//        }
        binding.closeBtn.onClick {
            dismiss()
        }

    }

    fun onGotoViewClickListener(block:()->Unit):PaymentReminderPopup{
        onGotoViewListener=block
        return this
    }


}