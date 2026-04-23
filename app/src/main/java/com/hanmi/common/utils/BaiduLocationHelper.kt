package com.hanmi.common.utils

import android.content.Context
import com.baidu.location.BDAbstractLocationListener
import com.baidu.location.BDLocation
import com.baidu.location.LocationClient
import com.baidu.location.LocationClientOption
import com.baidu.mapapi.model.LatLng
import com.baidu.mapapi.search.core.SearchResult
import com.baidu.mapapi.search.geocode.GeoCodeResult
import com.baidu.mapapi.search.geocode.GeoCoder
import com.baidu.mapapi.search.geocode.OnGetGeoCoderResultListener
import com.baidu.mapapi.search.geocode.ReverseGeoCodeOption
import com.baidu.mapapi.search.geocode.ReverseGeoCodeResult
import com.baidu.mapapi.search.poi.OnGetPoiSearchResultListener
import com.baidu.mapapi.search.poi.PoiDetailResult
import com.baidu.mapapi.search.poi.PoiDetailSearchResult
import com.baidu.mapapi.search.poi.PoiIndoorResult
import com.baidu.mapapi.search.poi.PoiNearbySearchOption
import com.baidu.mapapi.search.poi.PoiResult
import com.baidu.mapapi.search.poi.PoiSearch
import com.hanmi.common.utils.log.CaughtExceptionHelper
import kotlinx.coroutines.isActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException


object BaiduLocationHelper {



    /**
     *  校验经纬度是否有效
     *  @return true: 有效 , false:无效
     */
    fun isValid(latLng: LatLng): Boolean {
        //latitude: 4.9E-324, longitude: 4.9E-324
        if (latLng.latitude == 4.9E-324 || latLng.longitude == 4.9E-324) return false

        if (latLng.latitude == 0.0 || latLng.longitude == 0.0) return false

        return true
    }



    @SuppressWarnings
    suspend fun awaitBaiduLocation(context: Context): BDLocation {
        return suspendCancellableCoroutine {continuation->


            val option = LocationClientOption()
            option.setCoorType("bd09ll")
            option.setLocationPurpose(LocationClientOption.BDLocationPurpose.SignIn)
            var client: LocationClient? = null
            try {
                client = LocationClient(context.applicationContext, option)
            } catch (e: Exception) {
                e.printStackTrace()
                CaughtExceptionHelper.trace(e, BaiduLocationHelper, "awaitBaiduLocation(${context.javaClass.name})")
                if (continuation.context.isActive) {
                    continuation.resume(BDLocation())
                }
            }


            val locListener = object : BDAbstractLocationListener() {
                override fun onReceiveLocation(loc: BDLocation) {


                    if (loc.locType!=161||loc.locType!=61){
                        //定位失败
                        CaughtExceptionHelper.trace(BaiduLocationError("LocType:${loc.locType},LocTypeDesc:${loc.locTypeDescription}"),
                            BaiduLocationHelper, "awaitBaiduLocation(${context.javaClass.name})")
                    }

                    if (continuation.context.isActive) {
                        continuation.resume(loc)
                    }
                    client?.stop()
                    client?.unRegisterLocationListener(this)

                }
                override fun onLocDiagnosticMessage(p0: Int, p1: Int, msg: String?) {
                    super.onLocDiagnosticMessage(p0, p1, msg)
                    println(" 定位错误  p0:$p0,p1:$p1,msg:$msg")
                    /**
                     * Android定位SDK自V7.2版本起，在BDAbstractLocationListener中新增onLocDiagnosticMessage方法 ，
                     * 用于细化定位失败原因，开发者可以根据具体原因从产品角度提示用户进行相关操作，达到定位成功的目的， 也有助于进一步分析定位失败原因。
                     * https://lbsyun.baidu.com/faq/api?title=android-locsdk/guide/addition-func/error-code
                     */
                }


            }

            client?.registerLocationListener(locListener)

          continuation.invokeOnCancellation {
                client?.stop()
                client?.unRegisterLocationListener(locListener)
            }
            client?.start()
        }

    }


    suspend fun awaitReverseGeoCode(latLng: LatLng, radius: Int = 2000): ReverseGeoCodeResult {

        val geoCoder = GeoCoder.newInstance()
        return suspendCancellableCoroutine { continuation ->

            if (geoCoder == null) {
                continuation.resumeWithException(IllegalArgumentException("百度逆地理编码初始化失败!"))
            }
            continuation.invokeOnCancellation {
                geoCoder?.destroy()
            }
            geoCoder.setOnGetGeoCodeResultListener(object : OnGetGeoCoderResultListener {
                override fun onGetGeoCodeResult(result: GeoCodeResult?) {
                }

                override fun onGetReverseGeoCodeResult(reverseGeoCodeResult: ReverseGeoCodeResult?) {
                    if (reverseGeoCodeResult == null || reverseGeoCodeResult.error != SearchResult.ERRORNO.NO_ERROR) {
                        //没有找到检索结果
                        continuation.resume(ReverseGeoCodeResult())
                    } else {
                        continuation.resume(reverseGeoCodeResult)
                    }
                    geoCoder?.destroy()
                }
            })

            val geo = ReverseGeoCodeOption().location(latLng).newVersion(1).radius(radius)
            geoCoder.reverseGeoCode(geo)

        }


    }


    suspend fun awaitPoiSearch(latLng: LatLng, keyword: String, radius: Int = 2000): PoiResult {
        val search = PoiSearch.newInstance() ?: return PoiResult()
        return suspendCancellableCoroutine { continuation ->

            continuation.invokeOnCancellation {
                search.destroy()

            }

            val listener = object : OnGetPoiSearchResultListener {
                override fun onGetPoiResult(poiResult: PoiResult?) {
                    if (poiResult == null) {
                        continuation.resume(PoiResult())
                    } else {
                        continuation.resume(poiResult)
                    }
                    search.destroy()
                }

                override fun onGetPoiDetailResult(poiDetailResult: PoiDetailResult?) {

                }


                override fun onGetPoiDetailResult(poiDetailSearchResult: PoiDetailSearchResult?) {

                }

                override fun onGetPoiIndoorResult(poiIndoorResult: PoiIndoorResult?) {

                }

            }
            search.setOnGetPoiSearchResultListener(listener)
            search.searchNearby(
                PoiNearbySearchOption()
                    .location(latLng)
                    .radius(radius)
                    //支持多个关键字并集检索，不同关键字间以$符号分隔，最多支持10个关键字检索。如:”银行$酒店”
                    .keyword(keyword)
                    .pageCapacity(20)
                    .scope(2)
//                    .sortType(PoiSortType.distance_from_near_to_far)
                    .pageNum(0)
            )

        }
    }
}



class BaiduLocationError(message: String): Exception(message)