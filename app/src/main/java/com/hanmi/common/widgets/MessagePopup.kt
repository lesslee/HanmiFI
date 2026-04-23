package com.hanmi.common.widgets

import android.content.Context
import android.graphics.Color
import android.os.CountDownTimer
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import androidx.core.text.set
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.PopupMessageDialogBinding
import com.lxj.xpopup.core.CenterPopupView
import com.qmuiteam.qmui.kotlin.onClick
import java.util.Date
import java.util.regex.Pattern

class MessagePopup(context: Context):CenterPopupView(context) {

    private lateinit var binding:PopupMessageDialogBinding


    private var messageText=""
    private var highlightColor="#3F79FF"
    private var span:SpannableString?=null

    private var countdownTime=0L
    private  var timer:CountDownTimer?=null

    private var dismissListener:(()->Unit)?=null
    private var confirmListener:(()->Unit)?=null


    override fun getImplLayoutId(): Int {
        return R.layout.popup_message_dialog
    }

    override fun onCreate() {
        super.onCreate()
        EdgeToEdgeUtils.applyEdgeToEdge(hostWindow,true)
        binding=PopupMessageDialogBinding.bind(popupImplView)


        span?.let {
        binding.message.text=it
        }


        val intervalTime=countdownTime-Date().time
        if (intervalTime>0){
             timer=object :CountDownTimer(intervalTime,1000L){
                override fun onTick(millisUntilFinished: Long) {
                   val hour= millisUntilFinished%(1000*60*60*24)/(1000*60*60)
                   val min= millisUntilFinished%(1000*60*60)/(1000*60)
                   val sec= millisUntilFinished%(1000*60)/1000
                    val timeText="${String.format("%02d",hour)}:${String.format("%02d",min)}:${String.format("%02d",sec)}"
                    val text=messageText+timeText
                  val span=  SpannableString(text)

                    val colorSpan=   ForegroundColorSpan(Color.parseColor(highlightColor))
                    span[text.length-timeText.length, text.length] = colorSpan
                    binding.message.text=span

                }

                override fun onFinish() {

                    dismiss()
                }

            }
            timer?.start()

        }

        binding.okBtn.onClick {
            dismiss()
            confirmListener?.invoke()
        }



    }

    override fun dismiss() {
        super.dismiss()
        dismissListener?.invoke()
        timer?.cancel()
        timer=null


    }

    fun setMessage(text:String,highlightText:String?=null,highlightColor:String="#3F79FF"):MessagePopup{

         span = SpannableString(text)
        highlightText?.let {
         val colorSpan=   ForegroundColorSpan(Color.parseColor(highlightColor))
            val pattern = Pattern.compile(it)
            val matcher = pattern.matcher(text)
            while (matcher.find()){

            span!!.setSpan(colorSpan,matcher.start(),matcher.end(),Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
        return this
    }

     fun setDismissListener(block:()->Unit):MessagePopup{
         dismissListener=block
        return this
    }

    fun setConfirmListener(block:()->Unit):MessagePopup{
        confirmListener=block
        return this
    }


    fun setCountdownMessage(text:String,countdownTime:Long,highlightColor:String="#3F79FF"):MessagePopup{
        this.countdownTime=countdownTime
        this.messageText=text
        this.highlightColor=highlightColor
        return  this
    }
}