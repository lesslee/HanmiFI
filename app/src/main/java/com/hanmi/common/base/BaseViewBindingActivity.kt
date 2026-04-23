package com.hanmi.common.base


import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.qmuiteam.qmui.util.QMUIStatusBarHelper


abstract class BaseViewBindingActivity : AppCompatActivity()
    , UIView, ActivityUIViewRender, UIViewListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT


        hideActionBar()
        hideNavBar()
        viewWillCreate()
        setContentView(render(savedInstanceState))
        viewDidCreate()
        setViewListener()
        viewWillUpdate()

    }

    private fun hideActionBar() {
        actionBar?.hide()
        QMUIStatusBarHelper.translucent(this)
        QMUIStatusBarHelper.setStatusBarLightMode(this)

        enableEdgeToEdge()

       /* ViewCompat.setOnApplyWindowInsetsListener(window.decorView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }*/
    }

    private fun hideNavBar(){
        WindowCompat.getInsetsController(window,window.decorView).hide(WindowInsetsCompat.Type.navigationBars())
    }






}