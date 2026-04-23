package com.hanmi.fis.index

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.appcompat.widget.LinearLayoutCompat
import androidx.core.view.isGone
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import coil.transform.RoundedCornersTransformation
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.ActivityInspectionDetailBinding
import com.blankj.utilcode.util.SizeUtils
import com.blankj.utilcode.util.ToastUtils
import com.hanmi.common.base.BaseViewBindingActivity
import com.hanmi.common.net.await
import com.hanmi.common.net.retrofit
import com.hanmi.common.net.spawnScope
import com.hanmi.common.utils.StatusBarUtils
import com.hanmi.fis.index.adapter.InspectionItemAdapter
import com.hanmi.fis.index.entity.InspectInfo
import com.hjq.bar.OnTitleBarListener
import com.hjq.bar.TitleBar
import com.qmuiteam.qmui.util.QMUIStatusBarHelper
import com.rubensousa.decorator.LinearDividerDecoration

class InspectionDetailActivity : BaseViewBindingActivity() {

    private lateinit var binding: ActivityInspectionDetailBinding
    private val inspectionItemAdapter by lazy { InspectionItemAdapter() }

    private var isCompleted=true //默认已完成

    private  var applyId=""
    override fun render(savedInstanceState: Bundle?): View {
        binding=ActivityInspectionDetailBinding.inflate(layoutInflater)
        return binding.root
    }


    override fun viewDidCreate() {
        super.viewDidCreate()

        val statusBarHeight= StatusBarUtils.getStatusBarHeight(this.baseContext)
        val param=binding.titleBar.layoutParams as LinearLayoutCompat.LayoutParams
        param.topMargin=statusBarHeight
        binding.titleBar.layoutParams=param

        QMUIStatusBarHelper.setStatusBarLightMode(this)
        binding.titleBar.rightView.isGone=true

        isCompleted=intent.getBooleanExtra("is_completed",true)



        binding.recyclerView.apply {
            layoutManager=LinearLayoutManager(this@InspectionDetailActivity)
            adapter=inspectionItemAdapter
            addItemDecoration(LinearDividerDecoration.create(Color.parseColor("#e1e1e1"),1))
        }




    }

    override fun viewWillUpdate() {
        super.viewWillUpdate()
         applyId=intent.getStringExtra("apply_id")?:""
        getInspectDetail(applyId)
    }


    override fun setViewListener() {
        super.setViewListener()

        binding.titleBar.setOnTitleBarListener(object :OnTitleBarListener{
            override fun onLeftClick(titleBar: TitleBar?) {
                finish()
            }

            override fun onRightClick(titleBar: TitleBar?) {

                    val i = Intent(this@InspectionDetailActivity, RecordsActivity::class.java)
                    i.putExtra("apply_id",applyId)
                    i.putExtra("is_completed",isCompleted)
                    startActivity(i)


            }
        })
    }


    private fun getInspectDetail(applyId:String){

        spawnScope {
            val res= await { retrofit.getDefaultService().getInspectDetail(applyId) }

            if (res.ok()){
                setData(res.data)

                inspectionItemAdapter.submitList(res.data.inspectList)

            }else{
                ToastUtils.showShort(res.msg)
            }
        }
    }

    private fun setData(data: InspectInfo?) {
        data?.let {


            binding.applyCode.text="活动编号：${it.applyCode}"
            binding.hospitalName.text=it.hospitalName
            binding.lecturerName.text="讲师：${it.applyLecturer}"

            val riskStatusImage=when(it.inspectId){
                "1"-> R.drawable.risk_icon_low
                "2"-> R.drawable.risk_icon_medium
                "3"-> R.drawable.risk_icon_high
                else-> 0
            }
            binding.riskStatusImg.setImageResource(riskStatusImage)

            binding.riskIcon.load(it.imageUrl){
                transformations(RoundedCornersTransformation(SizeUtils.dp2px(10f).toFloat()))
            }

            binding.titleBar.rightView.isGone=it.isProhibitedOperation


        }
    }

}