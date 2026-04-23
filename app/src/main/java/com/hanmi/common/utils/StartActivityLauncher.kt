package com.hanmi.common.utils

import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.ActivityResultCaller
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContract
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException


class StartActivityLauncher<I, O>(
    caller: ActivityResultCaller,
    contract: ActivityResultContract<I, O>
) {

    private var resultCallback: ActivityResultCallback<O>? = null
    private var activityLauncher: ActivityResultLauncher<I> =
        caller.registerForActivityResult(contract) {
            resultCallback?.onActivityResult(it)
        }


    fun launch(input: I, callback: ActivityResultCallback<O>) {
        resultCallback = callback
        activityLauncher.launch(input)

    }

    suspend fun awaitLaunch(input: I): O {
        return suspendCancellableCoroutine { continuation ->
            launch(input) {

                if (continuation.isActive) {
                    if (it != null) {
                        continuation.resume(it)
                    } else {
                        continuation.resumeWithException(IllegalArgumentException("无效照片"))
                    }
                }

            }
        }
    }




    /* fun launchAsFlow(input: I): Flow<O> {
         return callbackFlow {
             this@StartActivityLauncher.launch(input){
                 trySend(it)
             }
         }
     }*/


}