
package com.example.em_project.dto;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
    private String lastName;

    @NotBlank(message = "Contact is required")
    @Pattern(regexp = "^\\+91[6-9]\\d{9}$", 
             message = "Contact must be a valid Indian number starting with +91 followed by 10 digits (first digit 6-9)")
    private String contact;

    @Pattern(regexp = "^(\\+91[6-9]\\d{9})?$", 
             message = "Alternative contact must be a valid Indian number starting with +91 or empty")
    private String alternativeContact;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*[!@#$%^&*(),.?\":{}|<>]).*$",
             message = "Password must contain at least one uppercase letter and one special character")
    private String password;

    @Transient
    @NotBlank(message = "Please confirm your password")
    private String confirmPassword;

    @NotBlank(message = "Please select a role")
    private String role;
}