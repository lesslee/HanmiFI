package com.hanmi.fis.widgets.camerax

import android.net.Uri

interface VideoCaptureListener {
    fun onCaptureStart(){}
    fun onCaptureSuccess(uri: Uri){}
    fun onCaptureFail(cause:Throwable?){}
}