package com.hanmi.fis.index.entity;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class InspectInfo {
    /**
     * "title": "学术运营no75",
     *         "applyCode": "no75",
     *         "imageUrl": null,
     *         "applyAddress": "地址",
     *         "applyLecturer": "张山,张山",
     *         "hospitalName": "医院",
     *         "inspectName": "高风险",
     *         "inspectId": 3,
     *         "checkList": []
     */

    private String title;
    private String applyCode;
    private String applyId;
    private String imageUrl;
    private String applyAddress;
    private String applyLecturer;
    private String hospitalName;
    private String inspectName;
    private String inspectId;//1 低 2中 3高
    @SerializedName("checkList")
    private List<InspectItemInfo> inspectList;

    @SerializedName("disabled")
    private boolean prohibitedOperation;//true：禁止操作会议

    public String getTitle() {
        return title;
    }

    public String getApplyCode() {
        return applyCode;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getApplyAddress() {
        return applyAddress;
    }

    public String getApplyLecturer() {
        return applyLecturer;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public String getInspectName() {
        return inspectName;
    }

    public String getApplyId() {
        if (applyId==null)return "";
        return applyId;
    }

    /**
     * @return 1 低 2中 3高
     */
    public String getInspectId() {
        if (inspectId==null)return "";
        return inspectId;
    }

    public List<InspectItemInfo> getInspectList() {
        if (inspectList==null)return  new ArrayList<>(0);
        return inspectList;
    }

    public boolean isProhibitedOperation() {
        return prohibitedOperation;
    }
}
