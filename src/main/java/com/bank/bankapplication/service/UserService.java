package com.bank.bankapplication.service;

import com.bank.bankapplication.dto.request.LoginRequest;
import com.bank.bankapplication.dto.request.RegistrationRequest;
import com.bank.bankapplication.dto.response.LoginResponse;
import com.bank.bankapplication.dto.response.RegistrationResponse;

public interface UserService {

    RegistrationResponse registerUser(RegistrationRequest registrationRequest);

    LoginResponse loginUser(LoginRequest loginRequest);
}
