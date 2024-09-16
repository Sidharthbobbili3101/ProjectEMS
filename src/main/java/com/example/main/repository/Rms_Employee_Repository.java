package com.example.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.main.entity.Employee;
import com.example.main.entity.Rms_Employee;

public interface Rms_Employee_Repository extends JpaRepository<Rms_Employee, String>
{
//	List<Employee> findByRolesRoleNameNot(String roleName);
//
//  @Query("SELECT e.employeeEmail FROM Employee e")
//	List<String> findAllEmployeeEmails();
//
//
//	boolean existsByEmployeeEmail(String employeeEmail);
//
//	boolean existsByPhoneNumber(long phoneNumber);
//	@Query("SELECT COUNT(e) > 0 FROM Employee e WHERE e.employeeEmail = :email AND e.employeeId <> :employeeId")
//	Boolean existsByEmailAndNotEmployeeId(@Param("email") String email, @Param("employeeId") String employeeId);
//
//	

}
