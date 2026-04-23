package com.hanmi.mos.work

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

import com.hanmi.common.base.BaseViewBindingFragment
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.FragmentWorkListBinding
import com.chad.library.adapter4.util.addOnDebouncedChildClick
import com.hanmi.fis.index.RecordsActivity
import com.hanmi.mos.work.adapter.TaskListAdapter

class WorkFragment: BaseViewBindingFragment() {

    private lateinit var binding: FragmentWorkListBinding
    private val taskListAdapter by lazy { TaskListAdapter() }

    override fun render(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding=FragmentWorkListBinding.inflate(inflater,container,false)
        return binding.root

    }


    override fun viewDidCreate() {
        super.viewDidCreate()


    }

    override fun setViewListener() {
        super.setViewListener()

    }






}