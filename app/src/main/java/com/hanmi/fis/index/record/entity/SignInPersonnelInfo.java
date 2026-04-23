package com.hanmi.fis.index.record.entity;

import com.bin.david.form.annotation.SmartColumn;
import com.bin.david.form.annotation.SmartTable;
import com.bin.david.form.data.format.bg.ICellBackgroundFormat;
import com.google.gson.annotations.SerializedName;
@SmartTable(name="会议签到表")
public class SignInPersonnelInfo {
    /**
     * "username": "王测试",
     * "department": "科室",
     * "position": "职位",
     * "hospital": "医院",
     * "mobile": "15101152185"
     */
    private int id;
    @SmartColumn(id =1,name = "姓名",fixed = true,minHeight = 40)
    private String username;
    @SmartColumn(id =3,name = "科室",minHeight = 40)
    private String department;
    @SmartColumn(id =4,name = "职务",minHeight = 40)
    @SerializedName("position")
    private String jobPosition;
    @SmartColumn(id =2,name = "单位",minHeight = 40)
    private String hospital;
    @SmartColumn(id =5,name = "手机",minHeight = 40)
    private String mobile;
    @SmartColumn(id =6,name = "时间",minHeight = 40)
    private String time;
    @SmartColumn(id =7,name = "距离",minHeight = 40)
    private String distance;

    private boolean isRed;

    private boolean isMakeUp;

    private String nameColor;
    private String timeColor;
    private String distanceColor;

    public SignInPersonnelInfo() {
    }

    public SignInPersonnelInfo(int id,String username, String hospital, String department, String jobPosition, String mobile,String time,String distance,boolean isRed,boolean isMakeUp,String nameColor,String timeColor,String distanceColor) {
        this.id=id;
        this.username = username;
        this.hospital = hospital;
        this.department = department;
        this.jobPosition = jobPosition;
        this.mobile = mobile;
        this.time=time;
        this.distance = distance;
        this.isRed = isRed;
        this.isMakeUp = isMakeUp;
        this.nameColor=nameColor;
        this.timeColor=timeColor;
        this.distanceColor=distanceColor;
    }

    public boolean getIsRed() {
        return isRed;
    }

    public boolean isMakeUp() {
        return isMakeUp;
    }


    public String getTime() {
        return this.time;
    }

    public String getDistance() {
        return distance;
    }

    public String getUsername() {
        return username;
    }

    public String getDepartment() {
        return department;
    }

    public String getJobPosition() {
        return jobPosition;
    }

    public String getHospital() {
        return hospital;
    }

    public String getMobile() {
        return mobile;
    }

    public int getId() {
        return id;
    }

    public String getNameColor() {
        return nameColor;
    }

    public String getTimeColor() {
        return timeColor;
    }

    public String getDistanceColor() {
        return distanceColor;
    }
}
