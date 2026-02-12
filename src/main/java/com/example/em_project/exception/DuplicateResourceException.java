package com.example.em_project.exception;

// For duplicate data (409 Conflict)
public class DuplicateResourceException extends EmployeeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}