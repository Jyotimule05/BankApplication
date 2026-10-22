
package com.bank.bankapplication.service;

import com.bank.bankapplication.dto.request.LoginRequest;
import com.bank.bankapplication.dto.request.RegistrationRequest;
import com.bank.bankapplication.dto.response.LoginResponse;
import com.bank.bankapplication.dto.response.RegistrationResponse;
import com.bank.bankapplication.entity.UserEntity;
import com.bank.bankapplication.exception.DuplicateResourceException;
import com.bank.bankapplication.exception.UnauthorizedException;
import com.bank.bankapplication.repository.UserRepository;

import com.bank.bankapplication.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private UserServiceImpl userService;

    private RegistrationRequest registrationRequest;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        registrationRequest = new RegistrationRequest();
        registrationRequest.setFirstName("Jyoti");
        registrationRequest.setLastName("Mule");
        registrationRequest.setEmail("jyoti@gmail.com");
        registrationRequest.setMobileNumber("9876543210");
        registrationRequest.setPassword("Password123");

        loginRequest = new LoginRequest();
        loginRequest.setLogin("jyoti@gmail.com");
        loginRequest.setPassword("Password123");
    }

    @Test
    void registerUserSuccessfully() {
        when(userRepository.existsByEmail("jyoti@gmail.com"))
                .thenReturn(false);
        when(userRepository.existsByMobileNumber("9876543210"))
                .thenReturn(false);
        when(passwordEncoder.encode("Password123"))
                .thenReturn("encodedPassword");

        UserEntity savedUser = new UserEntity();
        savedUser.setId(1L);
        savedUser.setFirstName("Jyoti");
        savedUser.setLastName("Mule");
        savedUser.setEmail("jyoti@gmail.com");
        savedUser.setMobileNumber("9876543210");
        savedUser.setPassword("encodedPassword");

        when(userRepository.save(any(UserEntity.class)))
                .thenReturn(savedUser);

        RegistrationResponse response =
                userService.registerUser(registrationRequest);

        assertNotNull(response);
        verify(userRepository).save(any(UserEntity.class));
        verify(passwordEncoder).encode("Password123");
    }

    @Test
    void registerUserWithDuplicateEmail() {
        when(userRepository.existsByEmail("jyoti@gmail.com"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> userService.registerUser(registrationRequest)
        );

        verify(userRepository, never()).save(any(UserEntity.class));
    }

    @Test
    void registerUserWithDuplicateMobile() {
        when(userRepository.existsByEmail("jyoti@gmail.com"))
                .thenReturn(false);
        when(userRepository.existsByMobileNumber("9876543210"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> userService.registerUser(registrationRequest)
        );

        verify(userRepository, never()).save(any(UserEntity.class));
    }

    @Test
    void loginUserSuccessfullyWithEmail() {
        UserEntity user = createUser();

        when(userRepository.findByEmail("jyoti@gmail.com"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Password123", "encodedPassword"))
                .thenReturn(true);
        when(jwtService.generateToken("jyoti@gmail.com", user.getRole()))
                .thenReturn("test-jwt-token");

        LoginResponse response = userService.loginUser(loginRequest);

        assertNotNull(response);
        verify(jwtService).generateToken("jyoti@gmail.com", user.getRole());
        verify(emailService).sendLoginSuccessEmail("jyoti@gmail.com");
    }

    @Test
    void loginUserWithWrongPassword() {
        UserEntity user = createUser();

        when(userRepository.findByEmail("jyoti@gmail.com"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Password123", "encodedPassword"))
                .thenReturn(false);

        assertThrows(
                UnauthorizedException.class,
                () -> userService.loginUser(loginRequest)
        );

        verify(emailService, never()).sendLoginSuccessEmail(anyString());
    }

    @Test
    void loginUserWithUnknownEmail() {
        when(userRepository.findByEmail("jyoti@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                UnauthorizedException.class,
                () -> userService.loginUser(loginRequest)
        );

        verify(emailService, never()).sendLoginSuccessEmail(anyString());
    }

    @Test
    void loginUserSuccessfullyWithMobile() {
        UserEntity user = createUser();

        loginRequest.setLogin("9876543210");

        when(userRepository.findByMobileNumber("9876543210"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Password123", "encodedPassword"))
                .thenReturn(true);
        when(jwtService.generateToken("jyoti@gmail.com", user.getRole()))
                .thenReturn("test-jwt-token");

        LoginResponse response = userService.loginUser(loginRequest);

        assertNotNull(response);
        verify(emailService).sendLoginSuccessEmail("jyoti@gmail.com");
    }

    @Test
    void loginUserWithUnknownMobile() {
        loginRequest.setLogin("9999999999");

        when(userRepository.findByMobileNumber("9999999999"))
                .thenReturn(Optional.empty());

        assertThrows(
                UnauthorizedException.class,
                () -> userService.loginUser(loginRequest)
        );

        verify(emailService, never()).sendLoginSuccessEmail(anyString());
    }

    private UserEntity createUser() {
        UserEntity user = new UserEntity();
        user.setId(1L);
        user.setFirstName("Jyoti");
        user.setLastName("Mule");
        user.setEmail("jyoti@gmail.com");
        user.setMobileNumber("9876543210");
        user.setPassword("encodedPassword");
        user.setRole("CUSTOMER");

        return user;
    }
}
