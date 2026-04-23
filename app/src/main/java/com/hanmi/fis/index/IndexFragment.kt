package com.hanmi.fis.index

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.graphics.toColorInt
import androidx.core.view.isGone
import androidx.fragment.app.Fragment
import coil.load
import coil.transform.RoundedCornersTransformation
import com.bjhanmiit.MO.databinding.FragmentFisIndexBinding
import com.blankj.utilcode.util.ConvertUtils.dp2px
import com.blankj.utilcode.util.SizeUtils
import com.hanmi.common.base.BaseViewBindingFragment
import com.hanmi.common.net.await
import com.hanmi.common.net.retrofit
import com.hanmi.common.net.spawnScope
import com.hanmi.common.utils.LocalStorage
import com.hanmi.common.widgets.SliderMenuPopup
import com.hanmi.fis.MyTabSegmentIndicator
import com.hanmi.login.FragmentListAdapter
import com.hanmi.login.entity.UserInfo
import com.hanmi.mos.index.AnnouncementActivity
import com.lxj.xpopup.XPopup
import com.lxj.xpopup.enums.PopupPosition
import com.qmuiteam.qmui.kotlin.onClick
import com.qmuiteam.qmui.kotlin.px2dp
import com.qmuiteam.qmui.util.QMUIStatusBarHelper
import com.qmuiteam.qmui.widget.tab.QMUITab
import com.qmuiteam.qmui.widget.tab.QMUITabSegment2


class IndexFragment : BaseViewBindingFragment() {

    private lateinit var binding: FragmentFisIndexBinding


    override fun render(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = FragmentFisIndexBinding.inflate(inflater, container, false)
        return binding.root

    }

    
    override fun viewDidCreate() {
        super.viewDidCreate()
        val displayMetrics = resources.displayMetrics
        val screenWidth = displayMetrics.widthPixels  // 单位：像素

        val height = (px2dp(screenWidth) - 32) * 150 / 345

        val layoutParams = binding.bannerView.layoutParams

        layoutParams.height = dp2px(height)

        binding.bannerView.layoutParams = layoutParams


        QMUIStatusBarHelper.setStatusBarDarkMode(activity)

        LocalStorage.get<UserInfo>("user_info")?.let {
            binding.userName.text = it.userName
        }

        initTabSegmentAndViewPager()
    }

    override fun viewWillUpdate() {
        super.viewWillUpdate()
        getAnnouncementInfo()
        getMenuList()
    }

    override fun setViewListener() {
        super.setViewListener()

        binding.userName.onClick {
            if (activity == null) return@onClick

            XPopup.Builder(activity).popupPosition(PopupPosition.Left).hasShadowBg(true)
                .asCustom(SliderMenuPopup(requireActivity())).show()

        }


    }


    private fun initTabSegmentAndViewPager() {
        if (activity == null) return
        val tabSegment = binding.tabSegment
        val viewPager = binding.viewPager
        tabSegment.mode = QMUITabSegment2.MODE_FIXED

//        val indicator= QMUITabIndicator(dp2px(3f),false,true)
//
//        tabSegment.setIndicator(indicator)
        tabSegment.setIndicator(
            MyTabSegmentIndicator(
                SizeUtils.dp2px(3f),
                false,
                true,
                Color.parseColor("#5B8EFE")
            )
        )
        val tabBuilder = tabSegment.tabBuilder()


        tabBuilder.setIconPosition(QMUITab.ICON_POSITION_TOP)

        tabBuilder.setTextSize(SizeUtils.sp2px(14f), SizeUtils.sp2px(16f))
        tabBuilder.skinChangeSelectedWithTintColor(false)
        tabBuilder.skinChangeNormalWithTintColor(false)
        //tabBuilder.setSelectColor(Color.parseColor("#333333"))
        tabBuilder.setSelectColor("#333333".toColorInt())
        tabBuilder.setNormalColor("#A1ABC4".toColorInt())

        val bcTab = tabBuilder.apply {
            setText("会议目录")

        }.build(activity)
        val goalTab = tabBuilder.apply {
            setText("会议结束")

        }.build(activity)


        tabSegment.apply {
            addTab(bcTab)
            addTab(goalTab)

        }

        tabSegment.notifyDataChanged()


        val list = listOf<Fragment>(
            FisNormalMeetingListFragment.newInstance("0"),
            FisEndedMeetingListFragment.newInstance("1")
        )




        viewPager.adapter = FragmentListAdapter(requireActivity(), list)
        viewPager.isUserInputEnabled = false
        viewPager.offscreenPageLimit = 2
        tabSegment.setupWithViewPager(viewPager)

    }
    private fun getMenuList() {
        spawnScope(dialog = false) {
            val res = await { retrofit.getDefaultService().getSliderMenuList() }
            if (res.ok()) {
                res.data?.let { menu ->
                    val items = menu.filter { it.menuId in listOf("1", "4") }
                    items?.let {
                        //countTips.value
                        val findItem=items.find { it.countTips>0 }
                        var isgone=false;
                        if(findItem==null){
                            isgone=true;
                        }else{
                            isgone=false;
                        }
                        binding.tipsCount.isGone=isgone;
                    }

                }
            }
        }
    }

    private fun getAnnouncementInfo() {
        spawnScope(dialog = false) {
            val res = await { retrofit.getDefaultService().getAnnouncementInfo() }

            if (res.ok()) {

                binding.bannerView.load(res.data.announceUrl) {
                    transformations(RoundedCornersTransformation(SizeUtils.dp2px(15f).toFloat()))
                }
                binding.bannerView.onClick {
                    val i = Intent(activity, AnnouncementActivity::class.java)
                    i.putExtra("url", res.data.contentUrl)
                    startActivity(i)
                }

            }
        }
    }


}