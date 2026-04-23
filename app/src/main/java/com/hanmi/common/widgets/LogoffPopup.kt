package com.hanmi.common.widgets

import android.content.Context
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.PopupLogOffBinding
import com.blankj.utilcode.util.AppUtils
import com.blankj.utilcode.util.ToastUtils
import com.hanmi.common.net.await
import com.hanmi.common.net.spawnScope
import com.hanmi.common.net.retrofit
import com.hanmi.common.utils.LocalStorage

import com.lxj.xpopup.core.CenterPopupView
import com.qmuiteam.qmui.kotlin.onClick
import com.umeng.analytics.MobclickAgent

class LogoffPopup(context: Context): CenterPopupView(context) {

    private lateinit var binding: PopupLogOffBinding

    override fun getImplLayoutId()= R.layout.popup_log_off

    override fun onCreate() {
        super.onCreate()
        binding = PopupLogOffBinding.bind(popupImplView)

        setViewListener()
    }

    private fun setViewListener(){
        binding.confirm.onClick {
            logoff()
        }

        binding.cancel.onClick {
            dismiss()
        }
    }

    private fun logoff(){
        spawnScope(lifecycle) {
            val res = await { retrofit.getDefaultService().logoff() }
            if (res.ok()) {
                dismiss()
                LocalStorage.mmkv().clearAll()
                LocalStorage.mmkvWithId("account_info").clearAll()
                umengAgent()
                AppUtils.relaunchApp(true)
                ToastUtils.showShort("注销成功!")
            }
        }
    }


    private fun umengAgent(){
        MobclickAgent.onKillProcess(context)
    }
}