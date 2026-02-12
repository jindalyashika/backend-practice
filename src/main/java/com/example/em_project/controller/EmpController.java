package com.example.em_project.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.em_project.dto.Employee;
import com.example.em_project.service.EmpService;

@RestController
@RequestMapping("/emp")
public class EmpController {

    private final EmpService employeeService;

    public EmpController(EmpService employeeService) {
        this.employeeService = employeeService;
    }

    // GET - Sab users dekh sakte hain (Lekin ab sirf Active/Pending dikhenge, Deleted nahi)
    @GetMapping
    public List<Employee> getAllEmployees() {
        return employeeService.readEmployees();
    }

    // POST - Employee create karne ke liye (By default 'P' status set hoga backend mein)
    @PostMapping
    public String createEmployee(@RequestBody Employee employee) {
        return employeeService.createEmployee(employee);
    }

    // PATCH - Naya verify endpoint (Status 'P' se 'V' karne ke liye)
    // Isse hum admin ya specific role tak restrict kar sakte hain
    @PatchMapping("/verify/{id}")
    @PreAuthorize("hasRole('ADMIN')") 
    public String verifyEmployee(@PathVariable Long id) {
        return employeeService.verifyEmployee(id);
    }

    // PATCH - NEW: Unverify endpoint (Status 'V' se 'P' karne ke liye)
    @PatchMapping("/unverify/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String unverifyEmployee(@PathVariable Long id) {
        return employeeService.unverifyEmployee(id);
    }

    // DELETE - Soft Delete logic (DB mein 'D' set hoga, record gayab nahi hoga)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteEmployee(@PathVariable Long id) {
        if (employeeService.deleteEmployee(id)) {
            return "Employee marked as Deleted successfully";
        }
        return "Employee Not Found";
    }

    // PUT - Full update ke liye
    @PutMapping("/{id}")
    public Employee updateEmployee(@PathVariable Long id, @RequestBody Employee employee) {
        return employeeService.updateEmployee(id, employee);
    }

    // PATCH - Partial update ke liye
    @PatchMapping("/{id}")
    public Employee patchEmployee(@PathVariable Long id, @RequestBody Employee employee) {
        return employeeService.patchEmployee(id, employee);
    }
}