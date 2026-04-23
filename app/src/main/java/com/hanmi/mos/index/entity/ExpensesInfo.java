package com.hanmi.mos.index.entity;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class ExpensesInfo {

    private String title="";
    private String applyId="";
    private String applyCode="";
    private String applyMember="";
    private String applyTime="";
    private String lunchTime="";
    private String totalMoney="";
    private String useMoney="";
    private String balance="";
    @SerializedName("orderCount")
    private String mealCount="";
    private List<ExpenseOrderInfo> list;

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

    public String getMealCount() {
        return mealCount;
    }

    public String getBalance() {
        return balance;
    }

    public List<ExpenseOrderInfo> getList() {
        if (list==null)return new ArrayList<>(0);
        return list;
    }



}
