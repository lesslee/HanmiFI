package com.hanmi.fis.index.record

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.core.graphics.toColorInt
import com.bin.david.form.data.CellInfo
import com.bin.david.form.data.format.bg.BaseBackgroundFormat
import com.bin.david.form.data.format.bg.BaseCellBackgroundFormat
import com.bin.david.form.data.format.bg.ICellBackgroundFormat
import com.bin.david.form.data.style.FontStyle
import com.bjhanmiit.MO.databinding.ActivityMeetingSignInList2Binding
import com.blankj.utilcode.util.ToastUtils
import com.hanmi.common.base.BaseViewBindingActivity
import com.hanmi.common.net.await
import com.hanmi.common.net.retrofit
import com.hanmi.common.net.spawnScope
import com.hanmi.fis.index.record.adapter.SignInPersonnelAdapter2
import com.hanmi.fis.index.record.entity.SignInEntity
import com.hanmi.fis.index.record.entity.SignInPersonnelInfo
import com.hanmi.fis.utils.DynamicCountDownTimer
import com.hjq.bar.OnTitleBarListener
import com.hjq.bar.TitleBar
import com.qmuiteam.qmui.util.QMUIDisplayHelper.dpToPx

class MeetingSignInListActivity : BaseViewBindingActivity() {

    private lateinit var binding: ActivityMeetingSignInList2Binding

    //    private val signInAdapter by lazy { SignInPersonnelAdapter() }
    private val signInAdapter2 by lazy { SignInPersonnelAdapter2() }

    private var timer: DynamicCountDownTimer? = null
    private var applyId = ""
    private var signType = "" //1：报名，2：签到


    override fun render(savedInstanceState: Bundle?): View {
        binding = ActivityMeetingSignInList2Binding.inflate(layoutInflater)
        return binding.root
    }


    override fun viewDidCreate() {
        super.viewDidCreate()
        initRecyclerView()


        applyId = intent.getStringExtra("apply_id") ?: ""
        getPersonnelList(applyId, "2")







        timer = DynamicCountDownTimer(Long.MAX_VALUE, 6000L)
        timer?.onTick {
            //   getPersonnelList(applyId, signType, false)
        }


    }


    override fun setViewListener() {
        super.setViewListener()

        binding.titleBar.setOnTitleBarListener(object : OnTitleBarListener {
            override fun onLeftClick(titleBar: TitleBar?) {
                finish()
            }
        })

    }


    override fun onResume() {
        super.onResume()
        // timer?.start()

    }

    override fun onPause() {
        super.onPause()
        // timer?.cancel()

    }


    private fun initRecyclerView() {


//binding.table.setData()

//        binding.recyclerView.apply {
//            layoutManager = LinearLayoutManager(this@MeetingSignInListActivity)
//            adapter = signInAdapter2
//            addItemDecoration(
//                LinearDividerDecoration.create(
//                    "#f4f4f4".toColorInt(),
//                    SizeUtils.dp2px(1f),
//                    addAfterLastPosition = true
//                )
//            )
//        }


//        signInAdapter2.isStateViewEnable = true
//        signInAdapter2.setStateViewLayout(this, R.layout.list_empty_content)

    }


    @SuppressLint("SuspiciousIndentation")
    private fun getPersonnelList(applyId: String, signType: String, isDialog: Boolean = true) {

        spawnScope(dialog = isDialog) {
            val res = await { retrofit.getDefaultService().getApplySignInList(applyId, signType) }

            if (res.ok()) {
                setData(res.data)
                //this.signType=res.data.signType?:""
//                signInAdapter2.submitList(res.data.personnelList) {
//                    val label =
//                        if (signInAdapter2.items.isEmpty()) "参会人员" else "参会人员(${signInAdapter2.items.size})"
//                    binding.personCount.text = label
//                }

                val table = binding.table
                val fontStyle1 = FontStyle()
                fontStyle1.setTextSpSize(this.baseContext, 13)
                fontStyle1.setTextColor("#333333".toColorInt())
                val fontStyle2 = FontStyle()
                fontStyle2.setTextSpSize(this.baseContext, 12)
                fontStyle2.setTextColor("#3d3d3d".toColorInt())

                val config = table.config
                config.setShowTableTitle(false)
                config.setShowXSequence(false)
                config.setShowYSequence(false)
                config.setColumnTitleStyle(fontStyle1)
                config.setContentStyle(fontStyle2)
                config.setColumnTitleBackground(BaseBackgroundFormat("#F1F5FF".toColorInt()));
                config.setColumnTitleVerticalPadding(dpToPx(12))

                val ssss = CellFormat1()
                ssss.pList = res.data.personnelList
                config.contentCellBackgroundFormat = ssss as ICellBackgroundFormat<CellInfo<*>?>?;
                var newPersonList = mutableListOf<SignInPersonnelInfo>()
                for (item in ssss.pList!!.iterator()) {
                    var time = item.time
                    if (item.isMakeUp) {
                        time = item.time + "(补签)";
                    }
                    val person = SignInPersonnelInfo(
                        item.id,
                        item.username,
                        item.hospital,
                        item.department,
                        item.jobPosition,
                        item.mobile,
                        time,
                        item.distance,
                        item.isRed,
                        item.isMakeUp,
                        item.nameColor,
                        item.timeColor,
                        item.distanceColor
                    )
                    newPersonList.add(person)
                }
                table.setData(newPersonList)
            } else {
                ToastUtils.showShort(res.msg)
            }

        }
    }

    private fun setData(data: SignInEntity?) {

        data?.let {
            binding.titleBar.title = it.meetingTitle
            //applyBtnStyle(it.signType)
            binding.signInRateText.text = it.signInRateText;

            val signUpCountText =
                if (it.personnelList.isEmpty()) "报名" else "报名(${it.personnelList.size}人)"
            val signInCountText =
                if (it.personnelList.isEmpty()) "签到" else "签到(${it.personnelList.size}人)"

            /*    if (it.signType == "1") {
                    binding.signUpText.text = signUpCountText
                    binding.signInText.text="签到"
                }

                if (it.signType=="2"){
                    binding.signUpText.text = "报名"
                    binding.signInText.text=signInCountText
                }*/


        }
        data?.meetingInfo?.let {

            binding.applyTitle.text = it.title
            binding.applyTime.text = it.applyTime
            binding.applyAddress.text = it.applyAddress
            binding.applyCode.text = it.applyCode
            binding.team.text = it.team
            binding.jobPosition.text = it.jobPosition
        }


    }


}


class CellFormat1 : BaseCellBackgroundFormat<CellInfo<SignInPersonnelInfo>?>() {

    var pList: List<SignInPersonnelInfo>? = null
        get() {
            return field
        }
        set(value) {
            field = value
        }

    override fun getBackGroundColor(t: CellInfo<SignInPersonnelInfo>?): Int {
        return "#ffffff".toColorInt()
    }

    override fun getTextColor(t: CellInfo<SignInPersonnelInfo>?): Int {
        val signPersonInfo = pList?.get(t?.row ?: 0)
        val defaultColor = "#3d3d3d".safeParseColor() // 使用上面定义的安全解析函数

        var targetColor: Int? = signPersonInfo?.nameColor?.safeParseColor(defaultColor)
        if (t?.col == 0) {
            targetColor = signPersonInfo?.nameColor?.safeParseColor(defaultColor)
        }
        if (t?.col == 1) {
            targetColor = defaultColor
        }
        if (t?.col == 2) {
            targetColor = defaultColor
        }
        if (t?.col == 3) {
            targetColor = defaultColor
        }
        if (t?.col == 4) {
            targetColor = defaultColor
        }
        if (t?.col == 5) {
            targetColor = signPersonInfo?.timeColor?.safeParseColor(defaultColor)
        }
        if (t?.col == 6) {
            targetColor = signPersonInfo?.distanceColor?.safeParseColor(defaultColor)
        }
        return targetColor ?: "#3d3d3d".toColorInt()
    }
}


fun String?.safeParseColor(defaultColor: Int = Color.parseColor("#3d3d3d")): Int {
    return try {
        if (this.isNullOrBlank()) defaultColor
        else Color.parseColor(this)
    } catch (e: IllegalArgumentException) {
        defaultColor
    }
}

