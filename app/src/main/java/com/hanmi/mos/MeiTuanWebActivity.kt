package com.hanmi.mos

import android.os.Bundle
import android.view.View
import androidx.appcompat.widget.LinearLayoutCompat
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.ActivityMeiTuanWebBinding
import com.hanmi.common.base.BaseViewBindingActivity
import com.hanmi.common.utils.StatusBarUtils
import com.hjq.bar.OnTitleBarListener
import com.hjq.bar.TitleBar

class MeiTuanWebActivity : BaseViewBindingActivity() {
    private lateinit var binding:ActivityMeiTuanWebBinding

    private lateinit var fragment: MeiTuanWebFragment


    override fun render(savedInstanceState: Bundle?): View {
        binding=ActivityMeiTuanWebBinding.inflate(layoutInflater)
       return binding.root
    }

    override fun viewDidCreate() {
        super.viewDidCreate()

        val statusBarHeight= StatusBarUtils.getStatusBarHeight(this.baseContext)
        val param=binding.titleBar.layoutParams as LinearLayoutCompat.LayoutParams
        param.topMargin=statusBarHeight
        binding.titleBar.layoutParams=param

         fragment=MeiTuanWebFragment.newInstance(intent.getStringExtra("productType"),intent.getStringExtra("applyCode"),intent.getStringExtra("url"))
        supportFragmentManager.beginTransaction().add(R.id.fragment_container,fragment).commitAllowingStateLoss()

        val title=intent.getStringExtra("title")?:""
        if (title.isNotEmpty()){
            binding.titleBar.title=title
        }

    }

    override fun setViewListener() {
        super.setViewListener()
        binding.titleBar.setOnTitleBarListener(object :OnTitleBarListener{
            override fun onLeftClick(titleBar: TitleBar?) {
                if (fragment.canGoBack()){
                    fragment.goBack()
                }else{
                    finish()
                }
            }

            override fun onRightClick(titleBar: TitleBar?) {
                super.onRightClick(titleBar)
                finish()
            }
        })
    }
}