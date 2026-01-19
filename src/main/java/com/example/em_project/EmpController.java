package com.example.em_project;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
public class EmpController {

    @Autowired
    private EmpService employeeService;

    // ---------- GET ----------
    @GetMapping("/emp")
    public List<Employee> getAllEmployees() {
        return employeeService.readEmployees();
    }

    // ---------- POST ----------
    @PostMapping("/emp")
    public String createEmployee(@RequestBody Employee employee) {
        return employeeService.createEmployee(employee);
    }

    // ---------- DELETE ----------
    @DeleteMapping("/emp/{id}")
    public String deleteEmployee(@PathVariable Long id) {
        if (employeeService.deleteEmployee(id)) {
            return "Deleted Successfully";
        }
        return "Not Found";
    }

    // ---------- PUT (FULL UPDATE) ----------
    @PutMapping("/emp/{id}")
    public Employee updateEmployee(
            @PathVariable Long id,
            @RequestBody Employee employee) {
        return employeeService.updateEmployee(id, employee);
    }

    // ---------- PATCH (PARTIAL UPDATE) ----------
    @PatchMapping("/emp/{id}")
    public Employee patchEmployee(
            @PathVariable Long id,
            @RequestBody Employee employee) {
        return employeeService.patchEmployee(id, employee);
    }
}
