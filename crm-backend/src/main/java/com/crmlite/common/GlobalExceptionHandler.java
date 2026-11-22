package com.crmlite.common;


import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import com.crmlite.domains.auth.exceptions.TokenValidationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);


    public static class ErrorResponse{
        
        String[] messages;

        public ErrorResponse(String[] messages){
            this.messages = messages;
        }

        public ErrorResponse(String message){
            this.messages = new String[]{message};
        }

        public String[] getMessages() {
            return messages;
        }

    }

    private void logError(Throwable thr){
        Throwable rootCause = NestedExceptionUtils.getMostSpecificCause(thr);
        StackTraceElement stackTraceElement = rootCause.getStackTrace()[thr.getStackTrace().length-1];
        LOGGER.error("error", rootCause);
    }


    @ExceptionHandler(FieldInUseException.class)
    public ResponseEntity<ErrorResponse> handleFieldInUse(FieldInUseException ex){
        ErrorResponse errorResponse = new ErrorResponse(ex.getMessage());
        logError(ex);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> argumentNotValid(MethodArgumentNotValidException exception){
        List<String> errorList = new ArrayList<>();
        exception.getBindingResult().getAllErrors().forEach(
            error->{
                String errorField = ((FieldError)error).getField();
                String errorMessage = error.getDefaultMessage();
                errorList.add(errorField + " : " + errorMessage);
            }
        );
        String[] errorArr = new String[errorList.size()];
        errorArr = errorList.toArray(errorArr);
        logError(exception);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(errorArr));
    }


    @ExceptionHandler(Throwable.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Throwable thrw){
        logError(thrw);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ErrorResponse("Internal error occurs !"));
    }

    @ExceptionHandler(TokenValidationException.class)
    public ResponseEntity<ErrorResponse> handleRefreshTokenValidationException(TokenValidationException ex){
        logError(ex);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(AuthenticationException ex){
        logError(ex);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ErrorResponse("You are not authorized"));
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEntityNotFoundException(EntityNotFoundException ex) {
        logError(ex);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatusException(ResponseStatusException ex) {
        logError(ex);
        return ResponseEntity.status(ex.getStatusCode())
                .body(new ErrorResponse(ex.getReason() == null ? "Request failed" : ex.getReason()));
    }
  
    @ExceptionHandler(EntityExistsException.class)
    public ResponseEntity<ErrorResponse> handleEntityExistsException(EntityExistsException ex) {
        logError(ex);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDined(AuthorizationDeniedException ex){
        logError(ex);
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse("Operation not allowed"));
    }

    


}
