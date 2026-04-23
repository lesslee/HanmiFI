package com.hanmi.common.utils

import android.content.Context
import android.location.LocationManager

object GpsHelper {


    fun getGpsOpenStatus(context: Context): Boolean {
        val lm = context.getSystemService(LocationManager::class.java)
        val isOpen = lm.isProviderEnabled(LocationManager.GPS_PROVIDER)
        return isOpen

    }

    fun checkGpsOpenStatus(context: Context, block: (openStatus: Boolean) -> Unit) {
        block.invoke(getGpsOpenStatus(context))
    }

    fun checkGpsOpened(context: Context, block: () -> Unit) {
        if (!getGpsOpenStatus(context)) block()
    }
}