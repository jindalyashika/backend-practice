// employee operation interface
package com.example.em_project.service;

import java.util.List;

import com.example.em_project.dto.Employee;

public interface EmpService {

    String createEmployee(Employee employee);

    List<Employee> readEmployees();

    boolean deleteEmployee(Long id);

    Employee updateEmployee(Long id, Employee employee);     // PUT
    Employee patchEmployee(Long id, Employee employee);      // PATCH
    String verifyEmployee(Long id);
    
    // NEW: Unverify employee (change status from 'V' back to 'P')
    String unverifyEmployee(Long id);
}