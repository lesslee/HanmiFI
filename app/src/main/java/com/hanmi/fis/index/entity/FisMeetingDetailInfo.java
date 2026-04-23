package com.hanmi.fis.index.entity;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class FisMeetingDetailInfo {
    /**
     *"applyId": 4103,
     *"title": "学术运营no75",
     *"applyCode": "no75",
     *"applyAddress": "地址",
     *"applyLecturer": "张山,张山",
     *"departmentName": "外科",
     *"hospitalName": "医院",
     *"laborWorkMony": "100(含税)",
     *"approveTime": "2024/01/10",
     *"menu": []
     */

    private String applyId;
    private String title;
    private String applyCode;
    private String applyAddress;
    private String applyLecturer;
    private String departmentName;
    private String hospitalName;
    private String laborWorkMoney;
    private String approveTime;
    @SerializedName("menu")
    private List<MeetingMenuInfo> menuList;

    public String getApplyId() {
        if (applyId==null)return "";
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

    public String getApplyLecturer() {
        return applyLecturer;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public String getLaborWorkMoney() {
        return laborWorkMoney;
    }

    public String getApproveTime() {
        return approveTime;
    }

    public List<MeetingMenuInfo> getMenuList() {
        if (applyId==null)return new ArrayList<>(0);
        return menuList;
    }
}
