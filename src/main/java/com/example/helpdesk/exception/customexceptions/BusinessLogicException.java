package com.example.helpdesk.exception.customexceptions;


import com.example.helpdesk.exception.ErrorCode;

public class BusinessLogicException extends BaseException {
    public BusinessLogicException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }
}

