package com.hanmi.fis.index

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.annotation.RequiresApi
import androidx.appcompat.widget.LinearLayoutCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.ActivityMultiAddressMeetingListBinding
import com.blankj.utilcode.util.SizeUtils
import com.hanmi.common.base.BaseViewBindingActivity
import com.hanmi.common.extend.getStringExtraValue
import com.hanmi.common.net.await
import com.hanmi.common.net.retrofit
import com.hanmi.common.net.spawnScope
import com.hanmi.common.utils.StatusBarUtils
import com.hanmi.fis.index.adapter.MultiAddressMeetingAdapter
import com.hjq.bar.OnTitleBarListener
import com.hjq.bar.TitleBar
import com.rubensousa.decorator.LinearDividerDecoration

class MultiAddressMeetingListActivity : BaseViewBindingActivity() {
    private lateinit var binding: ActivityMultiAddressMeetingListBinding
    private val meetingListAdapter by lazy { MultiAddressMeetingAdapter() }

    private var page = 1
    private var status = "" //0:进行中，1：已结束
    private var applyId=""

    override fun render(savedInstanceState: Bundle?): View {
        binding = ActivityMultiAddressMeetingListBinding.inflate(layoutInflater)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun viewDidCreate() {
        super.viewDidCreate()

        val statusBarHeight= StatusBarUtils.getStatusBarHeight(this.baseContext)
        val param=binding.titleBar.layoutParams as LinearLayoutCompat.LayoutParams
        param.topMargin=statusBarHeight
        binding.titleBar.layoutParams=param
        recyclerViewAndAdapterSetting()

         applyId=intent.getStringExtraValue("apply_id")
         status= if(intent.getBooleanExtra("is_completed",false)) "1" else "0"

        binding.titleBar.title=if (status=="1") "会议结束" else "会议目录"


        getMeetingList(status,applyId,1)
    }



    private fun recyclerViewAndAdapterSetting() {

        meetingListAdapter.apply {
            isStateViewEnable = true
            setStateViewLayout(this@MultiAddressMeetingListActivity, R.layout.list_empty_content)
        }
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MultiAddressMeetingListActivity)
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
    }

    override fun setViewListener() {
        binding.refreshLayout.autoRefresh()
        binding.titleBar.setOnTitleBarListener(object : OnTitleBarListener {
            override fun onLeftClick(titleBar: TitleBar?) {
                finish()
            }
        })
        meetingListAdapter.setOnItemClickListener { _, _, position ->
            val item = meetingListAdapter.getItem(position) ?: return@setOnItemClickListener

            if (item.isMultiAddress) return@setOnItemClickListener

            val i = Intent(this, InspectionDetailActivity::class.java)
            i.putExtra("apply_id", item.applyId)
            i.putExtra("is_completed", item.isCompleted)
            startActivity(i)
        }
        meetingListAdapter.addOnItemChildClickListener(R.id.record_btn) { _, _, position ->
            val item = meetingListAdapter.getItem(position) ?: return@addOnItemChildClickListener
            val i = Intent(this, RecordsActivity::class.java)
            i.putExtra("apply_id", item.applyId)
            i.putExtra("is_completed", item.isCompleted)
            startActivity(i)
        }


        binding.refreshLayout.setOnRefreshListener {
            page = 1
            getMeetingList(status, applyId,page)
        }

        binding.refreshLayout.setOnLoadMoreListener {

            getMeetingList(status,applyId, page)
        }
    }





    private fun getMeetingList(status: String,applyId: String, page: Int) {
        spawnScope(dialog = false, onComplete = {
            binding.refreshLayout.apply {
                finishRefresh()
                finishLoadMore()
            }
        }) {
            val res = await { retrofit.getDefaultService().getFisMeetingList(status,applyId, page) }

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
}