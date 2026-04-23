package com.hanmi.fis.index.entity;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class FisMeetingInfo implements Serializable {
    /**
     *  "applyId": 4106,
     *         "title": "飞检no1003",
     *         "applyCode": "no1003",
     *         "approveTime": "2024-01-10",
     *         "applyAddress": "广州市第一人民医院",
     *         "applyLecturer": "王雨教授,张三",
     *         "recorded": 0,
     *         "completed": false,
     *         "usedName": "继续记录",
     *         "inspectName": "低风险",
     *         "inspectId": 1
     */

    private String applyId;
    private String title;
    private String applyCode;
    private String approveTime;
    private String hospitalName;
    private String applyAddress;
    private String applyLecturer;
    private boolean recorded;
    private boolean completed;//true:已完成，false:进行中
    private String usedName;
    private String inspectName;
    private String picCount;
    private int inspectId;
    @SerializedName("isSpotCheck")
    private boolean spotCheck;//是否飞检

    @SerializedName("disabled")
    private boolean prohibitedOperation;//true：禁止操作会议
    @SerializedName("isMultipleAddress")
    private boolean multiAddress;


    public String getApplyId() {
        if (applyId==null)return "";
        return applyId;
    }

    public void setApplyId(String applyId) {
        this.applyId = applyId;
    }

    public String getTitle() {
        if (title==null)return "";
        return title;
    }

    public String getApplyCode() {
        return applyCode;
    }

    public String getApproveTime() {
        return approveTime;
    }

    public String getApplyAddress() {
        if (applyAddress==null)return "";
        return applyAddress;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public String getApplyLecturer() {
        return applyLecturer;
    }

    public boolean isRecorded() {
        return recorded;
    }


    public boolean isCompleted() {
        return completed;
    }

    public String getInspectName() {
        if (inspectName==null)return "";
        return inspectName;
    }

    public String getPicCount(){
        return picCount;
    }

    public int getInspectId() {
        return inspectId;
    }

    public String getUsedName() {
        if (usedName==null)return "";
        return usedName;
    }

    public boolean isSpotCheck() {
        return spotCheck;
    }

    public boolean isProhibitedOperation() {
        return prohibitedOperation;
    }

    public boolean isMultiAddress() {
        return multiAddress;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FisMeetingInfo)) return false;
        FisMeetingInfo that = (FisMeetingInfo) o;
        return getApplyId() != null ? getApplyId().equals(that.getApplyId()) : that.getApplyId() == null;
    }

    @Override
    public int hashCode() {
        return getApplyId() != null ? getApplyId().hashCode() : 0;
    }
}
