package com.hanmi.fis.index

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import com.bjhanmiit.MO.databinding.FragmentMeetingRecordsBinding
import com.blankj.utilcode.util.SizeUtils
import com.blankj.utilcode.util.ToastUtils
import com.hanmi.common.base.BaseViewBindingFragment
import com.hanmi.fis.index.entity.MeetingMenuInfo
import com.hanmi.fis.index.record.LecturerListActivity
import com.hanmi.fis.index.record.MeetingSignInActivity
import com.hanmi.fis.index.record.RecordAudioActivity
import com.hanmi.fis.index.record.RecordPhotoActivity
import com.hanmi.mos.work.adapter.RecordsMenuAdapter
import com.rubensousa.decorator.ColumnProvider
import com.rubensousa.decorator.GridDividerDecoration

class MeetingRecordsFragment : BaseViewBindingFragment(), FisMeetingMenuDataListener {

    private lateinit var binding: FragmentMeetingRecordsBinding
    private var applyId = ""
    private val menuAdapter by lazy { RecordsMenuAdapter() }

    override fun render(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMeetingRecordsBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun viewDidCreate() {
        super.viewDidCreate()

        initRecyclerView()

        applyId = arguments?.getString("apply_id", "") ?: ""





    }

    private fun initRecyclerView() {
        binding.recyclerView.apply {
            layoutManager = GridLayoutManager(activity, 2)
            adapter = menuAdapter
            addItemDecoration(
                GridDividerDecoration.create(
                    Color.TRANSPARENT,
                    SizeUtils.dp2px(12f),
                    object : ColumnProvider {
                        override fun getNumberOfColumns() = 2
                    })
            )

        }
    }



    override fun setViewListener() {
        super.setViewListener()

        menuAdapter.setOnItemClickListener { _, _, position ->

            val item = menuAdapter.getItem(position) ?: return@setOnItemClickListener

            if (!item.enableStatus()){
                ToastUtils.showShort(item.enableStatusText)
                return@setOnItemClickListener
            }

            /**
             * AUDIO（音频）、VIDEO（视频)、IMAGE(带时间图片上传）、IMAGE_ON（不带时间多图片上传）、RESTAURANT（选择餐厅） 、DEFAULT（默认）LECTURER（讲师列表页）
             * 底部带设置时间的【讲师拍照，餐饮拍照（开始和结束）】
             * 不带时间设置的 多图片上传【会议地点，产品拍照, 外卖单据，票据拍照，门头照片】
             */
            when (item.uploadType) {
                "AUDIO" -> {
                    val i = Intent(activity, RecordAudioActivity::class.java)
                    i.putExtra("apply_id", applyId)
                    i.putExtra("type_id", item.typeId)
                    i.putExtra("title", item.title)
                    i.putExtra("need_gps",item.isNeedGps)
                    startActivity(i)
                }
                "IMAGE", "IMAGE_ON" -> {
                    val i = Intent(activity, RecordPhotoActivity::class.java)
                    i.putExtra("apply_id", applyId)
                    i.putExtra("type_id", item.typeId)
                    i.putExtra("title", item.title)
                    i.putExtra("need_gps",item.isNeedGps)
                    startActivity(i)
                }
                "LECTURER" -> {
                    val i = Intent(activity, LecturerListActivity::class.java)
                    i.putExtra("apply_id", applyId)
                    i.putExtra("type_id", item.typeId)
                    i.putExtra("title", item.title)
                    startActivity(i)
                }
                "SIGNIN" -> {
                    //签到
                    val i = Intent(activity, MeetingSignInActivity::class.java)
                    i.putExtra("apply_id", applyId)
                    i.putExtra("type_id", item.typeId)
                    i.putExtra("title", item.title)
                    startActivity(i)
                }
                else -> {
                }
            }
        }
    }


    override fun onMenuList(list: List<MeetingMenuInfo>) {
        menuAdapter.setData(list)


    }


    companion object {
        fun newInstance(applyId: String = ""): MeetingRecordsFragment {
            val args = Bundle()
            args.putString("apply_id", applyId)
            val fragment = MeetingRecordsFragment()
            fragment.arguments = args
            return fragment
        }
    }


}