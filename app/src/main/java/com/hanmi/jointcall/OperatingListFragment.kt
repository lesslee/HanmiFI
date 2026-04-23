package com.hanmi.jointcall

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.FragmentJointCallListBinding
import com.blankj.utilcode.util.SizeUtils
import com.hanmi.common.base.BaseViewBindingFragment
import com.hanmi.jointcall.adapter.JointCallListAdapter
import com.rubensousa.decorator.LinearDividerDecoration

/**
 * 运营费
 */
class OperatingListFragment : BaseViewBindingFragment() {

    private lateinit var binding: FragmentJointCallListBinding
    private val jointCallAdapter by lazy { JointCallListAdapter() }

    private var page = 1


    override fun render(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentJointCallListBinding.inflate(inflater, container, false)
        return binding.root

    }


    override fun viewDidCreate() {
        super.viewDidCreate()

        recyclerViewAndAdapterSetting()




    }


    private fun recyclerViewAndAdapterSetting() {

        jointCallAdapter.isStateViewEnable = true
        jointCallAdapter.setStateViewLayout(
            requireContext(),
            R.layout.list_empty_content
        )


        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(activity)
            adapter = jointCallAdapter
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
        super.setViewListener()
        binding.refreshLayout.autoRefresh()

        jointCallAdapter.setOnItemClickListener { _, _, position ->
            val item = jointCallAdapter.getItem(position) ?: return@setOnItemClickListener


            startActivity(Intent(activity, JointCallPhotoActivity::class.java))

        }

        /* jointCallAdapter.addOnItemChildClickListener(R.id.take_photo){_, _, position ->

         }*/





        binding.refreshLayout.setOnRefreshListener {

            page = 1
            //getFisMeetingList(status, page)
        }

        binding.refreshLayout.setOnLoadMoreListener {

            // getFisMeetingList(status, page)
        }
    }



    companion object {
        fun newInstance(status: String): OperatingListFragment {
            val args = Bundle()
            args.putString("status", status)
            val fragment = OperatingListFragment()
            fragment.arguments = args
            return fragment
        }
    }


}