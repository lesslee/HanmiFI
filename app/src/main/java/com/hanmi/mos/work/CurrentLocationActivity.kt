package com.hanmi.mos.work

import android.animation.ValueAnimator
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.core.view.updateLayoutParams
import androidx.recyclerview.widget.LinearLayoutManager

import com.hanmi.common.base.BaseViewBindingActivity
import com.bjhanmiit.MO.databinding.ActivityCurrentLocationBinding
import com.hanmi.mos.work.adapter.LocationListAdapter
import com.hjq.bar.OnTitleBarListener
import com.hjq.bar.TitleBar


class CurrentLocationActivity : BaseViewBindingActivity() {
    private lateinit var binding: ActivityCurrentLocationBinding
    private val locationListAdapter by lazy { LocationListAdapter() }


    private var showMap = false

    override fun render(savedInstanceState: Bundle?): View {
        binding = ActivityCurrentLocationBinding.inflate(layoutInflater)
        return binding.root
    }


    override fun viewWillCreate() {
        super.viewWillCreate()
    }


    override fun viewDidCreate() {
        super.viewDidCreate()

       /* binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@CurrentLocationActivity)
            adapter = locationListAdapter

        }*/

     /*   binding.mapView.apply {
            map.isMyLocationEnabled = true

            map.setMyLocationConfiguration(
                MyLocationConfiguration(
                    MyLocationConfiguration.LocationMode.FOLLOWING,
                    true, null
                )
            )

        }

        val option = LocationClientOption()
        val locationClient = LocationClient(this@CurrentLocationActivity, option)
        option.isOpenGnss = true
        option.setIsNeedLocationPoiList(true)

        option.setCoorType("bd09ll") // 设置坐标类型

        option.setScanSpan(1000)
        locationClient.registerLocationListener(MyLocationListener())
        locationClient.start()*/









    }



   /* override fun onResume() {
        super.onResume()
        binding.mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding.mapView.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        binding.mapView.onDestroy()
    }
*/
    override fun setViewListener() {
        super.setViewListener()
        binding.titleBar.setOnTitleBarListener(object : OnTitleBarListener {

            override fun onLeftClick(titleBar: TitleBar?) {
                finish()
            }

            override fun onRightClick(titleBar: TitleBar?) {

                showMap = !showMap

                animateShowMap(showMap)


            }
        })
    }


    private fun animateShowMap(state: Boolean) {
        val showArray = floatArrayOf(0f, 0.5f)
        val hideArray = floatArrayOf(0.5f, 0f)
        val animator =
            if (state) ValueAnimator.ofFloat(*showArray) else ValueAnimator.ofFloat(*hideArray)
        animator.duration = 500

        animator.addUpdateListener {
            val percent = it.animatedValue as Float
            /*binding.mapView.updateLayoutParams<ViewGroup.LayoutParams> {
                binding.line.setGuidelinePercent(percent)
            }*/
        }
        animator.start()
    }


    /*inner class MyLocationListener : BDAbstractLocationListener() {

        override fun onReceiveLocation(location: BDLocation) {

            val locData = MyLocationData.Builder()
                .accuracy(location.radius)
                // 此处设置开发者获取到的方向信息，顺时针0-360
                .direction(location.direction).latitude(location.latitude)
                .longitude(location.longitude).build()


            binding.mapView.map.setMyLocationData(locData)

            locationListAdapter.submitList(location.poiList)

        }

    }*/
}