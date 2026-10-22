package com.bank.bankapplication.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;


@Data
public class RegistrationRequest {


    //private Long id;

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank
    @Size(min = 10,max = 10, message = "Mobile number must be exactly 10 digit")
    @Pattern(regexp = "\\d{10}", message = "Mobile number must contain only 10 digits")
    private String mobileNumber;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private  String password;



//    @NotBlank
//    private String password;
//
//    @NotBlank
//    private String role;


}
