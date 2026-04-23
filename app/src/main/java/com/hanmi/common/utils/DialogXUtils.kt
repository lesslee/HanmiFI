package com.hanmi.common.utils

import android.graphics.Color
import com.bjhanmiit.MO.R
import com.blankj.utilcode.util.StringUtils
import com.kongzue.dialogx.dialogs.BottomMenu
import com.kongzue.dialogx.dialogs.MessageDialog
import com.kongzue.dialogx.util.TextInfo


object DialogXUtils {

    fun showBottomDialog(menuList:Array<String>,cancelText:String="取消",block:(index:Int,text:String)->Unit){

//        BottomMenu.build().setStyle(KongzueStyle.style())

        BottomMenu.show(menuList)

            .setCancelButton(cancelText)
            .setOnMenuItemClickListener { _, text, index ->

                block(index,text.toString())

                false }


    }






    fun showMessageDialog(message:String, confirmText:String?="确定", cancelText:String?=null, confirmAction:(()->Unit)?=null, cancelAction:(()->Unit)?=null){

        val appName=StringUtils.getString(R.string.app_name)
        MessageDialog.build()
            .setTitle(appName)
            .setMessage(message)
            .setOkButton(confirmText)
            .setCancelButton(cancelText)
            .setOnBackPressedListener { return@setOnBackPressedListener false}
            .setOkButton { baseDialog, _ ->
                baseDialog.dismiss()
                confirmAction?.invoke()
                return@setOkButton true
            }
            .setCancelButton { baseDialog, _ ->
                baseDialog.dismiss()
                cancelAction?.invoke()
                return@setCancelButton true
            }
            .setOkTextInfo(TextInfo().setFontColor(Color.parseColor("#0A5AF7")))
            .setCancelTextInfo(TextInfo().setFontColor(Color.parseColor("#0A5AF7")))
            .show()
    }

}