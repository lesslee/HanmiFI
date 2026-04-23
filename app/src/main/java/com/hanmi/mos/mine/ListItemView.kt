package com.hanmi.mos.mine

import android.content.Context
import android.util.AttributeSet
import android.view.Gravity
import android.view.LayoutInflater
import android.widget.FrameLayout
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.ViewListItemBinding

class ListItemView : FrameLayout {

    private var title = ""
    private var iconRes = 0
    private var isDot = false

    private var binding: ViewListItemBinding =
        ViewListItemBinding.inflate(LayoutInflater.from(context), this, false)

    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {

        val ta = context.obtainStyledAttributes(attrs, R.styleable.ListItemView)
        title = ta.getString(R.styleable.ListItemView_hm_title) ?: ""
        iconRes = ta.getResourceId(R.styleable.ListItemView_hm_icon_src, 0)
        isDot = ta.getBoolean(R.styleable.ListItemView_hm_dot, false)


        setData()


        ta.recycle()
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    )


    init {

        val lp=LayoutParams(LayoutParams.MATCH_PARENT,LayoutParams.WRAP_CONTENT)
        lp.gravity=Gravity.CENTER
        addView(binding.root,lp)



    }


    private fun setData(){
        binding.title.text = title

        binding.icon.setImageResource(iconRes)
        if (isDot) {
            binding.dotView.visibility = VISIBLE
        } else {
            binding.dotView.visibility = GONE
        }
    }


    fun getIconView() = binding.icon
    fun getTitleView() = binding.title
    fun getDotView() = binding.dotView

}