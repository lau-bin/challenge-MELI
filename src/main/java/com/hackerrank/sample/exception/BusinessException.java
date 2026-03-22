package com.hackerrank.sample.exception;

public class BusinessException extends RuntimeException {
    String errorCode;

    public BusinessException(BusinessError error){
        super(error.getMessage());
        this.errorCode = error.getCode();
    }

    public String getErrorCode(){
        return errorCode;
    }
}
