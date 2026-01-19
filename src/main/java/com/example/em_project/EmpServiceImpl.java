package com.example.em_project;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class EmpServiceImpl implements EmpService {

    private final EmpRepository empRepository;

    public EmpServiceImpl(EmpRepository empRepository) {
        this.empRepository = empRepository;
    }

    // ---------------- CREATE ----------------
    @Override
    public String createEmployee(Employee employee) {
        EmpEntity empEntity = new EmpEntity();
        BeanUtils.copyProperties(employee, empEntity);
        empRepository.save(empEntity);
        return "Saved successfully";
    }

    // ---------------- READ ----------------
    @Override
    public List<Employee> readEmployees() {
        List<EmpEntity> empEntities = empRepository.findAll();
        List<Employee> employees = new ArrayList<>();

        for (EmpEntity empEntity : empEntities) {
            Employee emp = new Employee();
            emp.setId(empEntity.getId());
            emp.setName(empEntity.getName());
            emp.setEmail(empEntity.getEmail());
            emp.setPhone(empEntity.getPhone());
            employees.add(emp);
        }
        return employees;
    }

    // ---------------- DELETE ----------------
    @Override
    public boolean deleteEmployee(Long id) {
        if (empRepository.existsById(id)) {
            empRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // ---------------- PUT (FULL UPDATE) ----------------
    @Override
    public Employee updateEmployee(Long id, Employee employee) {
        EmpEntity empEntity = empRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        empEntity.setName(employee.getName());
        empEntity.setEmail(employee.getEmail());
        empEntity.setPhone(employee.getPhone());

        empRepository.save(empEntity);

        Employee updatedEmp = new Employee();
        BeanUtils.copyProperties(empEntity, updatedEmp);
        return updatedEmp;
    }

    // ---------------- PATCH (PARTIAL UPDATE) ----------------
    @Override
    public Employee patchEmployee(Long id, Employee employee) {
        EmpEntity empEntity = empRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        if (employee.getName() != null) {
            empEntity.setName(employee.getName());
        }
        if (employee.getEmail() != null) {
            empEntity.setEmail(employee.getEmail());
        }
        if (employee.getPhone() != null) {
            empEntity.setPhone(employee.getPhone());
        }

        empRepository.save(empEntity);

        Employee patchedEmp = new Employee();
        BeanUtils.copyProperties(empEntity, patchedEmp);
        return patchedEmp;
    }
}
