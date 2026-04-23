package com.hanmi.fis.index.record

import android.content.Context
import android.graphics.Color
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.baidu.mapapi.search.core.PoiInfo
import com.bjhanmiit.MO.R
import com.hanmi.common.widgets.EdgeToEdgeUtils
import com.hanmi.fis.index.record.adapter.BaiduLocationAdapter
import com.lxj.xpopup.core.BottomPopupView
import com.lxj.xpopup.util.XPopupUtils
import com.rubensousa.decorator.LinearDividerDecoration

class BottomAddressView(context: Context,private val poiList: List<PoiInfo>) : BottomPopupView(context) {


    private val addressAdapter by lazy { BaiduLocationAdapter() }

    private var onItemClick:((PoiInfo)->Unit)?=null

    override fun getImplLayoutId(): Int {
        return R.layout.dialog_bottom_sheet
    }

    override fun onCreate() {
        super.onCreate()
        EdgeToEdgeUtils.applyEdgeToEdge(hostWindow, true)

        val recyclerView = findViewById<RecyclerView>(R.id.recycler_view)
        recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = addressAdapter
            addItemDecoration(LinearDividerDecoration.create(Color.parseColor("#D8D8D8"), 1))
        }

        addressAdapter.setData(poiList)

        addressAdapter.setOnItemClickListener{_,_,position->
          val item=  addressAdapter.getItem(position)?:return@setOnItemClickListener
            onItemClick?.invoke(item)
        }



    }

    fun setOnItemClickListener(block:(PoiInfo)->Unit):BottomAddressView{
        onItemClick=block
        return  this
    }


    override fun getMinimumHeight(): Int {
        return (XPopupUtils.getScreenHeight(context)*0.2f).toInt()
    }

    override fun getMaxHeight(): Int {

        return (XPopupUtils.getScreenHeight(context)*0.4f).toInt()
    }


}