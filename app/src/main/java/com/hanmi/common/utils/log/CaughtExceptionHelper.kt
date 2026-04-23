package com.hanmi.common.utils.log

object CaughtExceptionHelper {


    fun trace(t: Throwable, entry: String = "") {
        onCaughtExceptionListener?.let {
            val log = CaughtExceptionLog.create(t, entry)
            it.invoke(log)
        }



    }

    fun trace(t: Throwable, classObj:Any, methodName:String){
        trace(t,classObj.javaClass.simpleName+"::"+methodName)
    }

    private var onCaughtExceptionListener: ((CaughtExceptionLog) -> Unit)? = null

    fun observeCaughtException(block: (CaughtExceptionLog) -> Unit) {
        onCaughtExceptionListener = block
    }
}