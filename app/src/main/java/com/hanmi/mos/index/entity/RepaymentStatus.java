package com.hanmi.mos.index.entity;

import com.google.gson.annotations.SerializedName;

public class RepaymentStatus {
    /**
     * "isPopUp": true,
     *         "popUpMessage": "您有一笔还款\\r\\n请到CES还款操作\\r\\n还款操作之后继续使用APP"
     */

    @SerializedName("isPopUp")
    private boolean status;
    @SerializedName("popUpMessage")
    private String message;
    @SerializedName("isPopUpClose")
    private boolean dialogClose;

    public boolean isStatus() {
        return status;
    }

    public String getMessage() {
        if (message==null)return "";
        return message;
    }

    public boolean isDialogClose() {
        return dialogClose;
    }
}
