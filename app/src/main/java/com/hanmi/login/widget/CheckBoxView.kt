package com.hanmi.login.widget

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.Gravity
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.LinearLayoutCompat
import com.blankj.utilcode.util.SizeUtils
import com.bjhanmiit.MO.R

class CheckBoxView: LinearLayoutCompat {

    private var checkedState=false
    private var onCheckedChangeListener:((checked:Boolean)->Unit)?=null

    private  var imageView:ImageView
    private var textView:TextView


    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    )


    init {
        orientation= HORIZONTAL
        gravity=Gravity.CENTER_VERTICAL

         imageView=ImageView(context)
        imageView.setImageResource(R.drawable.check_bg_normal)

         textView=TextView(context)
        textView.apply {
            textSize=12f
            setTextColor(Color.parseColor("#3d3d3d"))
        }

        val textLayoutParams=LayoutParams(LayoutParams.WRAP_CONTENT,LayoutParams.WRAP_CONTENT)
        textLayoutParams.marginStart=SizeUtils.dp2px(8f)

        addView(imageView)
        addView(textView,textLayoutParams)

        this.setOnClickListener {
            checkedState=!checkedState
            setImageByCheckedState()
            onCheckedChangeListener?.invoke(checkedState)
        }
    }

    fun setOnCheckedChangeListener(block:(checked:Boolean)->Unit){
        onCheckedChangeListener=block
    }

    fun setText(text:String){
        textView.text=text
    }

    fun getCheckedState()=checkedState

    fun setChecked(checked:Boolean){
        if (!checkedState){
            this.performClick()
        }
    }


    private fun setImageByCheckedState(){
        if (checkedState){
            imageView.setImageResource(R.drawable.check_bg_selected)
        }else{
            imageView.setImageResource(R.drawable.check_bg_normal)
        }
    }


}