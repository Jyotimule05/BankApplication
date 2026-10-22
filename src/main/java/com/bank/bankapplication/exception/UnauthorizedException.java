package com.bank.bankapplication.exception;

public class UnauthorizedException  extends RuntimeException{

    public UnauthorizedException(String message){
        super(message);
    }
}
