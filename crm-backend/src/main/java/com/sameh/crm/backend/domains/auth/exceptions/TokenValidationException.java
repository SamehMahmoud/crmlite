package com.sameh.crm.backend.domains.auth.exceptions;

public class TokenValidationException extends RuntimeException{

    private String actualReson; // for logs

    public TokenValidationException(String msg, String actualReson){
        super(msg);
    }

    public TokenValidationException(String msg, String actualReson, Throwable cause){
        super(msg, cause);
    }

    public String getActualReson() {
        return actualReson;
    }

}
