package com.hanmi.fis.index.record.entity;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class SignInEntity {

    @SerializedName("info")
    private SignInMeetingInfo meetingInfo;

    @SerializedName("dataList")
    private List<SignInPersonnelInfo> personnelList;

    @SerializedName("pageTitle")
    private String meetingTitle;

    private String signType;

    private String signInRateText;
    public String getMeetingTitle() {
        if (meetingTitle==null)return "";
        return meetingTitle;
    }

    public String getSignInRateText() {
        return signInRateText;
    }

    public String getSignType() {
        if (signType==null)return "";
        return signType;
    }

    public SignInMeetingInfo getMeetingInfo() {
        return meetingInfo;
    }

    public List<SignInPersonnelInfo> getPersonnelList() {
        if (personnelList==null)return new ArrayList<>(0);
        return personnelList;
    }
}
