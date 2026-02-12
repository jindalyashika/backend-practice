//login output with token and user details
package com.example.em_project.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    
    private String token;
    private String type = "Bearer";
    private Long expiresIn;  // Seconds
    private String email;
    private String role;
    private Long userId;
}