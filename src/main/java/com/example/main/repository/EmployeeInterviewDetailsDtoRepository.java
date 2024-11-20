package com.example.main.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.main.dto.EmployeeInterviewDetailsDto;

@Repository
public interface EmployeeInterviewDetailsDtoRepository extends JpaRepository<EmployeeInterviewDetailsDto, Integer>{

}
