package com.hanmi.login


import android.os.Bundle
import android.view.View
import com.bjhanmiit.MO.databinding.ActivityAuthenticationBinding
import com.blankj.utilcode.util.AppUtils
import com.hanmi.common.base.BaseViewBindingActivity
import com.hanmi.common.utils.DialogXUtils
import com.hanmi.common.utils.LocalStorage


class AuthenticationActivity : BaseViewBindingActivity() {
    private lateinit var binding: ActivityAuthenticationBinding


    override fun render(savedInstanceState: Bundle?): View {
        binding = ActivityAuthenticationBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun viewDidCreate() {
        super.viewDidCreate()

        DialogXUtils.showMessageDialog("登录认证过期,请重新登录", confirmAction = {
            LocalStorage.mmkv().clearAll()
            finish()
            AppUtils.relaunchApp()
        })


    }
}