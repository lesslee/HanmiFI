package com.hanmi.login


import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.View
import android.widget.TextView
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.bjhanmiit.MO.BuildConfig
import com.bjhanmiit.MO.databinding.ActivityLoginBinding
import com.blankj.utilcode.util.ToastUtils
import com.hanmi.common.base.BaseViewBindingActivity
import com.hanmi.common.net.await
import com.hanmi.common.net.retrofit
import com.hanmi.common.net.spawnScope
import com.hanmi.common.utils.LocalStorage
import com.hanmi.login.entity.UserInfo
import com.hanmi.mos.MeiTuanWebActivity
import com.lxj.xpopup.XPopup
import com.qmuiteam.qmui.kotlin.onClick
import com.tencent.wework.api.IWWAPI
import com.tencent.wework.api.WWAPIFactory
import com.tencent.wework.api.model.WWAuthMessage

class LoginActivity : BaseViewBindingActivity() {
    private lateinit var binding: ActivityLoginBinding


    //---------------企业微信相关---------------------
    private val schema = "wwauth856bf01919816479000040"
    private val agentId = "1000040"
    private val appId = "ww856bf01919816479"
    private lateinit var iwwapi: IWWAPI

    override fun render(savedInstanceState: Bundle?): View {
        installSplashScreen()

        binding = ActivityLoginBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun viewDidCreate() {
        super.viewDidCreate()

        setAppSlogan()
        checkAppAgreePrivacy()
        checkToken()

        showPrivacyPolicyDialog()
        setPrivacyText()

        registerWechat()
        binding.checkBoxView.setText("记住密码")
        showUserNameAndPwd()

    }

    private fun setAppSlogan() {
        if (retrofit.hostUrl == BuildConfig.debugHostUrl) {

            binding.slogan.text = "${binding.slogan.text}\n(DEBUG)"
        }
    }


    override fun setViewListener() {
        super.setViewListener()

        binding.login.onClick {
            val userName = binding.userName.text.toString().trim()
            val password = binding.password.text.toString().trim()
            val checkedPrivacy = binding.privacyCbx.getCheckedState()
            if (userName.isEmpty()) {
                ToastUtils.showShort("请输入用户名")
                return@onClick
            }
            if (password.isEmpty()) {
                ToastUtils.showShort("请输入密码")
                return@onClick
            }
            if (!checkedPrivacy) {
                ToastUtils.showShort("使用前，请勾选下方的用户协议与隐私政策")
                return@onClick
            }
            login(userName, password, null)
        }

        binding.wechatLogin.onClick {
            val req = WWAuthMessage.Req()
            req.sch = schema
            req.appId = appId
            req.agentId = agentId
            req.state = "com.hanmi.fi"
            iwwapi.sendMessage(req) {
                if (it is WWAuthMessage.Resp) {
                    println("${it.errMsg},errCode:${it.errCode}")
                    when (it.errCode) {
                        WWAuthMessage.ERR_CANCEL -> {
                            ToastUtils.showShort("登录取消")
                        }

                        WWAuthMessage.ERR_FAIL -> {
                            ToastUtils.showShort("登录失败(${it.errCode})")
                        }

                        WWAuthMessage.ERR_OK -> {
                            login(null, null, it.code)
                        }

                        else -> {}
                    }
                }
            }
        }

        binding.checkBoxView.setOnCheckedChangeListener {
            LocalStorage.mmkvWithId("account_info").putBoolean("remember_pwd", it)
        }

        binding.privacyCbx.setOnCheckedChangeListener {
            LocalStorage.putBoolean("agree_privacy", it)
        }

    }


    private fun showPrivacyPolicyDialog() {

        XPopup.Builder(this).dismissOnTouchOutside(false).asCustom(PrivacyPolicyPopup(this)).show()


    }


    private fun setPrivacyText() {
        val span1 = "MO用户协议"
        val span2 = "隐私政策"
        val privacyText = "已阅读并同意${span1}和${span2}"
        val spanBuilder = SpannableStringBuilder()
        spanBuilder.append(privacyText)
        val span1Index = spanBuilder.indexOf(span1)
        val span2Index = spanBuilder.indexOf(span2)
        spanBuilder.setSpan(object : ClickableSpan() {
            override fun onClick(widget: View) {
                val i = Intent(this@LoginActivity, MeiTuanWebActivity::class.java)
                i.putExtra("url", "https://mo.mamiaimall.com/moinfo2.htm")
                i.putExtra("title", "用户协议")
                startActivity(i)


            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.color = Color.parseColor("#447DFF")
                ds.isUnderlineText = false
                ds.bgColor = Color.TRANSPARENT
            }
        }, span1Index, span1Index + span1.length, 0)
        spanBuilder.setSpan(object : ClickableSpan() {
            override fun onClick(widget: View) {
                val i = Intent(this@LoginActivity, MeiTuanWebActivity::class.java)
                i.putExtra("title", "隐私政策")
                i.putExtra("url", "https://mo.mamiaimall.com/moinfo.html")
                startActivity(i)
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.color = Color.parseColor("#447DFF")
                ds.isUnderlineText = false
                ds.bgColor = Color.TRANSPARENT
            }

        }, span2Index, span2Index + span2.length, 0)
        binding.privacyContent.apply {
            movementMethod = LinkMovementMethod.getInstance()
            setText(spanBuilder, TextView.BufferType.SPANNABLE)
        }
    }

    /**
     * 企业微信登录在Android14上 这行代码导致崩溃：iwwapi.registerApp(schema)
     */
    private fun registerWechat() {

        try {
            iwwapi = WWAPIFactory.createWWAPI(this)
            iwwapi.registerApp(schema)
        } catch (e: Exception) {
            e.printStackTrace()
            binding.wechatLogin.visibility = View.INVISIBLE




        }
    }

    private fun checkToken() {
        if (LocalStorage.getToken().isNotEmpty()) {
            startActivity(Intent(this, MainActivity2::class.java))
            finish()
        }
    }

    private fun showUserNameAndPwd() {
        val rmbPassword = LocalStorage.mmkvWithId("account_info").getBoolean("remember_pwd", false)
        if (rmbPassword) {
            binding.checkBoxView.setChecked(true)

            val userName = LocalStorage.mmkvWithId("account_info").getString("user_name", "")
            val password = LocalStorage.mmkvWithId("account_info").getString("password", "")
            binding.userName.setText(userName)
            binding.password.setText(password)
        }
    }


    //检查用到的第三方SDK是否引导用户同意隐私合规
    private fun checkAppAgreePrivacy() {

        val agreePrivacy = LocalStorage.getBoolean("agree_privacy", false)
        if (!agreePrivacy) {
            //清理token，重新登录
            LocalStorage.putToken("")
        }


    }


    private fun login(userName: String?, password: String?, code: String?) {
        spawnScope {
            val res = await { retrofit.getDefaultService().login(userName, password, code,"Android") }

            if (res.ok()) {
                setSliderMenu(res.data)
                LocalStorage.put("user_info", res.data)
                LocalStorage.putToken(res.data?.userToken ?: "")
                LocalStorage.mmkvWithId("account_info").putString("user_name", userName)
                LocalStorage.mmkvWithId("account_info").putString("password", password)
                startActivity(Intent(this, MainActivity2::class.java))
                finish()
            } else {
                ToastUtils.showShort(res.msg)
            }


        }
    }

    private fun setSliderMenu(data: UserInfo?) {
        if (data == null) return
        val currentSelectedMenu = data.menuList.find { it.selected }
        val menuId = currentSelectedMenu?.menuId ?: "-1"
        LocalStorage.putString("selected_slider_menu", menuId)

    }
}