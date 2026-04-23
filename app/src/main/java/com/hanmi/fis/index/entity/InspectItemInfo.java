package com.hanmi.fis.index.entity;

import com.google.gson.annotations.SerializedName;

public class InspectItemInfo {
    /**
     *  "checkId": 1,
     *             "name": "会议距离",
     *             "content": "照片/录音/小视频地点与会议地点距离是否低于0-1公里？",
     *             "isSuit": true,
     *             "resultId": 0,
     *             "resultName": "否"
     */

    private String checkId;
    private String name;
    private String content;
    @SerializedName("isSuit")
    private boolean suit;
    private String resultId;
    private String resultName;
    private String textColor;



    public String getCheckId() {
        return checkId;
    }

    public String getName() {
        return name;
    }

    public String getContent() {
        return content;
    }

    public boolean isSuit() {
        return suit;
    }

    public String getResultId() {
        return resultId;
    }

    public String getResultName() {
        return resultName;
    }

    public String getTextColor() {
        return textColor;
    }
}
