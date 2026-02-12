package com.example.em_project.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.em_project.dto.Employee;
import com.example.em_project.entity.EmpEntity;
import com.example.em_project.entity.User;
import com.example.em_project.exception.DuplicateResourceException;
import com.example.em_project.exception.EmployeeNotFoundException;
import com.example.em_project.exception.EmployeeValidationException;
import com.example.em_project.repository.EmpRepository;
import com.example.em_project.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class EmpServiceImpl implements EmpService {

    private final EmpRepository empRepository;
    private final UserRepository userRepository;

    public EmpServiceImpl(EmpRepository empRepository, UserRepository userRepository) {
        this.empRepository = empRepository;
        this.userRepository = userRepository;
    }

    /**
     * Helper Method: Security Context se current logged-in user ki ID nikalne ke liye
     */
    private Long getCurrentUserId() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Current logged-in user not found in database"));
        return user.getId();
    }

    /* ================= CREATE ================= */

    @Override
    public String createEmployee(Employee employee) {
        // Validation logic
        validateEmployeeBasicData(employee);

        if (empRepository.existsByPhone(employee.getPhone())) {
            throw new DuplicateResourceException("Phone number already exists: " + employee.getPhone());
        }

        if (empRepository.existsByEmail(employee.getEmail())) {
            throw new DuplicateResourceException("Email already exists: " + employee.getEmail());
        }

        EmpEntity empEntity = new EmpEntity();
        BeanUtils.copyProperties(employee, empEntity);

        // Task 1: Automate User ID
        Long currentUserId = getCurrentUserId();
        empEntity.setCreatedByUserId(currentUserId);
        empEntity.setUpdatedByUserId(currentUserId);

        // Task 2: Set Initial Flag to 'P' (Pending)
        empEntity.setStatus("P");

        empRepository.save(empEntity);
        return "Saved successfully with Pending status";
    }

    /* ================= READ (Filter Deleted) ================= */

    @Override
    public List<Employee> readEmployees() {
        // Task 2: Database se sab uthao par sirf wo dikhao jo 'D' (Deleted) nahi hain
        List<EmpEntity> empEntities = empRepository.findAll();
        
        return empEntities.stream()
                .filter(entity -> !entity.getStatus().equals("D"))
                .map(entity -> {
                    Employee dto = new Employee();
                    BeanUtils.copyProperties(entity, dto);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    /* ================= VERIFY (Task 2 New Endpoint) ================= */

    @Override
    public String verifyEmployee(Long id) {
        EmpEntity empEntity = empRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
        
        // Change flag to 'V' (Valid)
        empEntity.setStatus("V");
        empEntity.setUpdatedByUserId(getCurrentUserId());
        
        empRepository.save(empEntity);
        return "Employee Verified Successfully";
    }

    /* ================= UNVERIFY (NEW) ================= */

    @Override
    public String unverifyEmployee(Long id) {
        EmpEntity empEntity = empRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
        
        // Change flag back to 'P' (Pending)
        empEntity.setStatus("P");
        empEntity.setUpdatedByUserId(getCurrentUserId());
        
        empRepository.save(empEntity);
        return "Employee Unverified Successfully";
    }

    /* ================= SOFT DELETE (Task 2) ================= */

    @Override
    @Transactional
    public boolean deleteEmployee(Long id) {
        EmpEntity empEntity = empRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));

        // Hard delete ki jagah Flag 'D' set kar rahe hain
        empEntity.setStatus("D");
        empEntity.setUpdatedByUserId(getCurrentUserId());
        
        empRepository.save(empEntity);
        return true;
    }

    /* ================= PUT (FULL UPDATE) ================= */

    @Override
    public Employee updateEmployee(Long id, Employee employee) {
        EmpEntity empEntity = empRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));

        validateEmployeeBasicData(employee);
        checkUniquenessForUpdate(empEntity, employee);

        empEntity.setName(employee.getName());
        empEntity.setEmail(employee.getEmail());
        empEntity.setPhone(employee.getPhone());

        // Update audit and status remains same or resets to P if logic requires
        empEntity.setUpdatedByUserId(getCurrentUserId());

        empRepository.save(empEntity);

        Employee updatedDto = new Employee();
        BeanUtils.copyProperties(empEntity, updatedDto);
        return updatedDto;
    }

    /* ================= PATCH (PARTIAL UPDATE) ================= */

    @Override
    public Employee patchEmployee(Long id, Employee employee) {
        EmpEntity empEntity = empRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));

        boolean isUpdated = false;

        if (employee.getName() != null && !employee.getName().trim().isEmpty()) {
            empEntity.setName(employee.getName());
            isUpdated = true;
        }

        if (employee.getPhone() != null && !employee.getPhone().trim().isEmpty()) {
            if (!empEntity.getPhone().equals(employee.getPhone()) && empRepository.existsByPhone(employee.getPhone())) {
                throw new DuplicateResourceException("Phone number already exists");
            }
            empEntity.setPhone(employee.getPhone());
            isUpdated = true;
        }

        if (employee.getEmail() != null && !employee.getEmail().trim().isEmpty()) {
            if (!empEntity.getEmail().equals(employee.getEmail()) && empRepository.existsByEmail(employee.getEmail())) {
                throw new DuplicateResourceException("Email already exists");
            }
            empEntity.setEmail(employee.getEmail());
            isUpdated = true;
        }

        if (isUpdated) {
            empEntity.setUpdatedByUserId(getCurrentUserId());
            empRepository.save(empEntity);
        }

        Employee patchedDto = new Employee();
        BeanUtils.copyProperties(empEntity, patchedDto);
        return patchedDto;
    }

    // Helper: Validations
    private void validateEmployeeBasicData(Employee employee) {
        if (employee == null || isBlank(employee.getName()) || isBlank(employee.getEmail()) || isBlank(employee.getPhone())) {
            throw new EmployeeValidationException("Name, Email, and Phone are mandatory fields.");
        }
    }

    private boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }

    private void checkUniquenessForUpdate(EmpEntity entity, Employee dto) {
        if (!entity.getPhone().equals(dto.getPhone()) && empRepository.existsByPhone(dto.getPhone())) {
            throw new DuplicateResourceException("Phone already exists");
        }
        if (!entity.getEmail().equals(dto.getEmail()) && empRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("Email already exists");
        }
    }
}