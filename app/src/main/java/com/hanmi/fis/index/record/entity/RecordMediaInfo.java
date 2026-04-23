package com.hanmi.fis.index.record.entity;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class RecordMediaInfo implements Serializable {

    /**
     * "fileId": "f05def00dc2271eeb93f5532918c0101",
     * "fileUrl": "http://video.hanmiit.com.cn/image/default/07E72FC23CA6471BAD3CA84A2B8431D8-6-2.jpg",
     * "mediaType": "IMAGE",
     * "inDate": null,
     * "number": 0,
     * "content": ""
     */
    @SerializedName("fileId")
    private String mediaId;
    @SerializedName("fileUrl")
    private String mediaPath;
    private String mediaType;
    @SerializedName("inDate")
    private String recordedTime;
    private String number;
    private String content;
    private String duration;
    private String address;

    private int progress;

    public RecordMediaInfo() {
    }

    public RecordMediaInfo(String mediaId, String mediaPath) {
        this.mediaId = mediaId;
        this.mediaPath = mediaPath;
    }

    public String getMediaId() {
        if (mediaId==null)return "";
        return mediaId;
    }

    public String getMediaPath() {
        if (mediaPath ==null)return "";
        return mediaPath;
    }

    public String getMediaType() {
        if (mediaType==null)return "";
        return mediaType;
    }

    public String getRecordedTime() {
        if (recordedTime==null)return "";
        return recordedTime;
    }

    public String getNumber() {
        if (number==null)return "";
        return number;
    }

    public String getContent() {
        if (content==null)return "";
        return content;
    }

    public String getDuration() {
        if (duration==null)return "";
        return duration;
    }

    public String getAddress() {
        if (address==null)return "";
        return address;
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RecordMediaInfo)) return false;

        RecordMediaInfo that = (RecordMediaInfo) o;

        if (!getMediaId().equals(that.getMediaId())) return false;
        return getMediaPath().equals(that.getMediaPath());
    }

    @Override
    public int hashCode() {
        int result = getMediaId().hashCode();
        result = 31 * result + getMediaPath().hashCode();
        return result;
    }
}
