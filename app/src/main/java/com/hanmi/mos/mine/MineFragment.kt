package com.hanmi.mos.mine

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.hanmi.common.base.BaseViewBindingFragment
import com.bjhanmiit.MO.databinding.FragmentMineBinding
import com.hanmi.mos.index.adapter.MeetingListAdapter

class MineFragment: BaseViewBindingFragment() {

    private lateinit var binding:FragmentMineBinding
    private val meetingListAdapter by lazy { MeetingListAdapter() }

    override fun render(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding=FragmentMineBinding.inflate(inflater,container,false)
        return binding.root

    }


    override fun viewDidCreate() {
        super.viewDidCreate()

        binding.messageView.getDotView().text="3"

    }




}