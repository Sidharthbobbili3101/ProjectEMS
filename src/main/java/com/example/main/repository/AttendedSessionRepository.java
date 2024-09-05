package com.example.main.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.main.entity.AttendedSession;
import com.example.main.entity.Employee;
import com.example.main.entity.Sessions;

public interface AttendedSessionRepository extends JpaRepository<AttendedSession, Long> {

	Optional<AttendedSession> findByEmployeeAndSession(Employee employee, Sessions session);

	long countByEmployeeEmployeeIdAndStatus(String employeeId, String string);

}
