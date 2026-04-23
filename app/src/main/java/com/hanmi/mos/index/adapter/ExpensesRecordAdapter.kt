package com.hanmi.mos.index.adapter

import android.content.Context
import android.view.LayoutInflater
import com.chad.library.adapter4.viewholder.QuickViewHolder
import com.hanmi.common.base.HMAdapter
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.ActivityLoginBinding
import com.hanmi.mos.index.entity.ExpenseOrderInfo

class ExpensesRecordAdapter:HMAdapter<ExpenseOrderInfo>(R.layout.adapter_expenses_record) {





    override fun onBindViewHolder(holder: QuickViewHolder, position: Int, item: ExpenseOrderInfo?) {
        if (item==null)return

        if (item.typeName=="到店"){
            holder.setImageResource(R.id.icon,R.drawable.dao_dian_icon)
        }else{
            holder.setImageResource(R.id.icon,R.drawable.wai_mai_icon)
        }

        holder.setText(R.id.type_name,item.typeName)
        holder.setText(R.id.status,item.payStatusName)
        holder.setText(R.id.shop_name,item.shopName)
        holder.setText(R.id.time,item.createTime)
        holder.setText(R.id.pay_amount,item.totalPayAmountName)



    }
}




