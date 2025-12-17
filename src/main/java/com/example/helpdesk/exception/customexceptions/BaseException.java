package com.example.helpdesk.exception.customexceptions;

import com.example.helpdesk.exception.ErrorCode;
import lombok.Getter;
import org.springframework.http.HttpStatus;


@Getter
public abstract class BaseException extends RuntimeException {
    
    private final ErrorCode errorCode;
    private final HttpStatus httpStatus;
    
    protected BaseException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = errorCode.getHttpStatus();
    }
}

