package com.hanmi.common.utils


import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.blankj.utilcode.util.ImageUtils
import com.blankj.utilcode.util.SizeUtils
import com.hanmi.common.utils.log.CaughtExceptionHelper
import com.luban.compress.Luban
import com.luban.compress.OnCompressListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.isActive
import java.io.File
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine


object ImageHelper {

     fun getImageUri(context: Context): Uri {
        val imageCachePath = getImageCachePath(context)
        val imageFile = File(imageCachePath, "IMG_${formatDate()}.jpg")
        return FileProvider.getUriForFile(context, "com.bjhanmiit.MO.FileProvider", imageFile)
            ?: Uri.EMPTY
    }



     fun getImageCachePath(context: Context): String {
        val imageCachePath = File(context.cacheDir, "mo_images")
        imageCachePath.mkdirs()
        return imageCachePath.absolutePath
    }

     fun formatDate(): String {
        val sdf = SimpleDateFormat("yyyy_MM_dd_HH_mm_ss", Locale.getDefault())
        return sdf.format(Date())
    }



    suspend fun awaitCompressImage(context: Context, uri: Uri?): String {
        val imageUri = uri ?: Uri.EMPTY
        return suspendCoroutine {
            //只能resume一次
            if (imageUri.toString().isEmpty() && it.context.isActive) {
                it.resume("")
                return@suspendCoroutine
            }

            Luban.with(context).ignoreBy(500).load(uri)
                .setCompressListener(object : OnCompressListener {
                    override fun onStart() {
                    }

                    override fun onSuccess(file: File?) {

                        if (file != null && file.exists()) {
                            it.resume(file.absolutePath)
                        } else {
                            it.resume(imageUri.toString())
                        }
                    }

                    override fun onError(e: Throwable?) {
                        e?.printStackTrace()
                        e?.let { CaughtExceptionHelper.trace(e,ImageHelper,"awaitCompressImage(context,$uri)") }
                        it.resume(imageUri.toString())
                    }
                }).launch()
        }

    }


    fun compressImageAsFlow(context: Context, uri: Uri?): Flow<String> {
        return callbackFlow {
            if (uri == null || uri.toString().isEmpty()) {
                trySend("")
                close()
            }
            Luban.with(context).ignoreBy(500).load(uri)
                .setCompressListener(object : OnCompressListener {
                    override fun onStart() {
                    }

                    override fun onSuccess(file: File?) {

                        if (file != null && file.exists()) {
                            trySend(file.absolutePath)
                            close()

                        } else {
                            trySend(uri!!.toString())
                            close()
                        }
                    }

                    override fun onError(e: Throwable?) {
                        e?.printStackTrace()
                        trySend(uri!!.toString())
                        close(e)
                    }
                }).launch()
            awaitClose {

            }
        }
    }

    fun addWatermark(
        context: Context, imagePath: String, watermark: String,
        offset: Offset = Offset(0F, 0F), outputPath: String
    ): String {
        try {

            var imageUri = imagePath.toUri()//包含content和绝对路径，需要把绝对路径转成
            if (imageUri.scheme == null) {
                imageUri = Uri.parse("file://${imagePath}")
            }

            val bmp = context.contentResolver.openInputStream(imageUri).use { imageInput ->
                ImageUtils.getBitmap(imageInput)
            }

            val watermarkBmp = ImageUtils.addTextWatermark(
                bmp, watermark,
                SizeUtils.sp2px(20f).toFloat(),
                Color.RED, offset.x, offset.y, true
            )
            val result = ImageUtils.save(watermarkBmp, outputPath, Bitmap.CompressFormat.JPEG)
            return if (result) {
                outputPath
            } else {
                imagePath
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return imagePath
        }
    }


    fun addWatermarkAsFlow(
        imagePath: String,
        imageInput: InputStream?,
        watermark: String,
        offset: Offset = Offset(0F, 0F),
        outputPath: String
    ): Flow<String> {

//        val bmp = ImageUtils.getBitmap(imagePath)
        val bmp = ImageUtils.getBitmap(imageInput)



        return flow {

            val watermarkBmp = ImageUtils.addTextWatermark(
                bmp, watermark,
                SizeUtils.sp2px(20f).toFloat(),
                Color.RED, offset.x, offset.y, true
            )
            val result = ImageUtils.save(watermarkBmp, outputPath, Bitmap.CompressFormat.JPEG)

            if (result) {
                emit(outputPath)
            } else {

                emit(imagePath)

            }
        }


    }

}