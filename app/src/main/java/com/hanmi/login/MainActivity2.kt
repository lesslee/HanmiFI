package com.hanmi.login

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.azhon.appupdate.manager.DownloadManager
import com.bjhanmiit.MO.BuildConfig
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.ActivityMain2Binding
import com.hanmi.EmptyContentFragment
import com.hanmi.common.base.BaseViewBindingActivity
import com.hanmi.common.net.await
import com.hanmi.common.net.retrofit
import com.hanmi.common.net.spawnScope
import com.hanmi.common.utils.LocalStorage
import com.hanmi.common.utils.SwitchWorkOSEvent
import com.hanmi.common.utils.log.CaughtExceptionHelper
import com.hanmi.common.utils.log.CaughtExceptionLog
import com.hanmi.jointcall.IndexFragment
import com.hanmi.login.entity.AppVersionInfo
import com.hanmi.mos.MainFragment
import com.umeng.commonsdk.UMConfigure
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import com.hanmi.fis.index.IndexFragment as FisIndexFragment


class MainActivity2 : BaseViewBindingActivity() {

    private lateinit var binding: ActivityMain2Binding


    override fun render(savedInstanceState: Bundle?): View {
        binding = ActivityMain2Binding.inflate(layoutInflater)
        return binding.root
    }

    override fun viewDidCreate() {
        super.viewDidCreate()
        EventBus.getDefault().register(this)
        loadFragment()
        getAppVersion()
        thirtySdkInitByPrivacy()




        CaughtExceptionHelper.observeCaughtException {
            if (!BuildConfig.DEBUG) {
                caughtExceptionLog(it)
            }
        }


    }





    private fun thirtySdkInitByPrivacy() {
        spawnScope(dialog = false) {
            UMConfigure.init(
                this@MainActivity2,
                "65ee64293ace4f7d71979e61",
                "Android",
                UMConfigure.DEVICE_TYPE_PHONE,
                ""
            )
        }

    }

    private fun loadFragment() {
        when (LocalStorage.get("selected_slider_menu", "-1")) {
            "2", "3" -> {
                replaceContainerFragment(FisIndexFragment())
            }

            "1" -> {
                replaceContainerFragment(MainFragment())
            }

            "4" -> {
                replaceContainerFragment(IndexFragment())
            }

            else -> {
                replaceContainerFragment(EmptyContentFragment())
            }
        }

    }

    private fun replaceContainerFragment(fragment: Fragment) {
        try {

            supportFragmentManager.beginTransaction().replace(R.id.fragment_container, fragment)
                .commitNowAllowingStateLoss()
        } catch (e: Exception) {
            e.printStackTrace()
            CaughtExceptionHelper.trace(e, this, "replaceContainerFragment()")
        }
    }


    override fun setViewListener() {
        super.setViewListener()


    }

    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onMessageEvent(event: SwitchWorkOSEvent) {


        loadFragment()


    }


    private fun getAppVersion() {
        spawnScope {
            val res = await { retrofit.getDefaultService().getAppVersion() }

            if (res.ok()) {

                showDownloadDialogByVersionCode(res.data)
            }
        }
    }

    private fun showDownloadDialogByVersionCode(data: AppVersionInfo?) {
        if (data == null) return

        val manager = DownloadManager.Builder(this).run {
            apkUrl(data.apkUrl)
            apkName("hanmi_mo_${data.versionCode}_${data.versionName}.apk")
            smallIcon(R.drawable.app_logo)
            //设置了此参数，那么内部会自动判断是否需要显示更新对话框，否则需要自己判断是否需要更新
            apkVersionCode(data.versionCode)
            //同时下面三个参数也必须要设置
            apkVersionName(data.versionName)
            apkSize("")
            apkDescription(data.description)
            forcedUpgrade(true)
//            jumpInstallPage(true)
            showNotification(false)
            build()
        }
        manager.download()


    }


    private fun caughtExceptionLog(log: CaughtExceptionLog) {

        lifecycleScope.launch {
            try {
                await {
                    retrofit.getDefaultService()
                        .caughtExceptionLog(
                            log.exceptionCategoryName,
                            log.logDetail,
                            log.logTime,
                            log.userId,
                            log.androidOsVersion,
                            log.sdkInt,
                            log.appVersion,
                            log.mobileModel,
                            log.mobileBrand,
                            log.operateEntry
                        )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


}