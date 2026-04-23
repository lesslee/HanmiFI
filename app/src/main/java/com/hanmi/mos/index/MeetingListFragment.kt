package com.hanmi.mos.index

import android.Manifest
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.FragmentMeetingListBinding
import com.blankj.utilcode.util.SizeUtils
import com.blankj.utilcode.util.ToastUtils
import com.hanmi.common.base.BaseViewBindingFragment
import com.hanmi.common.net.await
import com.hanmi.common.net.retrofit
import com.hanmi.common.net.spawnScope
import com.hanmi.common.utils.DialogXUtils
import com.hanmi.common.widgets.MessagePopup
import com.hanmi.fis.index.record.MeetingSignInActivity
import com.hanmi.mos.MeiTuanWebActivity
import com.hanmi.mos.index.adapter.MeetingListAdapter
import com.hjq.permissions.OnPermissionCallback
import com.hjq.permissions.XXPermissions
import com.lxj.xpopup.XPopup
import com.rubensousa.decorator.LinearDividerDecoration


class MeetingListFragment : BaseViewBindingFragment() {

    private lateinit var binding: FragmentMeetingListBinding
    private val meetingListAdapter by lazy { MeetingListAdapter() }
    private var repaymentDialog=false//如果未还款对话框已经显示了，就不再显示
    private var page = 1
    private var status = "" //0:进行中，1：已结束

    override fun render(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = FragmentMeetingListBinding.inflate(inflater, container, false)
        return binding.root

    }


    override fun viewDidCreate() {
        super.viewDidCreate()




        status = arguments?.getString("status", "") ?: ""
        meetingListAdapter.setStatus(status)
        meetingListAdapter.isStateViewEnable = true
        meetingListAdapter.setStateViewLayout(
            requireContext(),
            R.layout.list_empty_content
        )


        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(activity)
            adapter = meetingListAdapter
            addItemDecoration(
                LinearDividerDecoration.create(
                    Color.TRANSPARENT,
                    SizeUtils.dp2px(10f),
                    addBeforeFirstPosition = true,
                    addAfterLastPosition = true
                )
            )

        }





        if (status=="0" ){
            //会议目录状态码

            getRepaymentStatus()
            getReceiptStatus()
            getPaymentStatus()
        }





    }















    override fun setViewListener() {
        super.setViewListener()
        binding.refreshLayout.autoRefresh()

        meetingListAdapter.setOnItemClickListener { _, _, position ->
            val item = meetingListAdapter.getItem(position) ?: return@setOnItemClickListener


            val i = Intent(activity, ExpensesRecordActivity::class.java)
            i.putExtra("apply_id", item.applyId)
            startActivity(i)


        }
        meetingListAdapter.addOnItemChildClickListener(R.id.dao_dian) { _, _, position ->
            val item = meetingListAdapter.getItem(position) ?: return@addOnItemChildClickListener

            requestLocationPermission {
                val i = Intent(activity, MeiTuanWebActivity::class.java)
                i.putExtra("productType", "dp_canyin")
                i.putExtra("applyCode", item.applyCode)
                startActivity(i)
            }


        }
        meetingListAdapter.addOnItemChildClickListener(R.id.wai_mai) { _, _, position ->
            val item = meetingListAdapter.getItem(position) ?: return@addOnItemChildClickListener
            requestLocationPermission {
                val i = Intent(activity, MeiTuanWebActivity::class.java)
                i.putExtra("applyCode", item.applyCode)
                i.putExtra("productType", "mt_waimai")
                startActivity(i)
            }
        }
        meetingListAdapter.addOnItemChildClickListener(R.id.invite) { _, _, position ->
            val item = meetingListAdapter.getItem(position) ?: return@addOnItemChildClickListener

            val i = Intent(activity, MeetingSignInActivity::class.java)
            i.putExtra("apply_id", item.applyId)
            startActivity(i)

        }


        binding.refreshLayout.setOnRefreshListener {

            page = 1
            getMeetingList(page, status)
        }

        binding.refreshLayout.setOnLoadMoreListener {

            getMeetingList(page, status)
        }
    }


    private fun requestLocationPermission(onGranted: () -> Unit) {
        val permissionList = mutableListOf<String>()
        permissionList.add(Manifest.permission.ACCESS_FINE_LOCATION)
        permissionList.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        XXPermissions.with(this).permission(permissionList)
            .unchecked().request(object : OnPermissionCallback {
                override fun onGranted(permissions: MutableList<String>, allGranted: Boolean) {
                    if (allGranted) {
                        onGranted()
                    }
                }

                override fun onDenied(permissions: MutableList<String>, doNotAskAgain: Boolean) {
                    super.onDenied(permissions, doNotAskAgain)
                    if (doNotAskAgain) {
                        // 如果是被永久拒绝就跳转到应用权限系统设置页面
                        DialogXUtils.showMessageDialog(
                            "位置权限被永久拒绝了，需要您手动授予权限",
                            "是",
                            "否",
                            {
                                XXPermissions.startPermissionActivity(
                                    this@MeetingListFragment,
                                    permissions
                                )
                            })
                    } else {
                        ToastUtils.showShort("位置权限获取失败")
                    }
                }

            })
    }

    private fun getMeetingList(page: Int, status: String) {
        spawnScope(dialog = false) {
            val res = await { retrofit.getDefaultService().getMeetingList(page, status) }

            if (res.ok()) {
                if (page == 1) {
                    meetingListAdapter.clearAll()
                }
                meetingListAdapter.addList(res.data)
                this.page++
            }

            binding.refreshLayout.apply {
                finishRefresh()
                finishLoadMore()
            }
        }
    }


    private fun getRepaymentStatus(){

        spawnScope(dialog = false) {
          val res=  await { retrofit.getDefaultService().getRepaymentStatus() }

            if (res.ok()){

               if (res.data.isStatus){
                   //未还款提示
                   activity?.let { ctx->
                       XPopup.Builder(ctx)
                           .dismissOnBackPressed(false)
                           .dismissOnTouchOutside(false)
                           .asCustom(MessagePopup(ctx).setMessage(res.data.message).setDismissListener {
                               repaymentDialog=false


                           }).show()
                       repaymentDialog=true

                   }
               }


            }
        }
    }

    //支付方法，用券买单 对话框提示
    private fun getPaymentStatus() {
        spawnScope(dialog = false) {
            val res = await { retrofit.getDefaultService().getPaymentReminderStatus("1") }
            if (res.ok()){
                if (res.data.isOpen){
                    activity?.let { ctx ->

                        val paymentPop= PaymentReminderPopup(ctx)
                        paymentPop.imgUrl=res.data.popImg
                        paymentPop.imgHeight=res.data.height
                        paymentPop.imgWidth=res.data.width
                        XPopup.Builder(ctx)
                            .dismissOnBackPressed(false)
                            .dismissOnTouchOutside(false)
                            .asCustom(paymentPop.onGotoViewClickListener {
                                val i=Intent(activity,AnnouncementActivity::class.java)
                                i.putExtra("url",res.data.url)
                                startActivity(i)
                            }).show()
                    }
                }
            }
        }


    }

    /**
     * 获取餐厅小票状态
     */
    private fun getReceiptStatus(){
        spawnScope(dialog = false) {
            val res=  await { retrofit.getDefaultService().getReceiptStatus() }

            if (res.ok()){

                if (res.data.isStatus){
                    //未上传餐厅小票提示
                    activity?.let { ctx->
                        XPopup.Builder(ctx)
                            .dismissOnBackPressed(false)
                            .dismissOnTouchOutside(false)
                            .asCustom(MessagePopup(ctx).setMessage(res.data.message).setDismissListener {

                            }).show()


                    }
                }


            }
        }
    }


    companion object {
        fun newInstance(status: String): MeetingListFragment {
            val args = Bundle()
            args.putString("status", status)
            val fragment = MeetingListFragment()
            fragment.arguments = args
            return fragment
        }
    }


}