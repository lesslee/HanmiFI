package com.hanmi.mos.index

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.appcompat.widget.LinearLayoutCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bjhanmiit.MO.databinding.ActivityAnnouncementBinding
import com.hanmi.common.base.BaseViewBindingActivity
import com.hanmi.common.utils.StatusBarUtils
import com.hjq.bar.OnTitleBarListener
import com.hjq.bar.TitleBar

class AnnouncementActivity : BaseViewBindingActivity() {
    private lateinit var binding:ActivityAnnouncementBinding
    override fun render(savedInstanceState: Bundle?): View {
        binding=ActivityAnnouncementBinding.inflate(layoutInflater)
       return binding.root
    }

    override fun viewDidCreate() {
        super.viewDidCreate()

        val statusBarHeight= StatusBarUtils.getStatusBarHeight(this.baseContext)
        val param=binding.titleBar.layoutParams as LinearLayoutCompat.LayoutParams
        param.topMargin=statusBarHeight
        binding.titleBar.layoutParams=param

       val url= intent.getStringExtra("url")?:""

        binding.webView.loadUrl(url)

        window.statusBarColor= Color.WHITE
        //window.navigationBarColor=Color.TRANSPARENT
        ViewCompat.setOnApplyWindowInsetsListener(binding.root){v,insets->

            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            val keyboardBottom=insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
            val keyboardVisible =insets.isVisible(WindowInsetsCompat.Type.ime())
            insets
        }




    }

    override fun setViewListener() {
        binding.titleBar.setOnTitleBarListener(object :OnTitleBarListener{
            override fun onLeftClick(titleBar: TitleBar?) {
                finish()
            }
        })
    }

}