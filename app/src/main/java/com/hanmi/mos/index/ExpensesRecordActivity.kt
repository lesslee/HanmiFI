package com.hanmi.mos.index

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.ActivityExpensesRecordBinding
import com.blankj.utilcode.util.SizeUtils
import com.hanmi.common.base.BaseViewBindingActivity
import com.hanmi.common.net.await
import com.hanmi.common.net.retrofit
import com.hanmi.common.net.spawnScope
import com.hanmi.common.utils.StatusBarUtils
import com.hanmi.mos.index.adapter.ExpensesRecordAdapter
import com.hanmi.mos.index.entity.ExpensesInfo
import com.hjq.bar.OnTitleBarListener
import com.hjq.bar.TitleBar
import com.rubensousa.decorator.LinearDividerDecoration

/**
 * 消费记录
 */
class ExpensesRecordActivity : BaseViewBindingActivity() {
    private lateinit var binding: ActivityExpensesRecordBinding
    private val expensesRecordAdapter by lazy { ExpensesRecordAdapter() }


    override fun render(savedInstanceState: Bundle?): View {
        binding = ActivityExpensesRecordBinding.inflate(layoutInflater)
        return binding.root
    }


    override fun viewDidCreate() {
        super.viewDidCreate()

        val statusBarHeight= StatusBarUtils.getStatusBarHeight(this.baseContext)
        val param=binding.titleBar.layoutParams as ConstraintLayout.LayoutParams
        param.topMargin=statusBarHeight
        binding.titleBar.layoutParams=param

         binding.recyclerView.apply {
              layoutManager= LinearLayoutManager(context)
              adapter=expensesRecordAdapter
             val margin=SizeUtils.dp2px(15f)
             addItemDecoration(LinearDividerDecoration.create(Color.parseColor("#eeeeee"),
                 SizeUtils.dp2px(1f), leftMargin = margin, rightMargin = margin))
          }
        expensesRecordAdapter.apply {
            isEmptyViewEnable=true
            setEmptyViewLayout(this@ExpensesRecordActivity, R.layout.list_empty_content)
        }



       /* binding.recyclerView.linear().setup {

            addType<ExpenseOrderInfo>(R.layout.adapter_expenses_record)
            onClick(R.id.item_view) {

                val item = getModel<ExpenseOrderInfo>(layoutPosition)
                println("item:${item.shopName}")
                val i = Intent(this@ExpensesRecordActivity, MealDetailsActivity::class.java)
                i.putExtra("order_id", item.orderId)

                startActivity(i)
            }
            onBind {


                val binding = getBinding<AdapterExpensesRecordBinding>()
                val item = getModel<ExpenseOrderInfo>()
                if (item.typeName == "到店") {
                    binding.icon.setImageResource(R.drawable.dao_dian_icon)
                } else {
                    binding.icon.setImageResource(R.drawable.wai_mai_icon)
                }
                binding.typeName.text = item.typeName
                binding.status.text = item.payStatusName
                binding.shopName.text = item.shopName
                binding.time.text = item.createTime
                binding.payAmount.text = item.totalPayAmountName


            }
        }*/


    }

    override fun viewWillUpdate() {
        super.viewWillUpdate()
        val applyId = intent.getStringExtra("apply_id") ?: ""
        getExpensesInfo(applyId)
    }

    override fun setViewListener() {
        super.setViewListener()
        expensesRecordAdapter.setOnItemClickListener { _, _, position ->
            val item=expensesRecordAdapter.getItem(position)?:return@setOnItemClickListener
            val i = Intent(this@ExpensesRecordActivity, MealDetailsActivity::class.java)
            i.putExtra("order_id", item.orderId)
            startActivity(i)
        }

        binding.titleBar.setOnTitleBarListener(object : OnTitleBarListener {
            override fun onLeftClick(titleBar: TitleBar?) {
                finish()
            }
        })
    }


    private fun getExpensesInfo(applyId: String) {

        spawnScope {
            val res = await { retrofit.getDefaultService().getExpensesInfo(applyId) }
            if (res.ok()) {
               // binding.recyclerView.models = res.data.list
                expensesRecordAdapter.setData(res.data.list)
                setData(res.data)
            }
        }
    }

    private fun setData(data: ExpensesInfo?) {
        data?.let {
            binding.meetingName.text = it.title
            binding.activityCode.text = "活动编号：${it.applyCode}"
            binding.activityDate.text = it.applyTime
            binding.balance.text = it.balance
            binding.usedAmount.text = it.useMoney
            binding.mealCount.text = it.mealCount
        }
    }
}