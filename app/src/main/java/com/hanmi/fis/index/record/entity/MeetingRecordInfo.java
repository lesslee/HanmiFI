package com.hanmi.fis.index.record.entity;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class MeetingRecordInfo implements Serializable {
    /**
     *"typeId": 15,
     *"applyId": 4103,
     *"longitude": "",
     *"latitude": "",
     *"inDate": "2024-03-06 17:01:24",
     *"applyLongitude": "40.08493",
     *"applyLatitude": "116.566336",
     *"uploadType": "IMAGE",
     *"uploadTips": "拍照要求：必须全部人头显示在照片中； 拍照时自动记录为会议开始时间，如果想修改会议 开始时间结束时手动修改.",
     *"isVerifyPositioning": false,
     *"verifyDistance": 0,
     *"verifyErrorMessage": null,
     *"isShowGPS": false,
     */

    private String typeId;
    private String applyId;
    @SerializedName("longitude")
    private String mobileLongitude;
    @SerializedName("latitude")
    private String mobileLatitude;
    @SerializedName("inDate")
    private String recordedTime;
    @SerializedName("applyLongitude")
    private String targetLongitude;
    @SerializedName("applyLatitude")
    private String targetLatitude;
    private String uploadType;
    private String uploadTips;
    @SerializedName("isVerifyPositioning")
    private boolean verifyPositioning;
    private String verifyDistance;
    private String verifyErrorMessage;
    @SerializedName("isShowGPS")
    private boolean showGps;
    @SerializedName("list")
    private List<RecordMediaInfo> mediaList;
    private boolean applyCompleted;
    @SerializedName("isPopUp")
    private boolean showDialog;
    @SerializedName("popUpMessage")
    private String dialogMessageText;
    @SerializedName("highlightStr")
    private String highlightText;
    @SerializedName("isPopUpClose")
    private boolean closedDialog;
    @SerializedName("maxImageNum")
    private int maxImageCount;
    private String address;

    public boolean isShowDialog() {
        return showDialog;
    }

    public String getDialogMessageText() {
        return dialogMessageText;
    }

    public String getHighlightText() {
        return highlightText;
    }

    public boolean isClosedDialog() {
        return closedDialog;
    }

    public int getMaxImageCount() {
        return maxImageCount;
    }

    public String getTypeId() {
        return typeId;
    }

    public String getApplyId() {
        return applyId;
    }

    public String getMobileLongitude() {
        return mobileLongitude;
    }

    public String getMobileLatitude() {
        return mobileLatitude;
    }

    public String getRecordedTime() {
        return recordedTime;
    }

    public String getAddress() {
        if (address==null)return "";
        return address;
    }

    public double getTargetLongitude() {
        if (targetLongitude==null || targetLongitude.isEmpty()){
            targetLongitude="0";
        }
        return Double.parseDouble(targetLongitude);
    }

    public double getTargetLatitude() {

        if (targetLatitude==null || targetLatitude.isEmpty()){
            targetLatitude="0";
        }
        return Double.parseDouble(targetLatitude);

    }

    public String getUploadType() {
        return uploadType;
    }

    public String getUploadTips() {
        return uploadTips;
    }

    public boolean isVerifyPositioning() {
        return verifyPositioning;
    }

    public String getVerifyDistance() {
        return verifyDistance;
    }

    public String getVerifyErrorMessage() {
        return verifyErrorMessage;
    }

    public boolean isShowGps() {
        return showGps;
    }

    public List<RecordMediaInfo> getMediaList() {
        if ((mediaList==null))return new ArrayList<>(0);
        return mediaList;
    }

    public boolean isApplyCompleted() {
        return applyCompleted;
    }
}
