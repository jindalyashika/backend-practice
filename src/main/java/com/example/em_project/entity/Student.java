package com.example.em_project.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Data
@EqualsAndHashCode(callSuper = true)
@Table(name = "student_details")
@PrimaryKeyJoinColumn(name = "user_id")
public class Student extends User {
    @Column(nullable = false)
    private String motherName;

    @Column(nullable = false)
    private String fatherName;

    @Column(nullable = false)
    private String RollNo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verified_by_teacher_id")
    private Teacher verifiedByTeacher;
}
