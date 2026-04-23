package com.hanmi.common.net;

public class ResponseResult<T>{

    private String  code;

    private T data;

    private String msg;

    public String getCode() {
        if (code==null)return "";
        return code;
    }

    public boolean ok(){
        return "1000".equals(code);
    }

    public boolean isNotOk(){
        return !ok();
    }

    public T getData() {
        return data;
    }

    public String getMsg() {
        if (msg==null)return "";
        return msg;
    }
}
