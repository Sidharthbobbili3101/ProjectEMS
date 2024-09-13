package com.example.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.main.entity.Rms_Interview;

@Repository
public interface Rms_Interview_Repository  extends JpaRepository<Rms_Interview, Integer>{

//	List<Rms_Interview> findByEmployee_EmployeeId(String employeeId);

}
