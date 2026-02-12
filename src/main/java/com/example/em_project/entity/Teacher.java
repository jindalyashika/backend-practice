package com.example.em_project.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.persistence.PrimaryKeyJoinColumn;

@Entity
@Data
@EqualsAndHashCode(callSuper = true)
@Table(name = "teacher_details")
@PrimaryKeyJoinColumn(name = "user_id")
public class Teacher extends User {
    @Column(nullable = false)
    private String department;
    @Column(nullable = false)
    private String specialization;
    @Column(nullable = false)
    private String experience;
    
}
