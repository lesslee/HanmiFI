package com.hanmi.fis.widgets.camerax

interface CameraCallBack {

    fun ratioCallBack(ratio:Int?)
    fun takePictureStatus(success:Boolean,msg:String)
}