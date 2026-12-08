package com.example.musiclog.global.execption;

public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
