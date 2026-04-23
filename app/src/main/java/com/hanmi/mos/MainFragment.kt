package com.hanmi.mos

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isGone
import androidx.fragment.app.Fragment
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.FragmentMainMoBinding
import com.blankj.utilcode.util.SizeUtils
import com.hanmi.common.base.BaseViewBindingFragment
import com.hanmi.common.net.await
import com.hanmi.common.net.retrofit
import com.hanmi.common.net.spawnScope
import com.hanmi.common.widgets.MessagePopup
import com.hanmi.login.FragmentListAdapter
import com.hanmi.login.URLRefreshEvent
import com.hanmi.mos.index.IndexFragment
import com.lxj.xpopup.XPopup
import com.qmuiteam.qmui.util.QMUIDisplayHelper
import com.qmuiteam.qmui.widget.tab.QMUIBasicTabSegment.OnTabSelectedListener
import com.qmuiteam.qmui.widget.tab.QMUITab
import com.qmuiteam.qmui.widget.tab.QMUITabSegment2
import com.scwang.smart.refresh.layout.util.SmartUtil.dp2px
import org.greenrobot.eventbus.EventBus

class MainFragment:BaseViewBindingFragment() {
    private lateinit var pagerAdapter: FragmentListAdapter
    private lateinit var binding:FragmentMainMoBinding
    override fun render(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding=FragmentMainMoBinding.inflate(inflater,container,false)
        return binding.root
    }

    override fun viewDidCreate() {
        super.viewDidCreate()
        initTabSegmentAndViewPager()
    }

    override fun setViewListener() {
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

    private fun initTabSegmentAndViewPager() {
        val currentContext=activity?:return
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

        val tabTextSize = QMUIDisplayHelper.sp2px(currentContext, 10)
        tabBuilder.setTextSize(tabTextSize, tabTextSize)
        tabBuilder.skinChangeSelectedWithTintColor(false)
        tabBuilder.skinChangeNormalWithTintColor(false)
        tabBuilder.setSelectColor(Color.parseColor("#132354"))
        tabBuilder.setNormalColor(Color.parseColor("#999999"))
        val index = tabBuilder.apply {
            setText("首页")
            setNormalDrawable(
                ContextCompat.getDrawable(currentContext, R.drawable.index_normal)
            )

            setSelectedDrawable(
                ContextCompat.getDrawable(currentContext, R.drawable.index_selected)
            )
            setNormalIconSizeInfo(SizeUtils.dp2px(22f), SizeUtils.dp2px(21f))
            setIconTextGap(dp2px(8f))
        }.build(currentContext)


        val work = tabBuilder.apply {
            setText("工作台")
            setNormalDrawable(
                ContextCompat.getDrawable(currentContext, R.drawable.work_normal)
            )
            setSelectedDrawable(
                ContextCompat.getDrawable(currentContext, R.drawable.work_selected)
            )
            setNormalIconSizeInfo(SizeUtils.dp2px(20f), SizeUtils.dp2px(22f))
        }.build(currentContext)


        val orderList = tabBuilder.apply {
            setText("订单")
            setNormalDrawable(
                ContextCompat.getDrawable(currentContext, R.drawable.order_normal)
            )
            setSelectedDrawable(
                ContextCompat.getDrawable(currentContext, R.drawable.order_selected)
            )
            setNormalIconSizeInfo(SizeUtils.dp2px(18f), SizeUtils.dp2px(22f))
        }.build(currentContext)

        val mine = tabBuilder.apply {
            setText("我的")
            setNormalDrawable(
                ContextCompat.getDrawable(currentContext, R.drawable.mine_normal)
            )
            setSelectedDrawable(
                ContextCompat.getDrawable(currentContext, R.drawable.mine_selected)
            )

            setNormalIconSizeInfo(SizeUtils.dp2px(18f), SizeUtils.dp2px(22f))
        }.build(currentContext)

        tabSegment.apply {
            addTab(index)
            addTab(work)
            addTab(orderList)
            addTab(mine)
        }


        val list = listOf<Fragment>(
            IndexFragment(),
            MeiTuanWebFragment(),
            MeiTuanWebFragment(),
            MeiTuanWebFragment()
        )


        pagerAdapter = FragmentListAdapter(currentContext)
        pagerAdapter.setList(list)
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
                activity?.let {
                    XPopup.Builder(it)
                        .dismissOnBackPressed(false)
                        .dismissOnTouchOutside(false)
                        .asCustom(MessagePopup(it).setMessage(res.msg)).show()
                }

            }



            if (res.ok()) {
                val fragment = pagerAdapter.getFragment(tabIndex)
                if (fragment is MeiTuanWebFragment) {
                    EventBus.getDefault().postSticky(URLRefreshEvent(tabIndex, res.data))
                }
            }


        }
    }




}