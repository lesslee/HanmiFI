package com.hanmi

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import coil.load
import coil.transform.RoundedCornersTransformation
import com.bjhanmiit.MO.databinding.FragmentEmptyContentBinding
import com.blankj.utilcode.util.SizeUtils
import com.hanmi.common.base.BaseViewBindingFragment
import com.hanmi.common.net.await
import com.hanmi.common.net.retrofit
import com.hanmi.common.net.spawnScope
import com.hanmi.common.utils.LocalStorage
import com.hanmi.common.widgets.SliderMenuPopup
import com.hanmi.login.entity.UserInfo
import com.hanmi.mos.index.AnnouncementActivity
import com.lxj.xpopup.XPopup
import com.lxj.xpopup.enums.PopupPosition
import com.qmuiteam.qmui.kotlin.onClick
import com.qmuiteam.qmui.util.QMUIStatusBarHelper

class EmptyContentFragment:BaseViewBindingFragment() {

    private lateinit var binding:FragmentEmptyContentBinding
    override fun render(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding=FragmentEmptyContentBinding.inflate(layoutInflater,container,false)
        return binding.root
    }

    override fun viewDidCreate() {
        super.viewDidCreate()
        QMUIStatusBarHelper.setStatusBarDarkMode(activity)
        LocalStorage.get<UserInfo>("user_info")?.let {
            binding.userName.text = it.userName
        }
    }
    override fun viewWillUpdate() {
        super.viewWillUpdate()
        getAnnouncementInfo()


    }

    override fun setViewListener() {
        binding.userName.onClick {
            if (activity == null) return@onClick
            XPopup.Builder(activity).popupPosition(PopupPosition.Left).hasShadowBg(false)
                .asCustom(SliderMenuPopup(requireActivity())).show()

        }
    }
    private fun getAnnouncementInfo() {
        spawnScope(dialog = false) {
            val res = await { retrofit.getDefaultService().getAnnouncementInfo() }

            if (res.ok()) {

                binding.bannerView.load(res.data.announceUrl) {
                    transformations(RoundedCornersTransformation(SizeUtils.dp2px(15f).toFloat()))
                }
                binding.bannerView.onClick {
                    val i = Intent(activity, AnnouncementActivity::class.java)
                    i.putExtra("url", res.data.contentUrl)
                    startActivity(i)
                }

            }
        }
    }
}