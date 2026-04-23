package com.hanmi.mos



import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.LinearLayoutCompat
import androidx.core.view.updateLayoutParams
import com.bjhanmiit.MO.databinding.FragmentMeiTuanWebBinding
import com.blankj.utilcode.util.KeyboardUtils
import com.blankj.utilcode.util.SizeUtils
import com.hanmi.common.base.BaseViewBindingFragment
import com.hanmi.common.net.await
import com.hanmi.common.net.retrofit
import com.hanmi.common.net.spawnScope
import com.hanmi.common.widgets.MessagePopup
import com.hanmi.login.MainActivity2
import com.hanmi.login.URLRefreshEvent
import com.lxj.xpopup.XPopup
import com.qmuiteam.qmui.util.QMUIStatusBarHelper
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode


class MeiTuanWebFragment : BaseViewBindingFragment() {

    private lateinit var binding: FragmentMeiTuanWebBinding

    private var webViewHeight = 0
    override fun render(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMeiTuanWebBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun viewDidCreate() {
        super.viewDidCreate()



        val productType = arguments?.getString("productType") ?: ""
        val applyCode = arguments?.getString("applyCode") ?: ""
        val url = arguments?.getString("url") ?: ""

        if (productType.isNotEmpty() && applyCode.isNotEmpty()) {
            //到店和外卖
            getMeiTuanUrl(productType, applyCode)
        } else {
            if (url.isEmpty()){
                //tab 栏
                binding.webView.updateLayoutParams<LinearLayoutCompat.LayoutParams> {
                    topMargin = QMUIStatusBarHelper.getStatusbarHeight(activity)
                }

            }

        }

//        binding.webView.loadUrl("file:android_asset/index.html")

        if (productType.isEmpty()&&applyCode.isEmpty()&&url.isNotEmpty()){
            binding.webView.loadUrl(url)

        }



    }

    override fun setViewListener() {
        super.setViewListener()
        activity?.let { activity ->
            KeyboardUtils.registerSoftInputChangedListener(activity) {

                if (webViewHeight == 0) {
                    //记录WebView的原始高度
                    webViewHeight = binding.webView.height
                }

              if (it > 0) {
                    binding.webView.updateLayoutParams<ViewGroup.LayoutParams> {

                        val tabBarHeight=if (activity is MainActivity2) SizeUtils.dp2px(70f) else 0
                        val webHeight = webViewHeight - it +tabBarHeight
                        if (webHeight > 0) {
                            height = webHeight
                        }
                    }
                } else {
                    binding.webView.updateLayoutParams<ViewGroup.LayoutParams> {
                        if (webViewHeight > 0) {
                            height = webViewHeight
                        }
                    }
                }


            }
        }




    }




    fun goBack() {
        if (binding.webView.canGoBack()) {

            binding.webView.goBack()
        }
    }

    fun canGoBack(): Boolean {
        return binding.webView.canGoBack()
    }

    override fun onResume() {
        super.onResume()
        binding.webView.onResume()
        EventBus.getDefault().register(this)

    }

    override fun onPause() {
        super.onPause()
        binding.webView.onPause()
        EventBus.getDefault().unregister(this)

    }

    override fun onDestroy() {
        super.onDestroy()
        binding.webView.destroy()

    }


    private fun refreshUrl(url: String) {
        binding.webView.loadUrl(url)

    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onURLRefreshEvent(event: URLRefreshEvent) {
        binding.webView.loadUrl(event.url)


    }


    private fun getMeiTuanUrl(productType: String, applyCode: String?) {
        spawnScope(dialog = false) {
            val res =
                await { retrofit.getDefaultService().getMeituanUrl(productType, applyCode) }

            if ("3000"==res.code){
                //未还款提示
                activity?.let {ctx->
                    XPopup.Builder(ctx)
                        .dismissOnBackPressed(false)
                        .dismissOnTouchOutside(false)
                        .asCustom(MessagePopup(ctx).setMessage(res.msg).setDismissListener {
                        ctx.finish()
                    }).show()
                }

            }

            if (res.ok()) {
                refreshUrl(res.data)
            }
        }


    }


    companion object {
        fun newInstance(
            productType: String? = null,
            applyCode: String? = null,
            url: String?=null
        ): MeiTuanWebFragment {
            val args = Bundle()
            args.putString("productType", productType)
            args.putString("applyCode", applyCode)
            args.putString("url",url)
            val fragment = MeiTuanWebFragment()
            fragment.arguments = args
            return fragment
        }
    }
}