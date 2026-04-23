package com.hanmi.mos.index.entity;

public class PaymentReminderInfo {


    private boolean isOpen;
    private String url;

    private String popImg;

    private int width;

    private int height;

    public boolean isOpen() {
        return isOpen;
    }

    public String getUrl() {
        if (url==null)return "";
        return url;
    }

    public String getPopImg() {
        if (popImg==null)return "";
        return popImg;
    }

    public int getHeight() {
        return height;
    }

    public int getWidth() {
        return width;
    }
}
