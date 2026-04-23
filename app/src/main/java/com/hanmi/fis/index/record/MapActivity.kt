package com.hanmi.fis.index.record

import android.Manifest
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.updateLayoutParams
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.baidu.location.BDAbstractLocationListener
import com.baidu.location.BDLocation
import com.baidu.location.LocationClient
import com.baidu.location.LocationClientOption
import com.baidu.mapapi.map.BitmapDescriptorFactory
import com.baidu.mapapi.map.MapStatusUpdateFactory
import com.baidu.mapapi.map.MyLocationConfiguration
import com.baidu.mapapi.map.MyLocationData
import com.baidu.mapapi.model.LatLng
import com.baidu.mapapi.search.core.PoiInfo
import com.baidu.mapapi.search.core.SearchResult
import com.baidu.mapapi.search.geocode.GeoCodeResult
import com.baidu.mapapi.search.geocode.GeoCoder
import com.baidu.mapapi.search.geocode.OnGetGeoCoderResultListener
import com.baidu.mapapi.search.geocode.ReverseGeoCodeOption
import com.baidu.mapapi.search.geocode.ReverseGeoCodeResult
import com.bjhanmiit.MO.databinding.ActivityMapBinding
import com.blankj.utilcode.util.KeyboardUtils
import com.blankj.utilcode.util.ToastUtils
import com.hanmi.common.base.BaseViewBindingActivity
import com.hanmi.common.extend.afterTextChangedFlow
import com.hanmi.common.net.spawnScope
import com.hanmi.common.utils.BaiduLocationHelper
import com.hanmi.common.utils.DialogXUtils
import com.hanmi.common.utils.GpsHelper
import com.hanmi.common.utils.StartActivityLauncher
import com.hanmi.fis.index.record.adapter.BaiduLocationAdapter
import com.hjq.permissions.OnPermissionCallback
import com.hjq.permissions.XXPermissions
import com.qmuiteam.qmui.kotlin.onClick
import com.rubensousa.decorator.LinearDividerDecoration
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class MapActivity : BaseViewBindingActivity() {

    private lateinit var binding: ActivityMapBinding
    private val addressAdapter by lazy { BaiduLocationAdapter() }
    private lateinit var locationClient: LocationClient
    private val activityLauncher =
        StartActivityLauncher(this, ActivityResultContracts.StartActivityForResult())

    private var geoCoder: GeoCoder? = null


    private var currentLocationUpdate = false
    override fun render(savedInstanceState: Bundle?): View {
        binding = ActivityMapBinding.inflate(layoutInflater)
        return binding.root
    }


    override fun viewDidCreate() {
        super.viewDidCreate()


        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MapActivity)
            adapter = addressAdapter
            addItemDecoration(LinearDividerDecoration.create(Color.parseColor("#D8D8D8"), 1))
        }

        checkGpsOpened {
            requestGpsPermission {
                baiduMapLocation()
            }
        }





    }

    private fun checkGpsOpened(block: (() -> Unit)? = null) {
        val openStatus = GpsHelper.getGpsOpenStatus(this)
        if (openStatus) {
            block?.invoke()
        } else {
            DialogXUtils.showMessageDialog("打开定位服务来获取周围的位置信息", "确定", "取消", {
                val i = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                activityLauncher.launch(i) {
                    checkGpsOpened()
                    block?.invoke()
                }
            }, { finish() })

        }
    }

    private fun baiduMapLocation() {

        val option = LocationClientOption().apply {
            openGps = true
            setCoorType("bd09ll")
            setScanSpan(3000)
            setIsNeedAddress(true)
            this.isOpenGnss = true
            locationMode = LocationClientOption.LocationMode.Hight_Accuracy

        }
        locationClient = LocationClient(this, option)
        locationClient.registerLocationListener(MyLocationListener())


        binding.mapView.map.apply {
            isMyLocationEnabled = true
            setCompassEnable(false)


            val geoIcon =
                BitmapDescriptorFactory.fromResource(com.bjhanmiit.MO.R.drawable.icon_baidu_current_loc)
            val config =
                MyLocationConfiguration(MyLocationConfiguration.LocationMode.NORMAL, false, geoIcon)
            setMyLocationConfiguration(config)


        }
        binding.mapView.showZoomControls(false)
        locationClient.start()

    }


    override fun setViewListener() {
        super.setViewListener()
        binding.navBack.onClick {
            finish()
        }


        binding.confirm.onClick {

            val poiInfo = addressAdapter.getCheckedItem()
            if (poiInfo == null) {
                ToastUtils.showLong("请选择附近位置")
                return@onClick
            }
            val i = Intent().apply {
                putExtra("poi", poiInfo)
            }
            setResult(RESULT_OK, i)
            finish()


        }
        binding.currentLoc.onClick {

            binding.keyword.setText("")
            getNowBaiduLocation()


        }

        setAfterTextChangedListener()


        addressAdapter.setOnItemClickListener { _, _, position ->
            val item = addressAdapter.getItem(position) ?: return@setOnItemClickListener
            addressAdapter.setChecked(position)

            setMapLocationData(item.location.latitude, item.location.longitude)

        }

        KeyboardUtils.registerSoftInputChangedListener(this) {
            if (it > 0) {
                binding.bottomSheetView.updateLayoutParams<ConstraintLayout.LayoutParams> {
                    matchConstraintPercentHeight = 0.7f
                }
            } else {
                binding.bottomSheetView.updateLayoutParams<ConstraintLayout.LayoutParams> {
                    matchConstraintPercentHeight = 0.45f
                }
            }
        }


    }

    @OptIn(FlowPreview::class)
    private fun setAfterTextChangedListener() {

        binding.keyword.afterTextChangedFlow().debounce(500).onEach {
            baiduPoiSearch(it)
        }.launchIn(lifecycleScope)


    }


    private fun baiduPoiSearch(keyword: String) {
        spawnScope(dialog = false) {
            val loc = BaiduLocationHelper.awaitBaiduLocation(this)
            val poiList: List<PoiInfo>?
            if (keyword.isEmpty()) {
                val result =
                    BaiduLocationHelper.awaitReverseGeoCode(LatLng(loc.latitude, loc.longitude))
                poiList = result.poiList
            } else {
                val result =
                    BaiduLocationHelper.awaitPoiSearch(LatLng(loc.latitude, loc.longitude), keyword)
                poiList = result.allPoi
            }
            addressAdapter.cancelChecked()
            addressAdapter.clearAll()
            addressAdapter.setData(poiList)
        }
    }


    private fun getNowBaiduLocation() {
        spawnScope(dialogTips = "定位中...") {
            val loc = BaiduLocationHelper.awaitBaiduLocation(this)
            setMapLocationData(loc.latitude, loc.longitude)
            val geocodeResult =
                BaiduLocationHelper.awaitReverseGeoCode(LatLng(loc.latitude, loc.longitude))
            addressAdapter.setData(geocodeResult.poiList)
            addressAdapter.cancelChecked()
        }

    }


    private fun setMapLocationData(latitude: Double, longitude: Double) {

        val data = MyLocationData.Builder()
            .latitude(latitude)
            .longitude(longitude).build()
        binding.mapView.map.setMyLocationData(data)
        val status = MapStatusUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), 18f)
        binding.mapView.map.animateMapStatus(status)
    }

    private fun baiduReverseGeoCode(
        latLng: LatLng,
        block: ((ReverseGeoCodeResult?) -> Unit)? = null
    ) {
        if (geoCoder == null) {
            geoCoder = GeoCoder.newInstance()
        }
        geoCoder?.let { coder ->
            coder.setOnGetGeoCodeResultListener(object : OnGetGeoCoderResultListener {
                override fun onGetGeoCodeResult(result: GeoCodeResult?) {
                }

                override fun onGetReverseGeoCodeResult(reverseGeoCodeResult: ReverseGeoCodeResult?) {
                    if (block != null) {
                        block(reverseGeoCodeResult)
                        return
                    }
                    if (reverseGeoCodeResult == null || reverseGeoCodeResult.error != SearchResult.ERRORNO.NO_ERROR) {
                        //没有找到检索结果
                        return
                    } else {
                        val list = reverseGeoCodeResult.poiList
                        addressAdapter.setData(list)
//                    addressAdapter.setChecked(selectedPoiId)
                    }
                }
            })
            val geo = ReverseGeoCodeOption().location(latLng).newVersion(1).radius(1000)
            coder.reverseGeoCode(geo)
        }
    }


    private fun requestGpsPermission(block: (() -> Unit)? = null) {

        val permissionList = mutableListOf<String>()
        permissionList.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        permissionList.add(Manifest.permission.ACCESS_FINE_LOCATION)
        XXPermissions.with(this)
            .permission(permissionList)
            .unchecked()
            .request(object : OnPermissionCallback {
                override fun onGranted(permissions: MutableList<String>, allGranted: Boolean) {
                    if (!allGranted) {
                        ToastUtils.showShort("获取部分权限成功，但部分权限未正常授予")
                        return
                    }
                    block?.invoke()
                }

                override fun onDenied(permissions: MutableList<String>, doNotAskAgain: Boolean) {
                    if (doNotAskAgain) {
                        // 如果是被永久拒绝就跳转到应用权限系统设置页面
                        DialogXUtils.showMessageDialog(
                            "权限被永久拒绝了，需要您手动授予权限",
                            "是",
                            "否",
                            {
                                XXPermissions.startPermissionActivity(
                                    this@MapActivity,
                                    permissions
                                )
                            })
                    } else {
                        ToastUtils.showShort("权限获取失败")
                    }
                }
            })


    }

    private inner class MyLocationListener : BDAbstractLocationListener() {
        override fun onReceiveLocation(loc: BDLocation?) {
            if (loc == null) return

            if (!currentLocationUpdate) {
                setMapLocationData(loc.latitude, loc.longitude)
                currentLocationUpdate = true
                baiduReverseGeoCode(LatLng(loc.latitude, loc.longitude))
            }
        }

    }


    override fun onResume() {
        super.onResume()
        binding.mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding.mapView.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()

        if (this::locationClient.isInitialized) {
            locationClient.stop()
        }

        geoCoder?.destroy()

        binding.mapView.map.isMyLocationEnabled = false
        binding.mapView.onDestroy()
    }


}