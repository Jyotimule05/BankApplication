package com.bank.bankapplication.dto.response;

import lombok.Data;

@Data
public class RegistrationResponse {

//private String token;

private String message;
private Long userId;
private String firstName;
private String lastName;
private String email;
private String mobileNumber;

public RegistrationResponse(String message,
                            Long userId,
                            String firstName,
                            String lastName,
                            String email,
                            String mobileNumber){

    this.message= message;
    this.userId = userId;
    this.firstName = firstName;
    this.lastName = lastName;
    this.email = email;
    this.mobileNumber = mobileNumber;
}
}
