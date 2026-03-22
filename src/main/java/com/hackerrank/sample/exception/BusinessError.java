package com.hackerrank.sample.exception;

public enum BusinessError {
    SOME_ERROR("CODE", "MSG");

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
