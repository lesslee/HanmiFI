package com.hanmi.fis.utils

import android.content.Context
import com.alibaba.sdk.android.vod.upload.VODUploadCallback
import com.alibaba.sdk.android.vod.upload.VODUploadClientImpl
import com.alibaba.sdk.android.vod.upload.model.UploadFileInfo
import com.alibaba.sdk.android.vod.upload.model.VodInfo
import com.alibaba.sdk.android.vod.upload.model.VodUploadResult
import com.alibaba.sdk.android.vod.upload.session.VodHttpClientConfig
import com.aliyun.auth.common.AliyunVodHttpCommon
import com.hanmi.fis.index.record.entity.VodAuthInfo
import kotlinx.coroutines.isActive
import java.io.File
import java.text.DecimalFormat
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

/**
 * 阿里云视频点播，上传视频、音频、图片
 */
object YunVodHelper {

    const val IMAGE = 1000543956
    const val VIDEO = 1000543955
    const val AUDIO = 1000544455


    fun uploadMediaList(
        categoryId: Int,
        context: Context,
        pathList: List<String>,
        accessKeyId: String,
        accessKeySecret: String,
        securityToken: String,
        expiredTime: String,
        callback: VODUploadCallback
    ) {
        val uploader = VODUploadClientImpl(context.applicationContext)
        uploader.init(accessKeyId, accessKeySecret, securityToken, expiredTime, callback)
        pathList.forEach {
            val vodInfo = VodInfo().apply {
                title = getVodMediaTitle(categoryId, it)
                desc = ""
                cateId = categoryId
                coverUrl = ""
                tags = mutableListOf()
                imageType = AliyunVodHttpCommon.ImageType.IMAGETYPE_DEFAULT
            }
            uploader.addFile(it, vodInfo)
        }
        val config = VodHttpClientConfig.Builder().setConnectionTimeout(10 * 1000)
            .setSocketTimeout(10 * 1000).setMaxRetryCount(2).build()
        uploader.setVodHttpClientConfig(config)
        uploader.start()
    }

    fun uploadMedia(
        categoryId: Int,
        context: Context,
        mediaPath: String,
        accessKeyId: String,
        accessKeySecret: String,
        securityToken: String,
        expiredTime: String,
        callback: VODUploadCallback
    ) {

        val uploader = VODUploadClientImpl(context.applicationContext)
        uploader.init(accessKeyId, accessKeySecret, securityToken, expiredTime, callback)

        val vodInfo = VodInfo().apply {
            title = getVodMediaTitle(categoryId, mediaPath)
            desc = ""
            cateId = categoryId
            coverUrl = ""
            tags = mutableListOf()
            imageType = AliyunVodHttpCommon.ImageType.IMAGETYPE_DEFAULT

        }
        val config = VodHttpClientConfig.Builder().setConnectionTimeout(10 * 1000)
            .setSocketTimeout(10 * 1000).setMaxRetryCount(2).build()
        uploader.setVodHttpClientConfig(config)
        uploader.addFile(mediaPath, vodInfo)
        uploader.start()

    }


    private fun getVodMediaTitle(categoryId: Int, mediaPath: String): String {

        val mediaName = File(mediaPath).name
        return when (categoryId) {
            IMAGE -> "图片($mediaName)"
            VIDEO -> "视频($mediaName)"
            AUDIO -> "音频($mediaName)"
            else -> mediaName
        }
    }


    suspend fun awaitUploadMedia(
        context: Context,
        categoryId: Int,
        mediaPath: String,
        auth: VodAuthInfo,
        onProgress: ((progress: Float) -> Unit)? = null
    ): VodUploadResult {
        return suspendCoroutine {
            val uploader = VODUploadClientImpl(context.applicationContext)
            uploader.init(
                auth.accessKeyId,
                auth.accessKeySecret,
                auth.securityToken,
                auth.expiration,
                object :
                    VODUploadCallback() {
                    override fun onUploadFailed(
                        info: UploadFileInfo?,
                        code: String?,
                        message: String?
                    ) {
                        super.onUploadFailed(info, code, message)
                        if (it.context.isActive) {
                            it.resume(VodUploadResult())
                        }
                    }

                    override fun onUploadProgress(
                        info: UploadFileInfo?,
                        uploadedSize: Long,
                        totalSize: Long
                    ) {
                        val progressValue =
                            DecimalFormat("0.0").format((uploadedSize.toDouble() / totalSize))
                        val progress = progressValue.toFloat()
                        onProgress?.invoke(progress)
                    }

                    override fun onUploadSucceed(info: UploadFileInfo?, result: VodUploadResult) {
                        super.onUploadSucceed(info, result)
                        if (it.context.isActive) {
                            it.resume(result)
                        }
                    }
                })

            val vodInfo = VodInfo().apply {
                title = getVodMediaTitle(categoryId, mediaPath)
                desc = ""
                cateId = categoryId
                coverUrl = "default"
                tags = mutableListOf()
                imageType = AliyunVodHttpCommon.ImageType.IMAGETYPE_DEFAULT
            }
            uploader.addFile(mediaPath, vodInfo)
            uploader.start()
        }


    }

}