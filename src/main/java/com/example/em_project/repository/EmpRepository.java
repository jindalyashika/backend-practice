// employee database query
package com.example.em_project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.em_project.entity.EmpEntity;

@Repository
public interface EmpRepository extends JpaRepository<EmpEntity, Long> {
    boolean existsByPhone(String phone);
    boolean existsByEmail(String email);
}
