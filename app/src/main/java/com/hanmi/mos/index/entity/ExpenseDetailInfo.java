package com.hanmi.mos.index.entity;

import java.util.ArrayList;
import java.util.List;

public class ExpenseDetailInfo {
    /**
     * "title": "第一个申请单",
     *         "applyCode": "no011",
     *         "balance": "￥300",
     *         "useMoney": "￥0",
     *         "createTime": "2023-11-21 16:09:59",
     *         "orderId": "1726842095051833394",
     *         "consumerNames": "pc开发，666，999",
     *         "numOfConsumer": "-",
     *         "orderAmount": 19.2,
     *         "orderAmountName": "￥19.2",
     *         "shopName": "吉野家（双裕南小街店）",
     *         "ticketPicUrls": ["http://p0.meituan.net/shangqitong/c86f8451041c4ce789621865acdf1671.jpeg"]
     */

    private String title="";
    private String applyCode="";
    private String balance="";
    private String useMoney="";
    private String createTime="";
    private String orderId="";
    private String consumerNames="";
    private String numOfConsumer="";
    private String orderAmount="";
    private String orderAmountName="";
    private String shopName="";
    private String typeName="";
    private List<String> ticketPicUrls;

    public String getTitle() {
        return title;
    }

    public String getApplyCode() {
        return applyCode;
    }

    public String getBalance() {
        return balance;
    }

    public String getTypeName() {
        return typeName;
    }

    public String getUseMoney() {
        return useMoney;
    }

    public String getCreateTime() {
        return createTime;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getConsumerNames() {
        return consumerNames;
    }

    public String getNumOfConsumer() {
        return numOfConsumer;
    }

    public String getOrderAmount() {
        return orderAmount;
    }

    public String getOrderAmountName() {
        return orderAmountName;
    }

    public String getShopName() {
        return shopName;
    }

    public List<String> getTicketPicUrls() {
        if (ticketPicUrls==null)return new ArrayList<>(0);
        return ticketPicUrls;
    }
}
