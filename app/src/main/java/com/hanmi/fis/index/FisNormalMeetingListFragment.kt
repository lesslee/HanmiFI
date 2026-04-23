package com.hanmi.fis.index

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.FragmentFisMeetingListBinding
import com.blankj.utilcode.util.SizeUtils
import com.blankj.utilcode.util.ToastUtils
import com.hanmi.common.base.BaseViewBindingFragment
import com.hanmi.common.net.await
import com.hanmi.common.net.retrofit
import com.hanmi.common.net.spawnScope
import com.hanmi.common.utils.DialogXUtils
import com.hanmi.fis.event.MeetingEndedEvent
import com.hanmi.fis.event.MeetingRestartEvent
import com.hanmi.fis.index.adapter.NormalMeetingAdapter
import com.rubensousa.decorator.LinearDividerDecoration
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode


class FisNormalMeetingListFragment : BaseViewBindingFragment() {

    private lateinit var binding: FragmentFisMeetingListBinding
    private val meetingListAdapter by lazy { NormalMeetingAdapter() }

    private var page = 1
    private var status = "" //0:进行中，1：已结束


    override fun render(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = FragmentFisMeetingListBinding.inflate(inflater, container, false)
        return binding.root

    }


    override fun viewDidCreate() {
        super.viewDidCreate()






        status = arguments?.getString("status", "") ?: ""
        meetingListAdapter.isStateViewEnable = true
        meetingListAdapter.setStateViewLayout(
            requireContext(),
            R.layout.list_empty_content
        )


        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(activity)
            adapter = meetingListAdapter
            addItemDecoration(
                LinearDividerDecoration.create(
                    Color.TRANSPARENT,
                    SizeUtils.dp2px(10f),
                    addBeforeFirstPosition = true,
                    addAfterLastPosition = true
                )
            )
        }

        EventBus.getDefault().register(this)
    }


    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onMeetingRestartEvent(event: MeetingRestartEvent) {

        page = 1
        binding.refreshLayout.autoRefresh()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onMeetingEndedEvent(event: MeetingEndedEvent) {

        if (event.index != 0) {
            page = 1
            binding.refreshLayout.autoRefresh()
        }

    }


    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }


    override fun setViewListener() {
        super.setViewListener()
        binding.refreshLayout.autoRefresh()


        meetingListAdapter.addOnItemChildClickListener(R.id.entry_btn) { _, _, position ->
            val item = meetingListAdapter.getItem(position) ?: return@addOnItemChildClickListener
            val i = Intent(activity, MultiAddressMeetingListActivity::class.java)
            i.putExtra("apply_id", item.applyId)
            i.putExtra("is_completed", item.isCompleted)
            startActivity(i)

        }

        meetingListAdapter.addOnItemChildClickListener(R.id.record_btn) { _, _, position ->
            val item = meetingListAdapter.getItem(position) ?: return@addOnItemChildClickListener
            val i = Intent(activity, RecordsActivity::class.java)
            i.putExtra("apply_id", item.applyId)
            i.putExtra("is_completed", item.isCompleted)
            startActivity(i)

        }

        meetingListAdapter.addOnItemChildClickListener(R.id.end_btn) { _, _, position ->
            val item = meetingListAdapter.getItem(position) ?: return@addOnItemChildClickListener
            DialogXUtils.showMessageDialog("是否要结束会议?", "是", "否", {
                endMeeting(item.applyId)
            })

        }




        binding.refreshLayout.setOnRefreshListener {

            page = 1
            getFisMeetingList(status, page)
        }

        binding.refreshLayout.setOnLoadMoreListener {

            getFisMeetingList(status, page)
        }
    }

    private fun endMeeting(applyId: String) {
        spawnScope {
            val res = await { retrofit.getDefaultService().endMeeting(applyId) }
            if (res.ok()) {

                res.data?.let {
                    EventBus.getDefault().post(MeetingEndedEvent(it, 0))
                }
                meetingListAdapter.removeBy(applyId)
            }
            ToastUtils.showShort(res.msg)
        }
    }


    private fun getFisMeetingList(status: String, page: Int, dialog: Boolean = false) {
        spawnScope(dialog = dialog, onComplete = {
            binding.refreshLayout.apply {
                finishRefresh()
                finishLoadMore()
            }
        }) {
            val res = await { retrofit.getDefaultService().getFisMeetingList(status,null, page) }



            if (res.ok()) {
                if (page == 1) {
                    meetingListAdapter.clearAll()
                }
                meetingListAdapter.addList(res.data)
                this.page++
            }

            binding.refreshLayout.apply {
                finishRefresh()
                finishLoadMore()
            }
        }
    }




    companion object {
        fun newInstance(status: String): FisNormalMeetingListFragment {
            val args = Bundle()
            args.putString("status", status)
            val fragment = FisNormalMeetingListFragment()
            fragment.arguments = args
            return fragment
        }
    }


}