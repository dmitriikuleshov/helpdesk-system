package com.example.helpdesk.exception.customexceptions;


import com.example.helpdesk.exception.ErrorCode;

public class ConflictException extends BaseException {
    public ConflictException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }
}

