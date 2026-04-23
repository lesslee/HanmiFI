package com.hanmi.fis.index.record.entity;

public class LocalPhotoInfo {

    private String path;
    private int type;//type:0 为添加按钮，1为照片

    private long uploadedSize;
    private long totalSize;
    private int progress;

    public LocalPhotoInfo(String path, int type) {
        this.path = path;
        this.type = type;
    }

    public String getPath() {
        if (path==null)return "";
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public long getUploadedSize() {
        return uploadedSize;
    }

    public void setUploadedSize(long uploadedSize) {
        this.uploadedSize = uploadedSize;
    }

    public long getTotalSize() {
        return totalSize;
    }

    public void setTotalSize(long totalSize) {
        this.totalSize = totalSize;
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
        if (!(o instanceof LocalPhotoInfo)) return false;

        LocalPhotoInfo that = (LocalPhotoInfo) o;

        if (getType() != that.getType()) return false;
        return getPath() != null ? getPath().equals(that.getPath()) : that.getPath() == null;
    }

    @Override
    public int hashCode() {
        int result = getPath() != null ? getPath().hashCode() : 0;
        result = 31 * result + getType();
        return result;
    }
}
