package com.hanmi.fis.index.record

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alibaba.sdk.android.vod.upload.VODUploadCallback
import com.alibaba.sdk.android.vod.upload.model.UploadFileInfo
import com.alibaba.sdk.android.vod.upload.model.VodUploadResult
import com.blankj.utilcode.util.ToastUtils
import com.hanmi.common.net.ResponseResult
import com.hanmi.common.net.convertExceptionToString
import com.hanmi.common.net.await
import com.hanmi.common.net.retrofit
import com.hanmi.fis.index.record.entity.MeetingRecordInfo
import com.hanmi.fis.utils.YunVodHelper
import com.kongzue.dialogx.dialogs.WaitDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.zibin.luban.Luban
import top.zibin.luban.OnNewCompressListener
import java.io.File
import java.text.DecimalFormat


class VodViewModel : ViewModel() {


    fun compressImage(context: Context, path: String, block: (compressedPath: String) -> Unit) {
        Luban.with(context).ignoreBy(500).load(path)
            .setCompressListener(object : OnNewCompressListener {
                override fun onStart() {
                    WaitDialog.show("")
                }

                override fun onSuccess(source: String?, compressFile: File?) {
                    if (compressFile == null) {
                        block(path)
                    } else {
                        block(compressFile.absolutePath)
                    }

                    WaitDialog.dismiss()

                }

                override fun onError(source: String?, e: Throwable?) {
                    WaitDialog.dismiss()
                    e?.printStackTrace()
                    block(path)
                }

            }).launch()
    }


    //将上传阿里服务器的图片信息更新到自己服务器
     fun updateMediaInfoAsFlow(applyId: String, typeId: String, mediaUrl: String,lecturerId:String):Flow<ResponseResult<MeetingRecordInfo>> {

            return flow {
             val res=   retrofit.getDefaultService().uploadMediaInfo(applyId=applyId, typeId=typeId, mediaUrl=mediaUrl,lecturerId=lecturerId)
                emit(res)
            }


    }

    fun uploadMediaToAliYunAsFlow(context: Context,categoryId: Int, mediaPath: String):Flow<VodUploadResult>{
       return callbackFlow{



           uploadMediaToAliYun(context,categoryId,mediaPath, onFailed = {info, code, message ->

                trySend(VodUploadResult())
               close()

           }, onSuccess = {info, result ->

              trySend(result)
               close()
           })



           awaitClose {

           }
       }
    }





    //上传图片到阿里云服务器
    fun uploadMediaToAliYun(
        context: Context, categoryId: Int, mediaPath: String,
        onFailed: (info: UploadFileInfo, code: String, message: String) -> Unit,
        onSuccess: (info: UploadFileInfo, result: VodUploadResult) -> Unit
    ) {


        viewModelScope.launch {

            try {

                val res = await { retrofit.getDefaultService().getAliYunAuthInfo() }
                if (res.ok()) {
                    res.data?.let { auth ->
                        WaitDialog.show("开始上传")
                        YunVodHelper.uploadMedia(
                            categoryId,
                            context,
                            mediaPath,
                            auth.accessKeyId,
                            auth.accessKeySecret,
                            auth.securityToken,
                            auth.expiration,
                            SimpleVodUploadCallback(onFailed, onSuccess)
                        )
                    }

                } else {
                    ToastUtils.showShort(res.msg)
                }

            }catch (e:Exception){
              val msg=  convertExceptionToString(e)
               ToastUtils.showLong(msg)
            }


        }


    }




    private inner class SimpleVodUploadCallback(
        private val onFailed: (info: UploadFileInfo, code: String, message: String) -> Unit,
        private val onSuccess: (info: UploadFileInfo, result: VodUploadResult) -> Unit
    ) : VODUploadCallback() {


        override fun onUploadStarted(uploadFileInfo: UploadFileInfo) {
            super.onUploadStarted(uploadFileInfo)
            println("是否收到开始上传回调")

        }


        override fun onUploadProgress(info: UploadFileInfo, uploadedSize: Long, totalSize: Long) {
            super.onUploadProgress(info, uploadedSize, totalSize)

            viewModelScope.launch {
                withContext(Dispatchers.Main) {
                    val progressValue =
                        DecimalFormat("0.0").format((uploadedSize.toDouble() / totalSize))
                    val progress = progressValue.toFloat()
                    WaitDialog.show("上传进度${(progress * 100).toInt()}%", progress)
                }

            }

        }

        override fun onUploadSucceed(info: UploadFileInfo, result: VodUploadResult) {
            super.onUploadSucceed(info, result)

            viewModelScope.launch {
                withContext(Dispatchers.Main) {
                    val imageUrl = result.imageUrl ?: ""
                    println("video_id:${result.videoid},url:${result.imageUrl}")
//                    uploadMediaInfo(applyId, typeId, imageUrl)

                    onSuccess(info, result)

                }
            }


        }

        override fun onUploadFailed(info: UploadFileInfo, code: String, message: String) {
            super.onUploadFailed(info, code, message)

            viewModelScope.launch {
                withContext(Dispatchers.Main) {
                    println("上传阿里服务器失败,code:$code,msg:$message")
                    WaitDialog.dismiss()
                    onFailed(info, code, message)
                }
            }

        }
    }

}