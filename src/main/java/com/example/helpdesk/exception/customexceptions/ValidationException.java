package com.example.helpdesk.exception.customexceptions;


import com.example.helpdesk.exception.ErrorCode;

public class ValidationException extends BaseException {
    
    public ValidationException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }
}

