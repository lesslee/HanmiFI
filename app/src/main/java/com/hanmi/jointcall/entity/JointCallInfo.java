package com.hanmi.jointcall.entity;

public class JointCallInfo {
    /**
     *          "applyId": 4242,
     *         "title": "学术no1182",
     *         "applyCode": "no1182",
     *         "hospitalName": "广州市第一人民医院1",
     *         "applyAddress": "广州市第一人民医院1",
     *         "completed": false,
     *         "typeId": 54,
     *         "buttonName": "去拍照"
     */
    private String applyId;
    private String typeId;
    private String title;
    private String applyCode;
    private String hospitalName;
    private String applyAddress;
    private String buttonName;

    public String getApplyId() {
        if (applyId==null)return "";
        return applyId;
    }

    public String getTypeId() {
        return typeId;
    }

    public String getTitle() {
        return title;
    }

    public String getApplyCode() {
        return applyCode;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public String getApplyAddress() {
        return applyAddress;
    }

    public String getButtonName() {
        return buttonName;
    }
}
