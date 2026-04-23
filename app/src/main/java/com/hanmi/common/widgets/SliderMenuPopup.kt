package com.hanmi.common.widgets

import android.content.Context
import android.graphics.Color
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.graphics.toColorInt
import androidx.core.view.isGone
import androidx.core.view.updateLayoutParams
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.bjhanmiit.MO.BuildConfig
import com.bjhanmiit.MO.R
import com.bjhanmiit.MO.databinding.PopupSlideMenuBinding
import com.blankj.utilcode.util.AppUtils
import com.blankj.utilcode.util.ScreenUtils
import com.blankj.utilcode.util.ToastUtils
import com.chad.library.adapter4.viewholder.QuickViewHolder
import com.hanmi.common.base.HMAdapter
import com.hanmi.common.net.await
import com.hanmi.common.net.retrofit
import com.hanmi.common.net.spawnScope
import com.hanmi.common.utils.LocalStorage
import com.hanmi.common.utils.SwitchWorkOSEvent
import com.hanmi.mos.index.entity.SliderMenuInfo
import com.lxj.xpopup.XPopup
import com.lxj.xpopup.core.DrawerPopupView
import com.qmuiteam.qmui.kotlin.onClick
import com.umeng.analytics.MobclickAgent
import org.greenrobot.eventbus.EventBus

class SliderMenuPopup(context: Context) : DrawerPopupView(context) {

    private lateinit var binding: PopupSlideMenuBinding

    private val menuAdapter by lazy { SliderMenuAdapter() }

    override fun getImplLayoutId(): Int {


        return R.layout.popup_slide_menu
    }


    override fun onCreate() {
        super.onCreate()
        binding = PopupSlideMenuBinding.bind(popupImplView)

        showAppVersion()

        EdgeToEdgeUtils.applyEdgeToEdge(hostWindow, true)


        binding.root.updateLayoutParams<ViewGroup.LayoutParams> {
            width = (ScreenUtils.getAppScreenWidth() * 0.8f).toInt()
        }

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = menuAdapter
        }

        getMenuList()

        setViewListener()
    }


    private fun showAppVersion() {
        try {
            val buildType = if (retrofit.hostUrl == BuildConfig.debugHostUrl) "debug_" else ""
            binding.version.text =
                "${buildType}version:${AppUtils.getAppVersionName()}_${AppUtils.getAppVersionCode()}"
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setViewListener() {
        menuAdapter.setOnItemClickListener { _, _, position ->

            val item = menuAdapter.getItem(position) ?: return@setOnItemClickListener

            if (!item.selected && item.status) {
                selectedMenuItem(item.menuId, position)
            } else {
                if (!item.status) {
                    ToastUtils.showShort("${item.menuText},暂未上线")
                }
            }


        }

        binding.loginOut.onClick {

            MobclickAgent.onKillProcess(context)
            LocalStorage.mmkv().clearAll()

            AppUtils.relaunchApp(true)
        }

        binding.logoff.onClick {
            this@SliderMenuPopup.dismiss()
            XPopup.Builder(context).asCustom(LogoffPopup(context)).show()

        }


    }


    private fun getMenuList() {
        spawnScope(lifecycle) {
            val res = await { retrofit.getDefaultService().getSliderMenuList() }
            if (res.ok()) {
                menuAdapter.submitList(res.data)

            } else {
                ToastUtils.showShort(res.msg)
            }
        }
    }


    private fun selectedMenuItem(menuId: String, position: Int) {
        spawnScope(lifecycle) {
            val res = await { retrofit.getDefaultService().selectedSliderMenu(menuId) }
            if (res.ok()) {
                menuAdapter.selected(position)
                LocalStorage.putString("selected_slider_menu", menuId)
                EventBus.getDefault().post(SwitchWorkOSEvent())
                dismiss()
            } else {
                ToastUtils.showShort(res.msg)
            }
        }
    }


    inner class SliderMenuAdapter : HMAdapter<SliderMenuInfo>(R.layout.adapter_slider_menu_item) {


        override fun onBindViewHolder(
            holder: QuickViewHolder,
            position: Int,
            item: SliderMenuInfo?
        ) {
            if (item == null) return

            holder.setText(R.id.menu, item.menuText)
            if (item.selected) {
                holder.getView<ImageView>(R.id.icon).load(item.iconSelectedUrl)
                holder.getView<ImageView>(R.id.select_icon)
                    .setImageResource(R.drawable.slider_menu_arrow)
                holder.setBackgroundColor(R.id.menu_container,"#1C3C63".toColorInt())
                holder.getView<TextView>(R.id.menu).setTextColor("#E3F0FF".toColorInt())
            } else {
                holder.getView<ImageView>(R.id.icon).load(item.iconNormalUrl)
                holder.getView<ImageView>(R.id.select_icon).setImageResource(0)
                holder.setBackgroundColor(R.id.menu_container, Color.TRANSPARENT)
                holder.getView<TextView>(R.id.menu).setTextColor("#A9C1CD".toColorInt())
            }
            holder.setGone(R.id.count_tips_view, item.countTips == 0)
            holder.setText(R.id.count_tips, "${item.countTips}")

            holder.itemView.isGone = !item.status


        }

        fun selected(position: Int) {

            items.forEach {
                it.selected = false
            }
            items[position].selected = true
            notifyDataSetChanged()
        }

    }


}