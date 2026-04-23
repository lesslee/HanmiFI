package com.hanmi.fis.index.record.entity;

import com.google.gson.annotations.SerializedName;

/**
 * 阿里云视频点播认证token相关信息
 */
public class VodAuthInfo {

    /**
     * id": 5,
     *"RoleArn": "acs:ram::1142321046826531:role/ramosstest",
     *"RoleSessionName": "oss_service",
     *"RequestId": "03FF89D1-E5E1-52D7-8A42-6AFF4B11427C",
     *"Arn": "acs:ram::1142321046826531:role/ramosstest/oss_service",
     *"AssumedRoleId": "330321636238776787:oss_service",
     *"SecurityToken": "CAIS9AF1q6Ft5B2yfSjIr5DPGYz8g6dq8JaMNnDztkUBefVUm5PEpzz2IHtMf3NpB+sYtP8/m29W6fYdlqJ0UIRyXkHec8p748yxSqlmutKT1fau5Jko1beHewHKeTOZsebWZ+LmNqC/Ht6md1HDkAJq3LL+bk/Mdle5MJqP+/UFB5ZtKWveVzddA8pMLQZPsdITMWCrVcygKRn3mGHdfiEK00he8Tomtf7kmJTEtkSO1gOnkbYvyt6vcsT+Xa5FJ4xiVtq55utye5fa3TRYgxowr/wu1/Ydp2yZ5IrNXAYPvEXZKYjO+9hoNxRla7MmC2XwGFFhIBYSGoABd0im+1aglTxTRO6G8jFO6MZL5qKknFk740cTY20xjAgSaY5tjCfByiTql1ESn1qVVLHCvjjWINie3hvFJN9p1kP/0n5DEf6ZgdESmAzMDxDbJaEpZDGk5G3b5H1NUiTd6L5Xlt4e0nyCOnaj2Y//aBu9yH1FAFjmeWP0PVkIcOA=",
     *"AccessKeyId": "STS.NSzR6HnxKGTg4VBRETuzxtVoE",
     *"AccessKeySecret": "6GDkPbDoXHPJRvf5VSjRnDP8ooUE4oczJZiNK5ZNDCHF",
     *"Expiration": "2022-09-07 11:13:57",
     *"status": 1,
     *"organization_id": 103,
     *"create_time": "2022-09-07 10:43:56"
     */

    @SerializedName("RoleArn")
    private String roleArn;
    @SerializedName("RoleSessionName")
    private String roleSessionName;
    @SerializedName("RequestId")
    private String RequestId;
    @SerializedName("Arn")
    private String Arn;
    @SerializedName("AssumedRoleId")
    private String AssumedRoleId;
    @SerializedName("SecurityToken")
    private String securityToken;
    @SerializedName("Expiration")
    private String expiration;
    @SerializedName("AccessKeyId")
    private String accessKeyId;
    @SerializedName("AccessKeySecret")
    private String accessKeySecret;


    public String getRoleArn() {
        return roleArn;
    }

    public String getRoleSessionName() {
        return roleSessionName;
    }

    public String getRequestId() {
        return RequestId;
    }

    public String getArn() {
        return Arn;
    }

    public String getAssumedRoleId() {
        return AssumedRoleId;
    }

    public String getSecurityToken() {
        if (securityToken==null)return "";
        return securityToken;
    }

    public String getExpiration() {
        if (expiration==null)return "";
        return expiration;
    }

    public String getAccessKeyId() {
        if (accessKeyId==null)return "";
        return accessKeyId;
    }

    public String getAccessKeySecret() {
        if (accessKeySecret==null)return "";
        return accessKeySecret;
    }

    @Override
    public String toString() {
        return "VideoAuthInfo{" +
                "roleArn='" + roleArn + '\'' +
                ", roleSessionName='" + roleSessionName + '\'' +
                ", RequestId='" + RequestId + '\'' +
                ", Arn='" + Arn + '\'' +
                ", AssumedRoleId='" + AssumedRoleId + '\'' +
                ", SecurityToken='" + securityToken + '\'' +
                ", Expiration='" + expiration + '\'' +
                '}';
    }
}
