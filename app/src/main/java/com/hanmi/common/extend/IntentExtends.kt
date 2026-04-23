package com.hanmi.common.extend

import android.content.Intent
import android.os.Build
import android.os.Parcelable

import java.io.Serializable


fun <T: Serializable> Intent.getSerializableExtraObject(name:String, clazz:Class<T>):T?{
    return if (Build.VERSION.SDK_INT>=33){
        getSerializableExtra(name,clazz)
    }else{
        @Suppress("DEPRECATION", "UNCHECKED_CAST")
        getSerializableExtra(name) as T?

    }

}

fun Intent.getStringExtraValue(name: String):String{
    return getStringExtra(name)?:""
}

@Suppress("DEPRECATION")
fun <T:Parcelable> Intent.getParcelableData(name: String, clazz:Class<T>):T?{
    return if (Build.VERSION.SDK_INT>=33) {
        getParcelableExtra(name, clazz)
    }else{
        getParcelableExtra(name) as T?
    }
}