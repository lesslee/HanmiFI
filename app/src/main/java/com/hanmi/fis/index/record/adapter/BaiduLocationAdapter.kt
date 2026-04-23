package com.hanmi.fis.index.record.adapter

import android.annotation.SuppressLint
import android.util.SparseBooleanArray
import androidx.core.util.forEach
import com.baidu.mapapi.search.core.PoiInfo
import com.bjhanmiit.MO.R
import com.chad.library.adapter4.viewholder.QuickViewHolder
import com.hanmi.common.base.HMAdapter

class BaiduLocationAdapter : HMAdapter<PoiInfo>(R.layout.adapter_baidu_address) {

    private val map = SparseBooleanArray()

    @SuppressLint("NotifyDataSetChanged")
    fun setChecked(position: Int) {
        if (position >= itemCount || position < 0) return
        val checked = map.get(position, false)
        if (checked) return
        map.clear()
        map.put(position, true)
        notifyDataSetChanged()
    }

    fun cancelChecked() {
        val checkedPosition = getCheckedPosition()
        if (checkedPosition == -1) return
        if (checkedPosition in 0..<itemCount) {
            map.put(checkedPosition, false)
            notifyItemChanged(checkedPosition)
        }

    }

    fun setChecked(poiId: String) {
        items.forEachIndexed { position, poiInfo ->
            if (poiInfo.uid == poiId) {
                setChecked(position)
            }
        }
    }

    fun getCheckedPosition(): Int {
        var checkedPosition = -1
        map.forEach { position, check ->
            if (check) {
                checkedPosition = position
            }

        }
        return checkedPosition
    }

    fun getCheckedItem(): PoiInfo? {
        map.forEach { position, value ->
            if (value) {
                return getItem(position)
            }
        }
        return null
    }


    override fun clearAll() {
        super.clearAll()
        cancelChecked()
    }


    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: PoiInfo?) {
        if (item == null) return

        holder.setText(R.id.text1, item.name)

        val distance=if(item.distance!=0){
            "${item.distance}m"
        }else if(item.getPoiDetailInfo()!=null){
            "${item.getPoiDetailInfo().distance}m"
        }else{
            ""
        }
        val address= "$distance | ${item.address}"
        holder.setText(R.id.text2, address)
        holder.setVisible(R.id.check_status, map.get(position, false))
        println(item.getPoiDetailInfo()?.distance)

    }
}