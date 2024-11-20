package com.example.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.main.entity.Leave;

@Repository
public interface LeaveRepository extends JpaRepository<Leave, Long> {


    // Find leaves by employeeId
    List<Leave> findByEmployee_EmployeeId(String employeeId);

}
