package com.hanmi.common.net


import android.graphics.Color
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.lifecycleScope
import com.blankj.utilcode.util.ToastUtils
import com.hanmi.common.utils.log.CaughtExceptionHelper
import com.kongzue.dialogx.dialogs.WaitDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlin.coroutines.cancellation.CancellationException


suspend fun <T> await(block: suspend () -> T): T {
    return withContext(Dispatchers.IO) {
            block()
    }
}


suspend fun <T> asyncMy(block: suspend () -> T): Result<T>{
    try {
     val res=   withContext(Dispatchers.IO){
            block()
        }
        return Result.success(res)
    }catch (e: Exception){

        return Result.failure(e)
    }
}

fun FragmentActivity.spawnScope(
    dialog: Boolean = true,
    dialogTips: String = "Loading...",
    onComplete: (() -> Unit)? = null,
    onError: (() -> Unit)? = null,
    block: suspend () -> Unit
) {

    lifecycleScope.launch {

        try {
            if (dialog) {
                //WaitDialog 如果不传context参数，会从Activity栈顶的获取context，如果频繁打开Activity，可能导致栈顶context获取失败。
                WaitDialog.show(this@spawnScope, dialogTips).setMaskColor(Color.TRANSPARENT)
                //println("${this},显示loading")
            }
            block()
        }catch (e: CancellationException){
            println("协程job取消")
            e.printStackTrace()
        }
        catch (e: Exception) {
            e.printStackTrace()

            CaughtExceptionHelper.trace(e, this@spawnScope, "spawnScope()")
            val errStr = convertExceptionToString(e)
//            Toast.makeText(this@spawnScope, errStr, Toast.LENGTH_LONG).show()
            ToastUtils.showLong(errStr)
            onError?.invoke()
        } finally {
            onComplete?.invoke()
            if (dialog) {
                WaitDialog.dismiss(this@spawnScope)
                //println("${this},隐藏loading")
            }
        }
    }.invokeOnCompletion {
        if (dialog) {
            WaitDialog.dismiss()
        }
    }
}

fun Fragment.spawnScope(
    dialog: Boolean = true,
    onComplete: (() -> Unit)? = null,
    block: suspend () -> Unit
) {
    lifecycleScope.launch {
        val loadingDialog = if (dialog) WaitDialog.setMessage("loading...")
            .setMaskColor(Color.TRANSPARENT) else null
        try {
            loadingDialog?.show(activity)
            block()
        } catch (e: Exception) {
            e.printStackTrace()
            CaughtExceptionHelper.trace(e, this@spawnScope, "spawnScope()")
            val errStr = convertExceptionToString(e)
            ToastUtils.showLong(errStr)
            /* if (activity != null) {
                 val errStr = convertExceptionToString(e)
                 Toast.makeText(activity, errStr, Toast.LENGTH_LONG).show()
                 ToastUtils.showLong(errStr)
             }*/
        } finally {
            onComplete?.invoke()
            loadingDialog?.doDismiss()
        }
    }
}

fun View.spawnScope(
    lifecycle: Lifecycle,
    dialog: Boolean = true,
    onComplete: (() -> Unit)? = null,
    block: suspend () -> Unit
) {
    lifecycle.coroutineScope.launch {
        val loadingDialog = if (dialog) WaitDialog.setMessage("loading...")
            .setMaskColor(Color.TRANSPARENT) else null
        try {
            loadingDialog?.show()
            block()
        } catch (e: Exception) {
            e.printStackTrace()
            CaughtExceptionHelper.trace(e, this@spawnScope, "spawnScope()")
            /*if (context != null) {
                val errStr = convertExceptionToString(e)
                Toast.makeText(context, errStr, Toast.LENGTH_LONG).show()
            }*/
            val errStr = convertExceptionToString(e)
            ToastUtils.showLong(errStr)
        } finally {
            onComplete?.invoke()
            loadingDialog?.doDismiss()
        }
    }
}


fun convertExceptionToString(e: Exception): String {

    return when (e) {
        is UnknownHostException -> "当前网络不可用，请检查你的网络或稍后重试"
        is SocketException, is SocketTimeoutException -> "当前网络不可用，请检查你的网络或稍后重试"
        is HttpException -> "服务器故障，请稍后使用"
        else -> e.message ?: ""
    }
}


