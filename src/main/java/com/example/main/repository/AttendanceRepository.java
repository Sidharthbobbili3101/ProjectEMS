package com.example.main.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.main.entity.Attendance;
import com.example.main.entity.Employee;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findByDate(LocalDate date);
    List<Attendance> findByEmployee_EmployeeId(String employeeId);
	Optional<Attendance> findTopByEmployeeAndCheckStatusOrderByCheckInDesc(Employee employee, boolean b);
    
    
    
	
    
      
}
