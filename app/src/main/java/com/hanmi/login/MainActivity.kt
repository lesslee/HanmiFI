package com.hanmi.login

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.view.isGone
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.azhon.appupdate.manager.DownloadManager
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.ActivityMainBinding
import com.blankj.utilcode.util.SizeUtils
import com.hanmi.common.base.BaseViewBindingActivity
import com.hanmi.common.net.await
import com.hanmi.common.net.retrofit
import com.hanmi.common.net.spawnScope
import com.hanmi.common.utils.LocalStorage
import com.hanmi.common.utils.SwitchWorkOSEvent
import com.hanmi.common.utils.log.CaughtExceptionLog
import com.hanmi.common.widgets.MessagePopup
import com.hanmi.login.entity.AppVersionInfo
import com.hanmi.mos.MeiTuanWebFragment
import com.hanmi.mos.mine.MineFragment
import com.hanmi.mos.work.WorkFragment
import com.lxj.xpopup.XPopup
import com.qmuiteam.qmui.util.QMUIDisplayHelper
import com.qmuiteam.qmui.widget.tab.QMUIBasicTabSegment.OnTabSelectedListener
import com.qmuiteam.qmui.widget.tab.QMUITab
import com.qmuiteam.qmui.widget.tab.QMUITabSegment2
import com.umeng.commonsdk.UMConfigure
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import com.hanmi.fis.index.IndexFragment as FisIndexFragment
import com.hanmi.mos.index.IndexFragment as MosIndexFragment

@Deprecated("不在使用")
class MainActivity : BaseViewBindingActivity() {

    private lateinit var binding: ActivityMainBinding

    private lateinit var pagerAdapter: FragmentListAdapter


    override fun render(savedInstanceState: Bundle?): View {
        binding = ActivityMainBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun viewDidCreate() {
        super.viewDidCreate()
        EventBus.getDefault().register(this)
        loadPager()
        getAppVersion()
        thirtySdkInitByPrivacy()


      /*  CaughtExceptionHelper.observeCaughtException {
            caughtExceptionLog(it)

        }*/

    }


    private fun thirtySdkInitByPrivacy() {

        spawnScope(dialog = false) {
            UMConfigure.init(
                this@MainActivity,
                "65ee64293ace4f7d71979e61",
                "Android",
                UMConfigure.DEVICE_TYPE_PHONE,
                ""
            )
        }

    }

    private fun loadPager() {
        when (LocalStorage.get("selected_slider_menu", "-1")) {
            "2", "3" -> {
                initTabSegmentAndViewPager2()
            }

            "1" -> {
                initTabSegmentAndViewPager()
            }

            else -> {
                initTabSegmentAndViewPager()
            }
        }

    }


    override fun setViewListener() {
        super.setViewListener()

        binding.tabSegment.addOnTabSelectedListener(object : OnTabSelectedListener {
            override fun onTabSelected(index: Int) {

                if (index != 0) {
                    getMeiTuanUrl(getProductTypeByIndex(index), index)
                }

            }

            override fun onTabUnselected(index: Int) {

            }

            override fun onTabReselected(index: Int) {

                if (index != 0) {
                    getMeiTuanUrl(getProductTypeByIndex(index), index)

                }

            }

            override fun onDoubleTap(index: Int) {

            }

        })
    }

    override fun onDestroy() {
        super.onDestroy()

        EventBus.getDefault().unregister(this)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onMessageEvent(event: SwitchWorkOSEvent) {
        loadPager()
    }


    private fun initTabSegmentAndViewPager() {
        val tabSegment = binding.tabSegment
        tabSegment.isGone = false
        val viewPager = binding.viewPager
        tabSegment.reset()


        tabSegment.mode = QMUITabSegment2.MODE_FIXED
        val tabBuilder = tabSegment.tabBuilder()
        tabBuilder.setDynamicChangeIconColor(false)


        //val iconSize = QMUIDisplayHelper.dp2px(this, 25)
        // tabBuilder.setNormalIconSizeInfo(iconSize, iconSize)
        tabBuilder.setIconPosition(QMUITab.ICON_POSITION_TOP)
        val tabTextSize = QMUIDisplayHelper.sp2px(this, 12)
        tabBuilder.setTextSize(tabTextSize, tabTextSize)
        tabBuilder.skinChangeSelectedWithTintColor(false)
        tabBuilder.skinChangeNormalWithTintColor(false)
        tabBuilder.setSelectColor(Color.parseColor("#132354"))
        tabBuilder.setNormalColor(Color.parseColor("#999999"))
        val index = tabBuilder.apply {
            setText("首页")
            setNormalDrawable(
                ContextCompat.getDrawable(this@MainActivity, R.drawable.index_normal)
            )

            setSelectedDrawable(
                ContextCompat.getDrawable(this@MainActivity, R.drawable.index_selected)
            )
            setNormalIconSizeInfo(SizeUtils.dp2px(22f), SizeUtils.dp2px(21f))

        }.build(this)


        val work = tabBuilder.apply {
            setText("工作台")
            setNormalDrawable(
                ContextCompat.getDrawable(this@MainActivity, R.drawable.work_normal)
            )
            setSelectedDrawable(
                ContextCompat.getDrawable(this@MainActivity, R.drawable.work_selected)
            )
            setNormalIconSizeInfo(SizeUtils.dp2px(20f), SizeUtils.dp2px(22f))
        }.build(this)


        val orderList = tabBuilder.apply {
            setText("订单")
            setNormalDrawable(
                ContextCompat.getDrawable(this@MainActivity, R.drawable.order_normal)
            )
            setSelectedDrawable(
                ContextCompat.getDrawable(this@MainActivity, R.drawable.order_selected)
            )
            setNormalIconSizeInfo(SizeUtils.dp2px(18f), SizeUtils.dp2px(22f))
        }.build(this)

        val mine = tabBuilder.apply {
            setText("我的")
            setNormalDrawable(
                ContextCompat.getDrawable(this@MainActivity, R.drawable.mine_normal)
            )
            setSelectedDrawable(
                ContextCompat.getDrawable(this@MainActivity, R.drawable.mine_selected)
            )
            setNormalIconSizeInfo(SizeUtils.dp2px(18f), SizeUtils.dp2px(22f))
        }.build(this)

        tabSegment.apply {
            addTab(index)
            addTab(work)
            addTab(orderList)
            addTab(mine)
        }


        val list = listOf<Fragment>(
            MosIndexFragment(),
            MeiTuanWebFragment(),
            MeiTuanWebFragment(),
            MeiTuanWebFragment()
        )


        pagerAdapter = FragmentListAdapter(this)
        pagerAdapter.setList(list)
        tabSegment.notifyDataChanged()

        viewPager.adapter = pagerAdapter
        viewPager.isUserInputEnabled = false
        viewPager.offscreenPageLimit = 3
        tabSegment.setupWithViewPager(viewPager)

    }

    private fun initTabSegmentAndViewPager2() {

        val tabSegment = binding.tabSegment

        tabSegment.isGone = true

        val viewPager = binding.viewPager
        tabSegment.reset()


        tabSegment.mode = QMUITabSegment2.MODE_FIXED
        val tabBuilder = tabSegment.tabBuilder()
        tabBuilder.setDynamicChangeIconColor(false)


        //val iconSize = QMUIDisplayHelper.dp2px(this, 25)
        // tabBuilder.setNormalIconSizeInfo(iconSize, iconSize)
        tabBuilder.setIconPosition(QMUITab.ICON_POSITION_TOP)
        val tabTextSize = QMUIDisplayHelper.sp2px(this, 12)
        tabBuilder.setTextSize(tabTextSize, tabTextSize)
        tabBuilder.skinChangeSelectedWithTintColor(false)
        tabBuilder.skinChangeNormalWithTintColor(false)
        tabBuilder.setSelectColor(Color.parseColor("#132354"))
        tabBuilder.setNormalColor(Color.parseColor("#999999"))
        val bcTab = tabBuilder.apply {
            setText("首页")
            setNormalDrawable(
                ContextCompat.getDrawable(this@MainActivity, R.drawable.index_normal)
            )

            setSelectedDrawable(
                ContextCompat.getDrawable(this@MainActivity, R.drawable.index_selected)
            )
            setNormalIconSizeInfo(SizeUtils.dp2px(22f), SizeUtils.dp2px(21f))

        }.build(this)


        val goalTab = tabBuilder.apply {
            setText("任务")
            setNormalDrawable(
                ContextCompat.getDrawable(this@MainActivity, R.drawable.work_normal)
            )
            setSelectedDrawable(
                ContextCompat.getDrawable(this@MainActivity, R.drawable.work_selected)
            )
            setNormalIconSizeInfo(SizeUtils.dp2px(20f), SizeUtils.dp2px(22f))
        }.build(this)


        // R.drawable.order_normal


        val meTab = tabBuilder.apply {
            setText("我的")
            setNormalDrawable(
                ContextCompat.getDrawable(this@MainActivity, R.drawable.mine_normal)
            )
            setSelectedDrawable(
                ContextCompat.getDrawable(this@MainActivity, R.drawable.mine_selected)
            )
            setNormalIconSizeInfo(SizeUtils.dp2px(18f), SizeUtils.dp2px(22f))
        }.build(this)

        tabSegment.apply {
            addTab(bcTab)
            addTab(goalTab)
            addTab(meTab)
        }


        val list = listOf<Fragment>(FisIndexFragment(), WorkFragment(), MineFragment())


        pagerAdapter = FragmentListAdapter(this, list)
        //pagerAdapter.setList(list)
        tabSegment.notifyDataChanged()

        viewPager.adapter = pagerAdapter
        viewPager.isUserInputEnabled = false
        viewPager.offscreenPageLimit = 3
        tabSegment.setupWithViewPager(viewPager)


    }


    private fun getProductTypeByIndex(index: Int): String {
        return when (index) {
            1 -> "sqt_center"
            2 -> "order_list"
            3 -> "sqt_info"
            else -> ""
        }
    }

    private fun getMeiTuanUrl(productType: String, tabIndex: Int) {
        spawnScope(dialog = false) {
            val res = await { retrofit.getDefaultService().getMeituanUrl(productType) }



            if ("3000" == res.code) {
                //未还款提示
                XPopup.Builder(this)
                    .dismissOnBackPressed(false)
                    .dismissOnTouchOutside(false)
                    .asCustom(MessagePopup(this).setMessage(res.msg)).show()
            }



            if (res.ok()) {
                val fragment = pagerAdapter.getFragment(tabIndex)
                if (fragment is MeiTuanWebFragment) {
                    EventBus.getDefault().postSticky(URLRefreshEvent(tabIndex, res.data))
                }
            }


        }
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
                            log.mobileBrand
                        )
                }
            } catch (_: Exception) {
            }
        }
    }


}