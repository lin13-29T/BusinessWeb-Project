package com.businessweb.backend.error;

import org.springframework.http.HttpStatus;

public class BusinessException extends RuntimeException {

    private final String code;
    private final String userMessage;
    private final HttpStatus status;

    public BusinessException(String code, String userMessage, HttpStatus status) {
        super(code);
        this.code = code;
        this.userMessage = userMessage;
        this.status = status;
    }

    public BusinessException(String code, String userMessage) {
        this(code, userMessage, HttpStatus.BAD_REQUEST);
    }

    public String getCode()        { return code; }
    public String getUserMessage() { return userMessage; }
    public HttpStatus getStatus()  { return status; }
}