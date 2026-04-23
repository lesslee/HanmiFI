package com.hanmi.fis.index

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import com.bjhanmiit.MO.databinding.ActivityRecordsBinding
import com.blankj.utilcode.util.SizeUtils
import com.hanmi.common.base.BaseViewBindingActivity
import com.hanmi.common.net.await
import com.hanmi.common.net.retrofit
import com.hanmi.common.net.spawnScope
import com.hanmi.common.utils.StatusBarUtils
import com.hanmi.common.utils.log.CaughtExceptionHelper
import com.hanmi.fis.MyTabSegmentIndicator
import com.hanmi.fis.index.entity.FisMeetingDetailInfo
import com.hanmi.fis.index.entity.MeetingMenuInfo
import com.hanmi.fis.index.record.event.RefreshEvent
import com.hanmi.login.FragmentListAdapter
import com.hjq.bar.OnTitleBarListener
import com.hjq.bar.TitleBar
import com.qmuiteam.qmui.widget.tab.QMUIBasicTabSegment.OnTabSelectedListener
import com.qmuiteam.qmui.widget.tab.QMUITabSegment2
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

class RecordsActivity : BaseViewBindingActivity() {
    private lateinit var binding: ActivityRecordsBinding

    private var menuList: List<MeetingMenuInfo>? = null

    private var isCompleted = true

    private var applyId = ""


    override fun render(savedInstanceState: Bundle?): View {
        binding = ActivityRecordsBinding.inflate(layoutInflater)
        return binding.root
    }


    override fun viewDidCreate() {
        super.viewDidCreate()

        val statusBarHeight= StatusBarUtils.getStatusBarHeight(this.baseContext)
        val param=binding.titleBar.layoutParams as ConstraintLayout.LayoutParams
        param.topMargin=statusBarHeight
        binding.titleBar.layoutParams=param

        EventBus.getDefault().register(this)

        applyId = intent.getStringExtra("apply_id") ?: ""
        isCompleted = intent.getBooleanExtra("is_completed", true)


        initTabSegmentAndViewPager()
    }

    override fun viewWillUpdate() {

        getCacheDir()
        getMeetingDetail(applyId)

    }

    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onRefresh(event: RefreshEvent) {

        getMeetingDetail(applyId)


    }


    override fun setViewListener() {
        super.setViewListener()
        binding.titleBar.setOnTitleBarListener(object : OnTitleBarListener {

            override fun onLeftClick(titleBar: TitleBar?) {
                finish()
            }
        })

       /* binding.endBtn.onClick {
            if (applyId.isEmpty()) return@onClick

            DialogXUtils.showMessageDialog("是否要结束会议?", "是", "否", {
                endMeeting(applyId)

            })


        }*/

        binding.tabSegment.addOnTabSelectedListener(object : OnTabSelectedListener {
            override fun onTabSelected(index: Int) {
                attachDataToFragment(index)
            }

            override fun onTabUnselected(index: Int) {
            }

            override fun onTabReselected(index: Int) {
            }

            override fun onDoubleTap(index: Int) {
            }
        })
    }

    private fun attachDataToFragment(index: Int) {
        try {
            val pagerAdapter = binding.viewPager.adapter
            if (pagerAdapter is FragmentListAdapter) {
                val fragment = pagerAdapter.getFragment(index)
                if (fragment is FisMeetingMenuDataListener) {
                    menuList?.let {
                        fragment.onMenuList(it[index].dataList)

                    }
                }
            }
        } catch (e: Exception) {
            CaughtExceptionHelper.trace(e,this,"attachDataToFragment(Int)")
            e.printStackTrace()
        }

    }


    private fun initTabSegmentAndViewPager() {
        val tabSegment = binding.tabSegment
        val viewPager = binding.viewPager

        tabSegment.mode = QMUITabSegment2.MODE_FIXED

        val tabBuilder = tabSegment.tabBuilder()
//        tabBuilder.setDynamicChangeIconColor(false)

        tabBuilder.setTextSize(SizeUtils.dp2px(14f), SizeUtils.dp2px(16f))
//        tabBuilder.skinChangeSelectedWithTintColor(false)
//        tabBuilder.skinChangeNormalWithTintColor(false)
        tabBuilder.setSelectColor(Color.parseColor("#1A1A1A"))
        tabBuilder.setNormalColor(Color.parseColor("#A1ABC4"))
        tabSegment.setIndicator(
            MyTabSegmentIndicator(
                SizeUtils.dp2px(3f),
                false,
                true,
                Color.parseColor("#5B8EFE")
            )
        )

        val bcTab = tabBuilder.apply {
            setText("会议")

        }.build(this)


        val goalTab = tabBuilder.apply {
            setText("餐饮")
        }.build(this)



        tabSegment.apply {
            addTab(bcTab)
            addTab(goalTab)

        }




        tabSegment.notifyDataChanged()

        val list = listOf<Fragment>(
            MeetingRecordsFragment.newInstance(applyId),
            RestaurantRecordsFragment.newInstance(applyId)
        )



        viewPager.adapter = FragmentListAdapter(this).apply { setList(list) }
//        viewPager.isUserInputEnabled = false
        viewPager.offscreenPageLimit = 2
        tabSegment.setupWithViewPager(viewPager)

        //tabSegment.getSignCount(0)

    }


    private fun getMeetingDetail(applyId: String) {
        spawnScope {
            val res = await { retrofit.getDefaultService().getMeetingDetail(applyId) }

            if (res.ok()) {
                setMeetingData(res.data)

                menuList = res.data.menuList

                if (menuList?.isNotEmpty() == true) {
                    val index = binding.tabSegment.selectedIndex
                    attachDataToFragment(index)

                }
            }
        }
    }

    private fun setMeetingData(data: FisMeetingDetailInfo?) {
        data?.let {

            binding.meetingAddress.text = "会议地址：${it.applyAddress}"
            binding.activityId.text = "活动编号：${it.applyCode}"
            binding.date.text = it.approveTime
            binding.applyTitle.text = it.title
            binding.hospitalName.text = it.hospitalName
            binding.hospitalDept.text = it.departmentName
            binding.laborAmount.text = it.laborWorkMoney
            binding.lecturerName.text = it.applyLecturer
        }

    }


  /*  private fun endMeeting(applyId: String) {
        spawnScope {
            val res = await { retrofit.getDefaultService().endMeeting(applyId) }
            if (res.ok()) {
                EventBus.getDefault().post(MeetingEndedEvent(res.data))
                binding.endBtn.isGone = true
            }
            ToastUtils.showShort(res.msg)
        }
    }
*/
}