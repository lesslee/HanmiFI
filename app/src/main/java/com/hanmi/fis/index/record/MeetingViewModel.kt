package com.hanmi.fis.index.record

import androidx.lifecycle.ViewModel
import com.hanmi.common.net.ResponseResult
import com.hanmi.common.net.retrofit
import com.hanmi.fis.index.record.entity.VodAuthInfo

class MeetingViewModel: ViewModel() {





    suspend fun getAliVodToken(): ResponseResult<VodAuthInfo> {
       return retrofit.getDefaultService().getAliYunAuthInfo()
    }

    //上传会议地点照片
    fun uploadMeetingLocationImages(){

    }

}