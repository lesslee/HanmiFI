package com.hanmi.mos.index.entity;

import com.google.gson.annotations.SerializedName;

public class SliderMenuInfo {
    @SerializedName("projectId")
    private String menuId = "";

    @SerializedName("projectTitle")
    private String menuText = "";

    @SerializedName("picUrl")
    private String iconNormalUrl = "";
    @SerializedName("selectedPicUrl")
    private String iconSelectedUrl = "";

    private boolean status;
    private boolean selected;

    @SerializedName("applyNumber")
    private int countTips;




    public boolean getStatus() {
        return status;
    }

    public String getMenuId() {
        return menuId;
    }

    public String getMenuText() {
        return menuText;
    }

    public String getIconNormalUrl() {
        return iconNormalUrl;
    }

    public String getIconSelectedUrl() {
        return iconSelectedUrl;
    }

    public Boolean getSelected() {
        return selected;
    }

    public void setSelected(Boolean selected) {
        this.selected = selected;
    }

    public int getCountTips() {
        return countTips;
    }




}
