package com.example.em_project.exception;

// For resource not found (404)
public class EmployeeNotFoundException extends EmployeeException {
    public EmployeeNotFoundException(String message) {
        super(message);
    }
    
    // Convenience constructor
    public EmployeeNotFoundException(Long id) {
        super("Employee not found with id: " + id);
    }
}