package com.hanmi.common.net

import com.bjhanmiit.MO.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.util.concurrent.TimeUnit




//异常查看页面
//https://mo.mamiaimall.com/AndroidErr


object retrofit {

    //val hostUrl= BuildConfig.releaseHostUrl
    val hostUrl=if (BuildConfig.DEBUG) BuildConfig.debugHostUrl else BuildConfig.releaseHostUrl

    val httpClient:OkHttpClient
        get() {
           return OkHttpClient.Builder().retryOnConnectionFailure(true)
                .connectTimeout(30, TimeUnit.SECONDS)
               .readTimeout(30,TimeUnit.SECONDS)

                .addInterceptor(HttpLoggingInterceptor().apply {
                    setLevel(
                        HttpLoggingInterceptor.Level.BODY
                    )
                })
                .addInterceptor(HeaderTokenInterceptor())
                .build()
        }

     val retrofitClient: Retrofit
        get() {

            return Retrofit.Builder().client(httpClient).baseUrl(hostUrl)
                .addConverterFactory(ScalarsConverterFactory.create())
                .addConverterFactory(GsonConverterFactory.create()).build()
        }


    fun <T> create(service: Class<T>): T {
        return retrofitClient.create(service)
    }


    fun <T> create(newBaseUrl: String, service: Class<T>): T {
        val httpClient = OkHttpClient.Builder().retryOnConnectionFailure(true)
            .connectTimeout(10, TimeUnit.SECONDS)
            .build()
        return Retrofit.Builder().client(httpClient).baseUrl(newBaseUrl).addConverterFactory(
            GsonConverterFactory.create()
        ).build().create(service)
    }

    fun getDefaultService(): ApiService {
        return create(ApiService::class.java)
    }

}







