package com.hanmi.mos.index.entity;

import com.google.gson.annotations.SerializedName;

public class AnnouncementInfo {
    /**
     * "pic": "https://mo.bjhanmi.com.cn/images/gongao.png",
     *  "title": "3333",
     *  "htmlUrl": "https://mo.bjhanmi.com.cn/news/1.html"
     */

    @SerializedName("pic")
    private String announceUrl="";

    @SerializedName("htmlUrl")
    private String contentUrl="";

    @SerializedName("title")
    private String title="";

    public String getAnnounceUrl() {
        return announceUrl;
    }

    public String getContentUrl() {
        return contentUrl;
    }

    public String getTitle() {
        return title;
    }
}
