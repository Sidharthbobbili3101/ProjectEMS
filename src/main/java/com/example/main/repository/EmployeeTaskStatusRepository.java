package com.example.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.main.entity.EmployeeTaskStatus;

@Repository
public interface EmployeeTaskStatusRepository extends JpaRepository<EmployeeTaskStatus, Long>{

//	List<EmployeeTaskStatus> findByEmployeeId(String employeeId);
	
//    List<EmployeeTaskStatus> findByTask_Id(String taskId);


}
