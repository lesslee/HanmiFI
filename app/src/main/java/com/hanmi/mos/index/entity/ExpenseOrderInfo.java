package com.hanmi.mos.index.entity;

import com.google.gson.annotations.SerializedName;

public class ExpenseOrderInfo {
    /**
     *  "orderId": "1726844204782702619",
     *  "firstBusinessName": "餐饮",
     *  "secondBusinessName": "团购",
     *  "shopName": "粒上皇（祥云小镇店）",
     *  "totalRealAmount": 0,
     *  "payStatus": 32,
     *  "createTime": "2023-11-21 14:09:03"
     */
    private String orderId="";
    private String typeName="";
    private String firstBusinessName="";
    private String secondBusinessName="";
    private String shopName="";
    private String totalRealAmount="";
    private String totalPayAmountName="";
    private String payStatus="";
    @SerializedName("statusName")
    private String payStatusName="";
    private String createTime="";

    public String getTypeName() {
        return typeName;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getFirstBusinessName() {
        return firstBusinessName;
    }

    public String getSecondBusinessName() {
        return secondBusinessName;
    }

    public String getShopName() {
        return shopName;
    }

    public String getTotalRealAmount() {
        return totalRealAmount;
    }

    public String getTotalPayAmountName() {
        return totalPayAmountName;
    }

    public String getPayStatus() {
        return payStatus;
    }

    public String getPayStatusName() {
        return payStatusName;
    }

    public String getCreateTime() {
        return createTime;
    }
}
