package com.hanmi.login

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class FragmentListAdapter(
    fragmentActivity: FragmentActivity,
    dataList: List<Fragment> = emptyList()
) :
    FragmentStateAdapter(fragmentActivity) {

    private val list = mutableListOf<Fragment>()

    init {
        list.addAll(dataList)

    }


    fun setList(list: List<Fragment>) {
        this.list.clear()
        this.list.addAll(list)
        notifyDataSetChanged()
    }

    fun getFragment(position:Int):Fragment{
       return list[position]
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun createFragment(position: Int): Fragment {
        return list[position]
    }
}



