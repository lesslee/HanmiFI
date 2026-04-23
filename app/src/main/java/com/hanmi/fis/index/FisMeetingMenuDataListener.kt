package com.hanmi.fis.index

import com.hanmi.fis.index.entity.MeetingMenuInfo

interface FisMeetingMenuDataListener {



    fun onMenuList(list:List<MeetingMenuInfo>)
}