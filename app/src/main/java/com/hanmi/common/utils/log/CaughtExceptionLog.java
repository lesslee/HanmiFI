package com.hanmi.common.utils.log;

import android.os.Build;

import com.blankj.utilcode.util.AppUtils;
import com.hanmi.common.utils.LocalStorage;
import com.hanmi.common.utils.StackTraceHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;


public class CaughtExceptionLog {


    public String logTime;
    
    public String exceptionCategoryName;
    
    public String operateEntry;
    
    public String logDetail;
    
    public String androidOsVersion;
    
    public String sdkInt;
    
    public String mobileModel;//手机型号
    
    public String mobileBrand;//手机品牌
    
    public String userId;
    
    public String appVersion;//当前app版本

    public CaughtExceptionLog(){


    }


    public CaughtExceptionLog(String exceptionCategoryName, String logTime, String operateEntry, String logDetail) {
        this.exceptionCategoryName = exceptionCategoryName;
        this.logTime = logTime;
        this.operateEntry = operateEntry;
        this.logDetail = logDetail;
        mobileModel = Build.MODEL;
        mobileBrand = Build.BRAND;
        androidOsVersion = Build.VERSION.RELEASE;
        sdkInt = Build.VERSION.SDK_INT + "";
    }

    public static CaughtExceptionLog create(Throwable t, String operateEntry) {
        String exceptName = t.getClass().getName();
        String exceptDetail = StackTraceHelper.INSTANCE.traceToString(t);
        String userId= LocalStorage.INSTANCE.getUserId();
        String appVersion= AppUtils.getAppVersionName();

        CaughtExceptionLog log = new CaughtExceptionLog(exceptName, getNowTimeString(), operateEntry, exceptDetail);
        log.appVersion=appVersion;
        log.userId=userId;
        return log;

    }

    private static String getNowTimeString() {

        try {
            Date now = new Date();
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            return format.format(now);
        } catch (Exception e) {
            return "";
        }

    }


    /**
     * 系统版本(android_os)：13,
     * SDK版本(sdk_int)：33,
     * 手机型号(mobile_model)：SM-S9010,
     * 手机品牌(mobile_brand)：samsung,
     * 账号ID(user_id)：274,
     * App版本(app_version):1.1.8
     */


    public String getLogTime() {
        if (logTime == null) return "";
        return logTime;
    }

    public String getExceptionCategoryName() {
        if (exceptionCategoryName == null) return "";
        return exceptionCategoryName;
    }

    public String getOperateEntry() {
        if (operateEntry == null) return "";
        return operateEntry;
    }

    public String getLogDetail() {
        if (logDetail == null) return "";
        return logDetail;
    }

    public String getAndroidOsVersion() {
        if (androidOsVersion == null) return "";
        return androidOsVersion;
    }

    public String getSdkInt() {
        if (sdkInt == null) return "";
        return sdkInt;
    }

    public String getMobileModel() {
        if (mobileModel == null) return "";
        return mobileModel;
    }

    public String getMobileBrand() {
        if (mobileBrand == null) return "";
        return mobileBrand;
    }

    public String getUserId() {

        if (userId == null) return "";

        return userId;
    }

    public String getAppVersion() {
        if (appVersion == null) return "";
        return appVersion;
    }

    @Override
    public String toString() {
        return "CaughtExceptionLog{" +
                "exceptionCategoryName='" + exceptionCategoryName + '\'' +
                ", logTime='" + logTime + '\'' +
                ", operateEntry='" + operateEntry + '\'' +
                ", logDetail='" + logDetail + '\'' +
                ", androidOsVersion='" + androidOsVersion + '\'' +
                ", sdkInt='" + sdkInt + '\'' +
                ", mobileModel='" + mobileModel + '\'' +
                ", mobileBrand='" + mobileBrand + '\'' +
                ", userId='" + userId + '\'' +
                ", appVersion='" + appVersion + '\'' +
                '}';
    }
}
