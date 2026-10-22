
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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger logger =
            LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;

    // Constructor injection
    public UserServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            EmailService emailService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.emailService = emailService;
    }

    // Register user
    @Override
    public RegistrationResponse registerUser(
            RegistrationRequest registrationRequest) {

        if (userRepository.existsByEmail(
                registrationRequest.getEmail())) {
            throw new DuplicateResourceException(
                    "Email already registered");
        }

        if (userRepository.existsByMobileNumber(
                registrationRequest.getMobileNumber())) {
            throw new DuplicateResourceException(
                    "Mobile number already registered");
        }

        UserEntity user = new UserEntity();

        user.setFirstName(registrationRequest.getFirstName());
        user.setLastName(registrationRequest.getLastName());
        user.setEmail(registrationRequest.getEmail());
        user.setMobileNumber(registrationRequest.getMobileNumber());

        // Encrypt password
        user.setPassword(
                passwordEncoder.encode(
                        registrationRequest.getPassword()));

        // Set default role
        user.setRole("CUSTOMER");

        // Save user
        UserEntity savedUser = userRepository.save(user);

        return new RegistrationResponse(
                "User registered successfully",
                savedUser.getId(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                savedUser.getEmail(),
                savedUser.getMobileNumber()
        );
    }

    // Login user
    @Override
    public LoginResponse loginUser(LoginRequest loginRequest) {

        String login = loginRequest.getLogin();

        if (login == null || login.isBlank()) {
            throw new UnauthorizedException(
                    "Invalid email/mobile or password");
        }

        UserEntity user;

        // Find user by email or mobile number
        if (login.contains("@")) {
            user = userRepository.findByEmail(login)
                    .orElseThrow(() ->
                            new UnauthorizedException(
                                    "Invalid email/mobile or password"));
        } else {
            user = userRepository.findByMobileNumber(login)
                    .orElseThrow(() ->
                            new UnauthorizedException(
                                    "Invalid email/mobile or password"));
        }

        // Check password
        boolean passwordMatches = passwordEncoder.matches(
                loginRequest.getPassword(),
                user.getPassword());

        if (!passwordMatches) {
            throw new UnauthorizedException(
                    "Invalid email/mobile or password");
        }

        // Generate JWT token
        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole());

        // Send login success email using EmailServiceImpl
        try {
            emailService.sendLoginSuccessEmail(user.getEmail());

            logger.info(
                    "Login success email sent to: {}",
                    user.getEmail());

        } catch (Exception e) {
            logger.error(
                    "Login successful, but email could not be sent to: {}",
                    user.getEmail(),
                    e);
        }

        // Return login response
        return new LoginResponse(
                "Login Successful",
                token,
                user.getId(),
                user.getEmail(),
                user.getRole()
        );
    }
}
