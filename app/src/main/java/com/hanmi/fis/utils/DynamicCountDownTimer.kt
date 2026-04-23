package com.hanmi.fis.utils

import android.os.Handler
import kotlin.jvm.Synchronized
import android.os.Looper
import android.os.Message
import android.os.SystemClock

class DynamicCountDownTimer(
    private var mMillisInFuture: Long,
    private var mCountdownInterval: Long
) {

    //*********Time Constant***********

    /**
     * 1毫秒
     */
    val MILLIS: Long = 1

    /**
     * 1秒
     */
    val SECONDS = 1000 * MILLIS

    /**
     * 1分钟
     */
    val MINUTES = 60 * SECONDS

    /**
     * 1小时
     */
    val HOURS = 60 * MINUTES

    /**
     * 1天
     */
    val DAYS = 24 * HOURS
    //*********Time Constant***********









    private var mStopTimeInFuture: Long = 0
    private var mCancelled = false


    private var isStarting=false


    private var onTickBlock: ((millisUntilFinished: Long) -> Unit)? = null
    private var onFinishBlock: (() -> Unit)? = null





    fun isStarting()=isStarting


    fun setCountdownInterval(countdownInterval: Long) {
        mCountdownInterval = countdownInterval
    }

    fun setMillisInFuture(millisInFuture: Long) {
        mMillisInFuture = millisInFuture
    }

    /**
     * Cancel the countdown.
     *
     * Do not call it from inside CountDownTimer threads
     */
    fun cancel() {
        mHandler.removeMessages(MSG)
        mCancelled = true

        isStarting=false
    }

    /**
     * Start the countdown.
     */
    @Synchronized
    fun start(): DynamicCountDownTimer {
        if (mMillisInFuture <= 0) {
            onFinishBlock?.invoke()
            return this
        }
        mStopTimeInFuture = SystemClock.elapsedRealtime() + mMillisInFuture
        mHandler.sendMessage(mHandler.obtainMessage(MSG))
        mCancelled = false
        isStarting=true
        return this
    }








    fun onTick(block: (millisUntilFinished: Long) -> Unit) {


        onTickBlock = block


    }


    fun onFinish(block: () -> Unit) {
        onFinishBlock = block
    }


    // handles counting down
    private val mHandler: Handler = object : Handler(Looper.getMainLooper()) {
        override fun handleMessage(msg: Message) {
            synchronized(this@DynamicCountDownTimer) {
                val millisLeft = mStopTimeInFuture -
                        SystemClock.elapsedRealtime()
                if (millisLeft <= 0) {

                    onFinishBlock?.invoke()
                } else if (millisLeft < mCountdownInterval) {
                    // no tick, just delay until done
                    sendMessageDelayed(obtainMessage(MSG), millisLeft)
                } else {
                    val lastTickStart = SystemClock.elapsedRealtime()
                    onTickBlock?.invoke(millisLeft)

                    // take into account user's onTick taking time to execute
                    var delay = lastTickStart + mCountdownInterval - SystemClock.elapsedRealtime()

                    // special case: user's onTick took more than interval to
                    // complete, skip to next interval
                    while (delay < 0) {
                        delay += mCountdownInterval
                    }
                    if (!mCancelled) {
                        sendMessageDelayed(obtainMessage(MSG), delay)
                    } else {



                    }
                }
            }
        }
    }



    fun getFormattedTime(millis:Long):Array<String>{
        //val d=millis/ DAYS
//        val h=(millis% DAYS)/ HOURS
        val h=millis/HOURS
        val m=(millis% HOURS)/ MINUTES
        val s=(millis% MINUTES)/ SECONDS


        val hours=if (h<10) "0$h" else h.toString()
        val minutes=if (m<10) "0$m" else m.toString()
        val seconds=if (s<10) "0$s" else s.toString()


        return arrayOf(hours,minutes,seconds)
    }

    companion object {
        private const val MSG = 1
    }





}