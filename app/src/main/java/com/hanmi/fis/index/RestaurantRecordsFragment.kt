package com.hanmi.fis.index

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isGone
import androidx.recyclerview.widget.GridLayoutManager
import com.bjhanmiit.MO.databinding.FragmentRestaurantRecordsBinding
import com.blankj.utilcode.util.SizeUtils
import com.blankj.utilcode.util.ToastUtils
import com.hanmi.common.base.BaseViewBindingFragment
import com.hanmi.fis.index.entity.MeetingMenuInfo
import com.hanmi.fis.index.record.RecordPhotoActivity
import com.hanmi.mos.work.adapter.RecordsMenuAdapter
import com.rubensousa.decorator.ColumnProvider
import com.rubensousa.decorator.GridDividerDecoration
import okhttp3.internal.filterList

class RestaurantRecordsFragment : BaseViewBindingFragment(), FisMeetingMenuDataListener {

    private lateinit var binding: FragmentRestaurantRecordsBinding

    private val menuAdapter by lazy { RecordsMenuAdapter() }

    private var applyId = ""

    private var menuIndex = 0//到店：0，外卖：1


    override fun render(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = FragmentRestaurantRecordsBinding.inflate(inflater, container, false)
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
            if (!item.enableStatus()) {
                ToastUtils.showShort(item.enableStatusText)
                return@setOnItemClickListener
            }

            when (item.uploadType) {
                "IMAGE", "IMAGE_ON" -> {

                    val i = Intent(activity, RecordPhotoActivity::class.java)
                    i.putExtra("apply_id", applyId)
                    i.putExtra("type_id", item.typeId)
                    i.putExtra("title", item.title)
                    i.putExtra("need_gps",item.isNeedGps)
                    startActivity(i)
                }



                else -> {

                }
            }

        }

        binding.radioGroupView.setOnItemSelectedListener { index, item ->
            menuIndex = index
            menuAdapter.setData(item.dataList)

        }

    }

    override fun onMenuList(list: List<MeetingMenuInfo>) {
//        binding.radioGroupView.setData(list)
//        if (list.isNotEmpty()) {
//            binding.radioGroupView.checkedItem(menuIndex)
//            menuAdapter.setData(list[menuIndex].dataList)
//        }


        val tabList = list.filterList { isTab }
        if (tabList.isEmpty()){

            menuAdapter.setData(list)
        }else{

            binding.radioGroupView.setData(tabList)
            binding.radioGroupView.checkedItem(menuIndex)
            menuAdapter.setData(tabList[menuIndex].dataList)
        }


        binding.radioGroupView.isGone = tabList.isEmpty()








    }


    companion object {
        fun newInstance(applyId: String = ""): RestaurantRecordsFragment {
            val args = Bundle()
            args.putString("apply_id", applyId)
            val fragment = RestaurantRecordsFragment()
            fragment.arguments = args
            return fragment
        }
    }


}