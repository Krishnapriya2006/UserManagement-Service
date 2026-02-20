package com.kce.UserMgmtService.exception;

public class ApiException extends RuntimeException {
    public ApiException(String message) {
        super(message);
    }
}
