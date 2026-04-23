package com.hanmi.fis.index.entity;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class LectureInfo {

    private String lecturerId;
    private String lecturedName;
    private String avatarUrl;
    private String applyId;
    @SerializedName("isExist")
    private boolean exist;
    @SerializedName("isShowLecturer")
    private boolean showLecturer;

    @SerializedName("isShowGPS")
    private boolean isNeedGps;


    @SerializedName("DataList")
    private List<MeetingMenuInfo> dataList;

    public String getLecturerId() {
        if (lecturerId==null)return "";
        return lecturerId;
    }

    public String getLecturedName() {
        return lecturedName;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public String getApplyId() {
        if (applyId==null)return "";
        return applyId;
    }

    public List<MeetingMenuInfo> getDataList() {
        if (dataList==null)new ArrayList<>(0);
        return dataList;
    }

    public boolean isShowLecturer() {
        return showLecturer;
    }

    public boolean isExist() {
        return exist;
    }


    public boolean isNeedGps() {
        return isNeedGps;
    }
}
