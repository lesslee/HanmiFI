package com.hanmi.login

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.text.SpannableStringBuilder
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.View
import android.widget.TextView
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.PopupPrivacyPolicyBinding
import com.hanmi.mos.MeiTuanWebActivity
import com.lxj.xpopup.core.CenterPopupView

class PrivacyPolicyPopup(context: Context) : CenterPopupView(context) {

    private lateinit var binding: PopupPrivacyPolicyBinding

    override fun getImplLayoutId(): Int {
        return R.layout.popup_privacy_policy
    }

    override fun onCreate() {
        super.onCreate()
        binding = PopupPrivacyPolicyBinding.bind(popupImplView)
        setSpannableContent()

        setViewListener()
    }

    private fun setSpannableContent() {

        val spanText1 = "《MO平台用户协议》"
        val spanText2 = "《隐私政策》"
        val content = "欢迎使用“MO”！我们非常重视您的用户权益和隐私保护。" +
                "在您使用我们的产品和服务之前，请充分阅读并理解${spanText1}和${spanText2}，" +
                "我们会遵循隐私政策收集、储存、使用和保护您的个人信息，在为您提供更好服务的同时保障您的合法权益。" +
                "隐私政策中包含有使用第三方服务商SDK的说明，请充分阅读后使用。"

        val spannableBuilder = SpannableStringBuilder()
        spannableBuilder.append(content)

        val span1Index = spannableBuilder.indexOf(spanText1)
        val span2Index = spannableBuilder.indexOf(spanText2)
        spannableBuilder.setSpan(object : ClickableSpan() {
            override fun onClick(widget: View) {
                val i = Intent(context, MeiTuanWebActivity::class.java)
                i.putExtra("url", "https://mo.mamiaimall.com/moinfo2.htm")
                i.putExtra("title", "用户协议")
                context.startActivity(i)
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.color = Color.parseColor("#447DFF")
                ds.isUnderlineText = false
            }
        }, span1Index, span1Index + spanText1.length, 0)

        spannableBuilder.setSpan(object : ClickableSpan() {
            override fun onClick(widget: View) {
                val i = Intent(context, MeiTuanWebActivity::class.java)
                i.putExtra("title", "隐私政策")
                i.putExtra("url", "https://mo.mamiaimall.com/moinfo.html")
                context.startActivity(i)
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.color = Color.parseColor("#447DFF")
                ds.isUnderlineText = false
            }

        }, span2Index, span2Index + spanText2.length, 0)
        binding.content.movementMethod = LinkMovementMethod.getInstance()
        binding.content.setText(spannableBuilder, TextView.BufferType.SPANNABLE)
    }


    private fun setViewListener() {

        binding.cancel.setOnClickListener {
            dismiss()
        }

        binding.ok.setOnClickListener {
            dismiss()
        }
    }
}