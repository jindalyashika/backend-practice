package com.example.em_project;

import java.util.List;

public interface EmpService {

    String createEmployee(Employee employee);

    List<Employee> readEmployees();

    boolean deleteEmployee(Long id);

    Employee updateEmployee(Long id, Employee employee);     // PUT
    Employee patchEmployee(Long id, Employee employee);      // PATCH
}
