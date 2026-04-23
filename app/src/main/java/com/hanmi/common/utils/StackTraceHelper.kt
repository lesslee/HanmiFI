package com.hanmi.common.utils

import java.io.PrintWriter
import java.io.StringWriter

/**
 * try catch的异常堆栈信息工具类
 */
object StackTraceHelper {


    fun traceToString(t: Throwable): String {

        try {
            val sw = StringWriter()
            PrintWriter(sw).use {
                t.printStackTrace(it)
            }
            return sw.toString()
        } catch (e: Exception) {
            e.printStackTrace()
            return "StackTraceHelper 获取异常堆栈信息过程中发生错误:\n${getStackTraceElement(e)}"
        }

    }


    private fun getStackTraceElement(t: Throwable): String {

        try {
            val sb = StringBuffer()
            sb.append("${t.javaClass.name}:${t.message}\n")
            t.stackTrace.forEach {
                sb.append("${it}\n")
            }
            t.cause?.let {
                sb.append("Cause by:${it.message}")
            }
            return sb.toString()
        } catch (e: Exception) {
            e.printStackTrace()
            return ""
        }


    }
}


