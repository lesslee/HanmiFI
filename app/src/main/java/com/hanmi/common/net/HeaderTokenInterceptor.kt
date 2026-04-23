package com.hanmi.common.net

import android.text.TextUtils
import com.blankj.utilcode.util.ActivityUtils
import com.hanmi.common.utils.LocalStorage
import com.hanmi.login.AuthenticationActivity


import okhttp3.Headers
import okhttp3.Interceptor
import okhttp3.Response
import okio.Buffer
import okio.EOFException
import org.json.JSONObject
import java.nio.charset.Charset
import java.nio.charset.UnsupportedCharsetException

class HeaderTokenInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {

        val token = LocalStorage.getToken()
        if (token.isEmpty()) {
            return chain.proceed(chain.request())
        }
        val request =
            chain.request().newBuilder().addHeader("Authorization", "Bearer $token").build()


        val response=chain.proceed(request)
        checkToken(response)


        return response
    }

    private fun gotoAuthenticationUI() {

        ActivityUtils.startActivity(AuthenticationActivity::class.java)
    }


    private fun checkToken(response: Response) {
        val responseBody = response.body
        val contentLength = responseBody!!.contentLength()
        val contentType = responseBody.contentType()



        if (!bodyEncoded(response.headers)) {

            val source = responseBody.source()
            source.request(Long.MAX_VALUE)
            val buffer = source.buffer


            var charset: Charset = Charset.forName("UTF-8")
            if (contentType != null) {
                try {
                    charset = contentType.charset(Charset.forName("UTF-8"))!!
                } catch (e: UnsupportedCharsetException) {
                    e.printStackTrace()
                    return
                }
            }


            if (!isPlaintext(buffer)) {
                return
            }


            if (contentLength.toInt() != 0) {
                val json = buffer.clone().readString(charset)
                if (!TextUtils.isEmpty(json)) {
                    try {
                        val code = JSONObject(json).getInt("code")


//                         println("${response.request.url},$json")

                        if (code == 9000) {
                            gotoAuthenticationUI()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }

        }

    }

    private fun isPlaintext(buffer: Buffer): Boolean {
        try {
            val prefix = Buffer()

            val byteCount = if (buffer.size < 64) {
                buffer.size
            } else {
                64
            }

            buffer.copyTo(prefix, 0, byteCount)

            for (i in 0 until 16) {
                if (prefix.exhausted()) {
                    break
                }
                val codePoint = prefix.readUtf8CodePoint()
                if (Character.isISOControl(codePoint) && !Character.isWhitespace(codePoint)) {
                    return false
                }
            }

            return true
        } catch (e: EOFException) {
            e.printStackTrace()
            return false
        }
    }

    private fun bodyEncoded(headers: Headers): Boolean {
        val contentEncoding = headers["Content-Encoding"]
        return contentEncoding != null && !contentEncoding.endsWith("identity", true)
    }


}