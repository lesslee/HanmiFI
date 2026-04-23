package com.hanmi.mos.index.entity;

import java.io.Serializable;

public class MeetingInfo implements Serializable {

    private String title="";
    private String applyId="";
    private String applyCode="";
    private String applyMember="";
    private String applyTime="";
    private String lunchTime="";
    private String endTime="";
    private String totalMoney="";
    private String useMoney="";
    private String balance="";
    private String userId="";

    public String getTitle() {
        return title;
    }

    public String getApplyId() {
        return applyId;
    }

    public String getApplyCode() {
        return applyCode;
    }

    public String getApplyMember() {
        return applyMember;
    }

    public String getApplyTime() {
        return applyTime;
    }

    public String getLunchTime() {
        return lunchTime;
    }

    public String getTotalMoney() {
        return totalMoney;
    }

    public String getUseMoney() {
        return useMoney;
    }

    public String getBalance() {
        return balance;
    }

    public String getUserId() {
        return userId;
    }

    public String getEndTime() {
        return endTime;
    }
}
