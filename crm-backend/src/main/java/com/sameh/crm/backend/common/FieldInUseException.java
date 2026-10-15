package com.sameh.crm.backend.common;

public class FieldInUseException extends RuntimeException {

    public FieldInUseException(String message){
        super(message);
    }

}
