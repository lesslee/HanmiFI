package com.hanmi.common.utils



import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.hanmi.login.entity.UserInfo
import com.tencent.mmkv.MMKV

object LocalStorage {

    val gson: Gson by lazy { Gson() }


    fun <T> put(key: String, value: T?):Boolean {
        value?.let {
            val jsonStr = gson.toJson(it)
          return  MMKV.defaultMMKV().encode(key, jsonStr)
        }

        return false

    }
    fun getUserId():String{
      return  get<UserInfo>("user_info")?.userId?:""
    }






    fun mmkv():MMKV{
        return MMKV.defaultMMKV()
    }
    fun mmkvWithId(id:String):MMKV{
        return MMKV.mmkvWithID(id)
    }

    fun putString(key: String,value:String){
        MMKV.defaultMMKV().encode(key,value)
    }

    fun getString(key: String,default:String=""):String{
        return MMKV.defaultMMKV().getString(key,default)?:""
    }

    fun getBoolean(key:String,default: Boolean=false):Boolean{
        return MMKV.defaultMMKV().getBoolean(key,default)
    }

    fun putBoolean(key:String,value: Boolean){
         MMKV.defaultMMKV().putBoolean(key,value)
    }

    fun removeString(key:String){
        MMKV.defaultMMKV().remove(key)
    }

    inline fun <reified T : Any> get(key: String, default: T? = null): T? {

        val jsonStr = MMKV.defaultMMKV().decodeString(key)
        return jsonStr?.let { jsonToObject(it) } ?: return default


    }

    inline fun <reified T : Any> jsonToObject(json: String): T? {


        val type = object : TypeToken<T>() {}.type
        return gson.fromJson(json, type)

    }

    fun putToken(token: String) {
        MMKV.defaultMMKV().encode("token", token)
    }

    fun getToken(): String {
        return MMKV.defaultMMKV().decodeString("token") ?: ""
    }

    fun removeToken(){
        MMKV.defaultMMKV().remove("token")
    }





}




