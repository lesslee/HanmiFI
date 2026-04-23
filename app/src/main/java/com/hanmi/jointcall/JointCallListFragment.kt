package com.hanmi.jointcall

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.FragmentJointCallListBinding
import com.blankj.utilcode.util.SizeUtils
import com.hanmi.common.base.BaseViewBindingFragment
import com.hanmi.common.extend.afterTextChangedFlow
import com.hanmi.common.net.await
import com.hanmi.common.net.retrofit
import com.hanmi.common.net.spawnScope
import com.hanmi.fis.index.record.RecordPhotoActivity
import com.hanmi.jointcall.adapter.JointCallListAdapter
import com.rubensousa.decorator.LinearDividerDecoration
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach


/**
 * 协访/答谢
 */
class JointCallListFragment : BaseViewBindingFragment() {

    private lateinit var binding: FragmentJointCallListBinding
    private val jointCallAdapter by lazy { JointCallListAdapter() }

    private var page = 1

    private var status="" //1,2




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

        status=arguments?.getString("status")?:""


        keywordSearch()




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



        jointCallAdapter.addOnItemChildClickListener(R.id.take_photo){_, _, position ->
            val item = jointCallAdapter.getItem(position) ?: return@addOnItemChildClickListener
            val i = Intent(activity, RecordPhotoActivity::class.java)
            i.putExtra("apply_id", item.applyId)
            i.putExtra("type_id", item.typeId)
            i.putExtra("title", item.title)
            startActivity(i)
         }




        binding.refreshLayout.setOnRefreshListener {
            page = 1
            val keyword=binding.keyword.text.toString().trim()
            getJointCallList(status,keyword, page)
        }

        binding.refreshLayout.setOnLoadMoreListener {

            val keyword=binding.keyword.text.toString().trim()
            getJointCallList(status,keyword, page)
        }
    }



    @OptIn(FlowPreview::class)
    private fun keywordSearch(){

            binding.keyword.afterTextChangedFlow().debounce(500)
                .onEach {
                    page=1
                    getJointCallList(status,it,page)
                }
                .launchIn(lifecycleScope)

    }


    private fun getJointCallList(status: String,keyword:String, page: Int, dialog: Boolean = false) {
        spawnScope(dialog = dialog, onComplete = {
            binding.refreshLayout.apply {
                finishRefresh()
                finishLoadMore()
            }
        }) {
            val res = await { retrofit.getDefaultService().getJointCallList(status,keyword,page) }


            if (res.ok()) {
                if (page == 1) {
                    jointCallAdapter.clearAll()
                }
                jointCallAdapter.addList(res.data)
                this.page++
            }

            binding.refreshLayout.apply {
                finishRefresh()
                finishLoadMore()
            }
        }
    }


    companion object {
        fun newInstance(status: String): JointCallListFragment {
            val args = Bundle()
            args.putString("status", status)
            val fragment = JointCallListFragment()
            fragment.arguments = args
            return fragment
        }
    }


}