package com.bank.bankapplication.controller;

import com.bank.bankapplication.dto.request.LoginRequest;
import com.bank.bankapplication.dto.request.RegistrationRequest;
import com.bank.bankapplication.dto.response.LoginResponse;
import com.bank.bankapplication.dto.response.RegistrationResponse;
import com.bank.bankapplication.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthController authController;

    //TEST 1: Registration returns HTTP 201
    @Test
    void testRegistrationUserSuccess(){

        RegistrationRequest request = new RegistrationRequest();

        RegistrationResponse response = new RegistrationResponse(
                "User register successfully",
                1L,
                "Jyoti",
                "Mule",
                "jyoti@gmail.com",
                "9876543210"
        );

        when(userService.registerUser(request))
                .thenReturn(response);

        ResponseEntity<RegistrationResponse> result =
                authController.registerUser(request);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertNotNull(result.getBody());

        verify(userService).registerUser(request);
    }

    //Test 2: Login returns HTTP 200
    @Test

    void testLoginUserSuccess(){

        LoginRequest request = new LoginRequest();
        LoginResponse response = new LoginResponse(
                "Login Successful",
                "test-jwt-token",
                1L,
                "jyoti@gmail.com",
                "CUSTOMER"
        );

        when(userService.loginUser(request))
                .thenReturn(response);

        ResponseEntity<LoginResponse> result =
                authController.loginUser(request);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());

        verify(userService).loginUser(request);
    }

}
