package com.hanmi.fis.index.record

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.bjhanmiit.MO.databinding.ActivityLecturerListBinding
import com.blankj.utilcode.util.SizeUtils
import com.blankj.utilcode.util.ToastUtils
import com.hanmi.common.base.BaseViewBindingActivity
import com.hanmi.common.net.await
import com.hanmi.common.net.retrofit
import com.hanmi.common.net.spawnScope
import com.hanmi.common.utils.StatusBarUtils
import com.hanmi.common.widgets.MessagePopup
import com.hanmi.fis.index.adapter.LecturerAdapter
import com.hanmi.fis.index.entity.MeetingMenuInfo
import com.hanmi.fis.index.record.event.RefreshEvent
import com.hjq.bar.OnTitleBarListener
import com.hjq.bar.TitleBar
import com.lxj.xpopup.XPopup
import com.rubensousa.decorator.LinearDividerDecoration
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.util.Date

class LecturerListActivity : BaseViewBindingActivity() {
    private lateinit var binding: ActivityLecturerListBinding

    private val lectureAdapter by lazy { LecturerAdapter() }

    private var applyId = ""
    override fun render(savedInstanceState: Bundle?): View {

        binding = ActivityLecturerListBinding.inflate(layoutInflater)
        return binding.root
    }


    override fun viewDidCreate() {
        super.viewDidCreate()

        val statusBarHeight= StatusBarUtils.getStatusBarHeight(this.baseContext)
        val param=binding.titleBar.layoutParams as ConstraintLayout.LayoutParams
        param.topMargin=statusBarHeight
        binding.titleBar.layoutParams=param

        initRecyclerView()
        EventBus.getDefault().register(this)
        applyId = intent.getStringExtra("apply_id") ?: ""

        intent.getStringExtra("title")?.let {
        binding.titleBar.title=it
        }

        getLectureList(applyId)




    }

    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onRefresh(event:RefreshEvent){
        getLectureList(applyId)
    }



    private fun initRecyclerView() {
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@LecturerListActivity)
            adapter = lectureAdapter
            addItemDecoration(
                LinearDividerDecoration.create(
                    Color.TRANSPARENT,
                    SizeUtils.dp2px(12f)
                )
            )
        }
    }


    override fun setViewListener() {
        super.setViewListener()
        binding.titleBar.setOnTitleBarListener(object : OnTitleBarListener {
            override fun onLeftClick(titleBar: TitleBar?) {
                finish()
            }
        })



        lectureAdapter.setOnChildClickListener { groupPosition, childPosition ->
            val lectureItem =
                lectureAdapter.getItem(groupPosition) ?: return@setOnChildClickListener
            val item =
                lectureItem.dataList.getOrNull(childPosition) ?: return@setOnChildClickListener



            if (!item.isUploadImage) {
                XPopup.Builder(this).asCustom(MessagePopup(this).setMessage(item.errorMessage))
                    .show()
                return@setOnChildClickListener
            }

            if (item.uploadImgTime - Date().time > 0) {
                XPopup.Builder(this).asCustom(
                    MessagePopup(this).setCountdownMessage(
                        item.errorMessage,
                        item.uploadImgTime
                    )
                ).show()
            } else {
                startActivityBy(item, lectureItem.lecturerId)

            }





        }


    }



    private fun startActivityBy(item: MeetingMenuInfo, lectureId: String) {


        when (item.uploadType) {
            "AUDIO" -> {
                val i = Intent(this, RecordAudioActivity::class.java)
                i.putExtra("apply_id", applyId)
                i.putExtra("type_id", item.typeId)
                i.putExtra("title", item.title)
                i.putExtra("lecture_id", lectureId)
                i.putExtra("need_gps",item.isNeedGps)
                startActivity(i)
            }

            "VIDEO" -> {

                val i = Intent(this, RecordVideoActivity::class.java)
                i.putExtra("apply_id", applyId)
                i.putExtra("type_id", item.typeId)
                i.putExtra("lecture_id", lectureId)
                i.putExtra("need_gps",item.isNeedGps)
                startActivity(i)
            }

            "IMAGE" -> {

                val i = Intent(this, RecordLecturePhotoActivity::class.java)
                i.putExtra("apply_id", applyId)
                i.putExtra("type_id", item.typeId)
                i.putExtra("title", item.title)
                i.putExtra("lecture_id", lectureId)
                i.putExtra("need_gps",item.isNeedGps)
                startActivity(i)
            }

            else -> {


            }
        }
    }


    private fun getLectureList(applyId: String) {
        spawnScope {
            val res = await { retrofit.getDefaultService().getLectureList(applyId) }

            if (res.ok()) {

                lectureAdapter.setData(res.data)
            } else {
                ToastUtils.showShort(res.msg)
            }
        }
    }
}