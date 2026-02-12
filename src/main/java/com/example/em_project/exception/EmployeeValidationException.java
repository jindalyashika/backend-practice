package com.example.em_project.exception;

// For validation errors (400)
public class EmployeeValidationException extends EmployeeException {
    public EmployeeValidationException(String message) {
        super(message);
    }
}