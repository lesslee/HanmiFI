package com.hanmi

import android.app.Application
import android.os.Bundle
import android.view.View
import android.widget.RelativeLayout
import androidx.core.view.updateLayoutParams
import com.baidu.location.LocationClient
import com.baidu.mapapi.CoordType
import com.baidu.mapapi.SDKInitializer
import com.bjhanmiit.MO.BuildConfig
import com.kongzue.dialogx.DialogX
import com.kongzue.dialogx.style.IOSStyle
import com.scwang.smart.refresh.footer.ClassicsFooter
import com.scwang.smart.refresh.header.ClassicsHeader
import com.scwang.smart.refresh.layout.SmartRefreshLayout
import com.shuyu.gsyvideoplayer.player.PlayerFactory
import com.tencent.mmkv.MMKV
import com.umeng.commonsdk.UMConfigure
import com.umeng.umcrash.UMCrash
import tv.danmaku.ijk.media.exo2.Exo2PlayerManager

class HMApplication : Application() {


    override fun onCreate() {
        super.onCreate()

        initBaiduMap()
        initMMKV()
        initSmartRefreshLayout()
        initDialog()
        preInitUmeng()
        initPlayer()


    }



    private fun initPlayer() {
        PlayerFactory.setPlayManager(Exo2PlayerManager::class.java)

    }

    private fun preInitUmeng() {

        if (BuildConfig.DEBUG){
            //开发环境下关闭，java崩溃收集
            val bundle= Bundle()
            bundle.putBoolean(UMCrash.KEY_ENABLE_CRASH_JAVA, true)
            UMCrash.initConfig(bundle)
        }
        //先调用预初始化函数，用户同意隐私政策后再调佣初始化函数
        UMConfigure.preInit(this, "65ee64293ace4f7d71979e61", "Android")
    }


    private fun initDialog() {
        DialogX.init(this)
        DialogX.globalStyle = IOSStyle.style()
    }

    private fun initBaiduMap(){

        SDKInitializer.setAgreePrivacy(applicationContext,true)
        LocationClient.setAgreePrivacy(true)
        SDKInitializer.initialize(this)
        //包括BD09LL和GCJ02两种坐标，默认是BD09LL坐标。
        SDKInitializer.setCoordType(CoordType.BD09LL)
    }

    private fun initMMKV() {
        MMKV.initialize(this)
    }

    /**
     * 下拉刷新全局样式配置
     */
    private fun initSmartRefreshLayout() {

        SmartRefreshLayout.setDefaultRefreshHeaderCreator { context, _ ->
            // layout.setPrimaryColorsId(R.color.colorPrimary, R.color.white) //全局设置主题颜色
            ClassicsHeader(context).setEnableLastTime(false).apply {
                findViewById<View>(com.scwang.smart.refresh.header.classics.R.id.srl_classics_arrow).updateLayoutParams<RelativeLayout.LayoutParams> {
                    addRule(RelativeLayout.CENTER_IN_PARENT)
                }
                findViewById<View>(com.scwang.smart.refresh.header.classics.R.id.srl_classics_progress).updateLayoutParams<RelativeLayout.LayoutParams> {
                    addRule(RelativeLayout.CENTER_IN_PARENT)
                }
                findViewById<View>(com.scwang.smart.refresh.header.classics.R.id.srl_classics_center).visibility =
                    View.GONE
                findViewById<View>(com.scwang.smart.refresh.header.classics.R.id.srl_classics_title).visibility =
                    View.GONE

            } //.setTimeFormat(new DynamicTimeFormat("更新于 %s"));
        }

        //设置全局的Footer构建器
        SmartRefreshLayout.setDefaultRefreshFooterCreator { context, _ ->
            ClassicsFooter(context).setDrawableSize(20f).apply {
                findViewById<View>(com.scwang.smart.refresh.footer.classics.R.id.srl_classics_title).visibility =
                    View.GONE
                findViewById<View>(com.scwang.smart.refresh.footer.classics.R.id.srl_classics_progress).updateLayoutParams<RelativeLayout.LayoutParams> {
                    addRule(RelativeLayout.CENTER_IN_PARENT)
                }

            }
        }
    }
}