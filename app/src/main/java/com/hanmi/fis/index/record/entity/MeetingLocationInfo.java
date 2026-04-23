package com.hanmi.fis.index.record.entity;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class MeetingLocationInfo {
    private String longitude;
    private String latitude;
    private String address;
    @SerializedName("list")
    private List<ImageInfo> imageList;

    public String getLongitude() {
        if (longitude == null) return "";
        return longitude;
    }

    public String getLatitude() {
        if (latitude == null) return "";
        return latitude;
    }

    public String getAddress() {
        if (address == null) return "";
        return address;
    }

    public List<ImageInfo> getImageList() {
        if (imageList == null) return new ArrayList<>(0);
        return imageList;
    }

    public static class ImageInfo {
        @SerializedName("fileId")
        private String imageId;
        @SerializedName("fileUrl")
        private String imageUrl;

        public String getImageId() {
            if (imageId == null) return "";
            return imageId;
        }

        public String getImageUrl() {
            if (imageUrl == null) return "";
            return imageUrl;
        }
    }

}
