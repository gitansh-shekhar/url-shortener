package com.url.shortener.Exception;

import org.springframework.http.HttpStatus;

public class ApiException extends RuntimeException{
    private HttpStatus status;
    public ApiException(HttpStatus httpStatus, String invalidCredentials) {
        super(invalidCredentials);
        this.status  = httpStatus;
    }

    public HttpStatus getStatus(){
        return status;
    }

}
