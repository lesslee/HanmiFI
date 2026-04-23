package com.hanmi.mos.index


import android.os.Bundle
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import coil.load
import com.bjhanmiit.MO.databinding.ActivityMealDetailsBinding
import com.hanmi.common.base.BaseViewBindingActivity
import com.hanmi.common.net.await
import com.hanmi.common.net.retrofit
import com.hanmi.common.net.spawnScope
import com.hanmi.common.utils.StatusBarUtils
import com.hanmi.mos.index.entity.ExpenseDetailInfo
import com.hjq.bar.OnTitleBarListener
import com.hjq.bar.TitleBar
import com.lxj.xpopup.XPopup
import com.lxj.xpopup.util.SmartGlideImageLoader
import com.qmuiteam.qmui.kotlin.onClick

class MealDetailsActivity : BaseViewBindingActivity() {
    private lateinit var binding: ActivityMealDetailsBinding

    override fun render(savedInstanceState: Bundle?): View {
        binding = ActivityMealDetailsBinding.inflate(layoutInflater)
        return binding.root
    }


    override fun viewDidCreate() {
        super.viewDidCreate()

        val statusBarHeight= StatusBarUtils.getStatusBarHeight(this.baseContext)
        val param=binding.titleBar.layoutParams as ConstraintLayout.LayoutParams
        param.topMargin=statusBarHeight
        binding.titleBar.layoutParams=param
    }


    override fun viewWillUpdate() {
        super.viewWillUpdate()

        val orderId=intent.getStringExtra("order_id")?:""
        getExpenseOrderDetail(orderId)
    }


    override fun setViewListener() {
        super.setViewListener()



        binding.titleBar.setOnTitleBarListener(object :OnTitleBarListener{
            override fun onLeftClick(titleBar: TitleBar?) {
                finish()
            }
        })
    }


    private fun showImage(imageList:List<String>) {
        XPopup.Builder(this).asImageViewer(binding.diningBill,0,imageList,
            { _, _ -> },SmartGlideImageLoader()).show()


    }



    private fun getExpenseOrderDetail(orderId:String){

        spawnScope {
            val res= await { retrofit.getDefaultService().getExpensesOrderDetailInfo(orderId) }

            if (res.ok()){

                setData(res.data)
            }
        }
    }

    private fun setData(data: ExpenseDetailInfo?) {

        data?.let {
            binding.meetingName.text=it.title
            binding.activityCode.text="活动编号：${it.applyCode}"
            binding.amount.text="金额：${it.orderAmountName}"
            binding.usedAmount.text="已使用：${it.useMoney}"
            binding.shopName.text=it.shopName
            binding.mealType.text=it.typeName
            binding.orderTime.text=it.createTime
            binding.orderId.text=it.orderId
            binding.mealCount.text=it.numOfConsumer
            binding.usedMoney.text=it.useMoney

            if(it.ticketPicUrls.isNotEmpty()){
                binding.diningBill.load(it.ticketPicUrls[0])

                binding.diningBill.onClick {_->

                    showImage(it.ticketPicUrls)
                }
            }

        }
    }

}