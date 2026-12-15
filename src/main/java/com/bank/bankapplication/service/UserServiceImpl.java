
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
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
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

    // Register new customer
    @Override
    public RegistrationResponse registerUser(
            RegistrationRequest registrationRequest) {

        String email = registrationRequest.getEmail()
                .trim()
                .toLowerCase();

        String mobileNumber =
                registrationRequest.getMobileNumber().trim();

        // Check duplicate email
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException(
                    "Email already registered");
        }

        // Check duplicate mobile number
        if (userRepository.existsByMobileNumber(mobileNumber)) {
            throw new DuplicateResourceException(
                    "Mobile number already registered");
        }

        UserEntity user = new UserEntity();

        user.setFirstName(
                registrationRequest.getFirstName().trim());

        user.setLastName(
                registrationRequest.getLastName().trim());

        user.setEmail(email);
        user.setMobileNumber(mobileNumber);

        // Always store an encoded password
        user.setPassword(
                passwordEncoder.encode(
                        registrationRequest.getPassword()));

        // Default customer role
        user.setRole("CUSTOMER");

        // Save customer in database
        UserEntity savedUser = userRepository.save(user);

        logger.info("Customer registered successfully: {}",
                savedUser.getEmail());

        return new RegistrationResponse(
                "User registered successfully",
                savedUser.getId(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                savedUser.getEmail(),
                savedUser.getMobileNumber()
        );
    }

    // Login customer using email or mobile number
    @Override
    @Transactional(readOnly = true)
    public LoginResponse loginUser(LoginRequest loginRequest) {

        // Validate request
        if (loginRequest == null
                || loginRequest.getLogin() == null
                || loginRequest.getLogin().isBlank()
                || loginRequest.getPassword() == null
                || loginRequest.getPassword().isBlank()) {

            throw new UnauthorizedException(
                    "Email/mobile and password are required");
        }

        String login = loginRequest.getLogin().trim();
        UserEntity user;

        // Find customer using email or mobile
        if (login.contains("@")) {

            String email = login.toLowerCase();

            user = userRepository.findByEmail(email)
                    .orElseThrow(() ->
                            new UnauthorizedException(
                                    "Invalid email/mobile or password"));

        } else {

            user = userRepository.findByMobileNumber(login)
                    .orElseThrow(() ->
                            new UnauthorizedException(
                                    "Invalid email/mobile or password"));
        }

        // Verify password using PasswordEncoder
        if (!passwordEncoder.matches(
                loginRequest.getPassword(),
                user.getPassword())) {

            logger.warn("Login failed: invalid credentials");

            throw new UnauthorizedException(
                    "Invalid email/mobile or password");
        }

        // Generate JWT token after successful authentication
        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole());

        logger.info("Customer login successful: {}",
                user.getEmail());

        // Send login success email without failing login
        try {
            emailService.sendLoginSuccessEmail(user.getEmail());

        } catch (Exception e) {
            logger.error(
                    "Login succeeded, but email sending failed");
        }

        // Return successful login response
        return new LoginResponse(
                "Login Successful",
                token,
                user.getId(),
                user.getEmail(),
                user.getRole()
        );
    }
}
