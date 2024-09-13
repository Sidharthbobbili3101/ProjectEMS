package com.example.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.main.entity.TaskFile;

public interface TaskFileRepository extends JpaRepository<TaskFile, Long> {

	List<TaskFile> findByEmployee_EmployeeId(String employeeId);

	List<TaskFile> findByTask_TaskId(String taskId);

}
