package com.bank.bankapplication.dto.response;

import lombok.Data;

@Data
public class LoginResponse {

    private String token;
    private String message;
    private Long userId;
    private String email;
    private String role;


    public LoginResponse(String message,
                         String token,
                         Long userId,
                         String email,
                         String role){
        this.message = message;
        this.token = token;
        this.userId = userId;
        this.email= email;
        this.role = role;
    }
    public LoginResponse(){

    }
}
