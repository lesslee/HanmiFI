package com.hanmi.fis.index.entity;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class MeetingMenuInfo implements Serializable {
    /**
     * "typeId": 1,
     * "isDrop": false,
     * "defaultImageUrl": "https://testmo.bjhanmi.com.cn/images/check/i/1.png",
     * "imageUrl": "https://testmo.bjhanmi.com.cn/images/check/1.png",
     * "isExist": false,
     * "content": "",
     * "title": "会议地点",
     * "parentId": 19,
     * "isTab": false,
     * "uploadType": 0,
     * "isData": false,
     * "status":true,
     * "data": []
     */
    private String typeId;
    @SerializedName("isDrop")
    private boolean drop;
    private String defaultImageUrl;
    private String imageUrl;
    @SerializedName("isExist")
    private boolean exist;
    private String content;
    private String title;
    private int parentId;
    @SerializedName("isTab")
    private boolean tab;
    private String uploadType;
    @SerializedName("isData")
    private boolean data;
    private List<MeetingMenuInfo> dataList;
    private String buttonName;
    @SerializedName("status")
    private boolean enableStatus;
    @SerializedName("statusMessage")
    private String enableStatusText;

    @SerializedName("isOpenUpload")
    private boolean uploadImage;
    @SerializedName("startTime")
    private long uploadImgTime;
    private String errorMessage;
    @SerializedName("isShowGPS")
    private boolean isNeedGps;
    private String tagImageUrl;

    public String getTypeId() {
        if (typeId==null)return "";
        return typeId;
    }

    public boolean isDrop() {
        return drop;
    }

    public String getDefaultImageUrl() {
        return defaultImageUrl;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public boolean isExist() {
        return exist;
    }

    public String getContent() {
        return content;
    }

    public String getTitle() {
        return title;
    }

    public int getParentId() {
        return parentId;
    }

    public boolean isTab() {
        return tab;
    }

    public String getUploadType() {
        return uploadType;
    }

    public boolean isData() {
        return data;
    }

    public List<MeetingMenuInfo> getDataList() {
        if (dataList==null)return new ArrayList<>(0);
        return dataList;
    }

    public String getButtonName() {
        return buttonName;
    }

    public boolean enableStatus() {
        return enableStatus;
    }

    public String getEnableStatusText() {
        return enableStatusText;
    }



    public boolean isUploadImage() {
        return uploadImage;
    }

    public long getUploadImgTime() {
        return uploadImgTime;
    }

    public String getErrorMessage() {
        if (errorMessage==null)return "";
        return errorMessage;
    }

    public String getTagImageUrl() {
        if (tagImageUrl==null)return "";
        return tagImageUrl;
    }

    public boolean isNeedGps() {
        return isNeedGps;
    }


}
