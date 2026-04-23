package com.hanmi.fis.index.record.entity;

import com.google.gson.annotations.SerializedName;

public class SignInMeetingInfo {
    /**
     * "applyId": 4103,
     * "title": "学术运营no75",
     * "applyCode": "no75",
     * "applyAddress": "地址",
     * "applyTime": "2024年02月28日",
     * "position": "-",
     * "team": "-",
     * "signinCount": "1人"
     */

    private String applyId;
    private String title;
    private String applyCode;
    private String applyAddress;
    private String applyTime;
    @SerializedName("position")
    private String jobPosition;
    private String team;
    @SerializedName("signinCount")
    private String signInCount;

    public String getApplyId() {
        return applyId;
    }

    public String getTitle() {
        return title;
    }

    public String getApplyCode() {
        return applyCode;
    }

    public String getApplyAddress() {
        return applyAddress;
    }

    public String getApplyTime() {
        return applyTime;
    }

    public String getJobPosition() {
        return jobPosition;
    }

    public String getTeam() {
        return team;
    }

    public String getSignInCount() {
        return signInCount;
    }
}
