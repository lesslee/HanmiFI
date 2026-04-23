package com.hanmi.login.entity;

import com.google.gson.annotations.SerializedName;
import com.hanmi.mos.index.entity.SliderMenuInfo;

import java.util.ArrayList;
import java.util.List;

public class UserInfo {

    private String userId="";
    private String userName="";
    private String nickName="";
    private String avatar="";
    private String userNo="";
    private String createTime="";
    private String updateTime="";
    private String userToken="";

    @SerializedName("projectList")
    private List<SliderMenuInfo> menuList;

    public List<SliderMenuInfo> getMenuList() {
        if (menuList==null)return new ArrayList<>(0);
        return menuList;
    }

    public String getUserId() {
        if (userId==null)return "";
        return userId;
    }

    public String getUserName() {
        if (userName==null)return "";
        return userName;
    }

    public String getNickName() {
        if (nickName==null)return "";
        return nickName;
    }

    public String getAvatar() {
        return avatar;
    }

    public String getUserNo() {
        return userNo;
    }

    public String getCreateTime() {
        return createTime;
    }

    public String getUpdateTime() {
        return updateTime;
    }

    public String getUserToken() {
        return userToken;
    }
}
