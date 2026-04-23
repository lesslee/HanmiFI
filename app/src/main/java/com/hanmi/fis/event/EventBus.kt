package com.hanmi.fis.event

import com.baidu.location.Poi
import com.hanmi.fis.index.entity.FisMeetingInfo


/**
 * 继续会议事件
 */
 class MeetingRestartEvent

/**
 * 结束会议事件
 */
data class MeetingEndedEvent(val meeting: FisMeetingInfo,val index:Int=-1)


data class BaiduPoiListEvent(val city:String,val data:List<Poi>)