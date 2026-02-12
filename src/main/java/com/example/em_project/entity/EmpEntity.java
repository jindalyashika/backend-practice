package com.example.em_project.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Entity
@Data
@Table(name = "employee")
public class EmpEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name cannot be empty")
    @Column(nullable = false)
    private String name;

    @NotBlank(message = "Phone number cannot be empty")
    @Pattern(
        regexp = "^[6-9][0-9]{9}$",
        message = "Invalid phone number"
    )
    @Column(nullable = false, unique = true)
    private String phone;

    @NotBlank(message = "Email cannot be empty")
    @Email(message = "Invalid email format")
    @Column(nullable = false, unique = true)
    private String email;

    /* -------- AUDIT FIELDS -------- */

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    
    @Column(nullable = false, updatable = false)
    private Long createdByUserId;  
    @Column(nullable = false)
    private Long updatedByUserId; 

    /* -------- AUTO SET CREATED TIME -------- */

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
    @Column(nullable = false)
private String status = "P"; // Default: Pending
}
