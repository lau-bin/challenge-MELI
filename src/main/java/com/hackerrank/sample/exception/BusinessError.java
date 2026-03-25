package com.hackerrank.sample.exception;

public enum BusinessError {
    INVALID_IMAGE_FORMAT("INVALID_IMAGE_FORMAT", "Images only accept png or jpg format.");

    private final String code;
    private final String message;
    BusinessError(String code, String message){
        this.code = code;
        this.message = message;
    }

    public String getCode(){
        return code;
    }
    public String getMessage(){
        return message;
    }
}
