package com.hanmi.common.widgets

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.AttributeSet
import android.webkit.GeolocationPermissions
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.blankj.utilcode.util.AppUtils
import com.blankj.utilcode.util.ToastUtils
import com.hanmi.common.utils.DialogXUtils
import com.hanmi.common.utils.picture.PictureUtils
import com.hjq.permissions.OnPermissionCallback
import com.hjq.permissions.XXPermissions
import com.luck.picture.lib.entity.LocalMedia

@SuppressLint("SetJavaScriptEnabled")
class HMWebView : WebView {


    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    )


    init {

        settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true


        }
        webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest?
            ): Boolean {

                val url = request?.url?.toString() ?: ""
                if (url.startsWith("tel:")) {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse(url))
                    context.startActivity(intent)
                    return true
                }
                if (url.startsWith("weixin:")) {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    context.startActivity(intent)
                    return true
                }

                view.loadUrl(url)
                return true
            }


        }

        webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>,
                fileChooserParams: FileChooserParams
            ): Boolean {

                if (fileChooserParams.acceptTypes.contains("image/*")) {

                    requestImagesPermission { allGranted ->
                        if (allGranted) {
                            PictureUtils.open(
                                context,
                                cancel = { filePathCallback.onReceiveValue(arrayOf(Uri.parse(""))) }) {
                                if (it.isNotEmpty()) {
                                    val imagePath = getImageUri(it[0])
                                    if (imagePath.isNotEmpty()) {
                                        filePathCallback.onReceiveValue(arrayOf(Uri.parse(imagePath)))

                                    } else {
                                        //没有将图片发送给h5，必须发送空字符作为结果，否则H5页面再次打开相册，无任何效果
                                        filePathCallback.onReceiveValue(arrayOf(Uri.parse("")))
                                        ToastUtils.showShort("打开图片失败")
                                    }

                                }

                            }
                        }else{
                            filePathCallback.onReceiveValue(arrayOf(Uri.parse("")))
                        }
                    }


                } else {
                    ToastUtils.showShort("只能打开图片")
                }

                return true
            }


            override fun onGeolocationPermissionsShowPrompt(
                origin: String?,
                callback: GeolocationPermissions.Callback?
            ) {
                //H5页面请求地理位置权限
                callback?.invoke(origin, true, false)
                super.onGeolocationPermissionsShowPrompt(origin, callback)
            }

        }


    }


    private fun getImageUri(media: LocalMedia): String {

        if (media.compressPath != null) {
            if (media.compressPath.startsWith("/")) {
                return "file://${media.compressPath}"
            }
            if (media.compressPath.startsWith("content://")) {
                return media.compressPath
            }
        }

        if (media.path != null) {
            if (media.path.startsWith("/")) {
                return "file://${media.path}"
            }
            if (media.path.startsWith("content://")) {
                return media.path
            }

        }

        return ""
    }


    private fun requestImagesPermission(block: (allGranted: Boolean) -> Unit) {
        val permissionList = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= 33 &&
            AppUtils.getAppTargetSdkVersion() >= 33
        ) {
            permissionList.add(Manifest.permission.READ_MEDIA_IMAGES)

        } else {
            permissionList.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }

        if (Build.VERSION.SDK_INT >= 34) {
            permissionList.add(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
        }
        permissionList.add(Manifest.permission.CAMERA)

        XXPermissions.with(context).permission(permissionList)
            .unchecked()
            .request(object : OnPermissionCallback {

                override fun onGranted(permissions: MutableList<String>, allGranted: Boolean) {
                    if (!allGranted) {
                        ToastUtils.showShort("获取部分权限成功，但部分权限未正常授予")
                        return
                    }
                    block(true)
                }

                override fun onDenied(permissions: MutableList<String>, doNotAskAgain: Boolean) {
                    block(false)
                    if (doNotAskAgain) {
                        // 如果是被永久拒绝就跳转到应用权限系统设置页面
                        DialogXUtils.showMessageDialog(
                            "相机或图片权限被永久拒绝了，需要您手动授予权限",
                            "是",
                            "否",
                            {
                                XXPermissions.startPermissionActivity(context, permissions)
                            })
                    } else {
                        ToastUtils.showShort("图片和相机权限获取失败")
                    }
                }
            })
    }


}