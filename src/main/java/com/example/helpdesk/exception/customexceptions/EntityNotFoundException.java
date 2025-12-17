package com.example.helpdesk.exception.customexceptions;


import com.example.helpdesk.exception.ErrorCode;

public class EntityNotFoundException extends BaseException {
    
    public EntityNotFoundException(String message) {
        super(ErrorCode.ENTITY_NOT_FOUND, message);
    }
    
    public EntityNotFoundException(String entityName, Object id) {
        super(ErrorCode.ENTITY_NOT_FOUND, 
              String.format("%s with id %s not found", entityName, id));
    }
}

