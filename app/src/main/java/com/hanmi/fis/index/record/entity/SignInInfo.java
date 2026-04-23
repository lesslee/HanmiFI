package com.hanmi.fis.index.record.entity;

import com.google.gson.annotations.SerializedName;

public class SignInInfo {
    /**
     * "applyId": 4103,
     * "title": "学术运营no75",
     * "qrcode": "https://testmo.bjhanmi.com.cn/qrcode/2024/04/qrcode_4103.png",
     * "downLoadQrcode": "https://testmo.bjhanmi.com.cn/qrcode/2024/04/qrcode_file_4103.png",
     * "applyAddress": "地址",
     * "applyTime": "2024年02月28日"
     */

    private String applyId;
    private String title;
    @SerializedName("qrcode")
    private String smallQrcodeUrl;//小图
    @SerializedName("downLoadQrcode")
    private String bigQrcodeUrl2;//大图
    private String applyAddress;
    private String applyTime;
    @SerializedName("pageTitle")
    private String applyTitle;


    private String dayTitle;

    public String getApplyId() {
        if (applyId==null)return "";
        return applyId;
    }

    public String getTitle() {
        if (title==null)return "";
        return title;
    }

    public String getApplyTitle() {
        if (applyTitle==null)return "";
        return applyTitle;
    }

    public String getSmallQrcodeUrl() {
        if (smallQrcodeUrl==null)return "";
        return smallQrcodeUrl;
    }

    public String getBigQrcodeUrl2() {
        if (bigQrcodeUrl2==null)return "";
        return bigQrcodeUrl2;
    }

    public String getApplyAddress() {
        if (applyAddress==null)return "";
        return applyAddress;
    }

    public String getApplyTime() {
        if (applyTime==null)return "";
        return applyTime;
    }

    public String getDayTitle() {
        if (dayTitle==null)return "";
        return dayTitle;
    }
}
