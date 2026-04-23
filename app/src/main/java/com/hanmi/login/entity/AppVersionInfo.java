package com.hanmi.login.entity;

import com.google.gson.annotations.SerializedName;

public class AppVersionInfo {
    @SerializedName("url")
    private String apkUrl;
    @SerializedName("version_name")
    private String versionName;
    @SerializedName("version_code")
    private int versionCode;
    @SerializedName("describe")
    private String description;




    public String getApkUrl() {
        if (apkUrl==null)return "";
        return apkUrl;
    }

    public String getVersionName() {
        if (versionName==null)return "";
        return versionName;
    }

    public int getVersionCode() {
        return versionCode;
    }

    public String getDescription() {
        if (description==null)return "";
        return description;
    }
}
