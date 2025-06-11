package com.example.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.main.entity.Deployment;
import com.example.main.entity.Employee;

@Repository
public interface DeploymentRepository extends JpaRepository<Deployment, Long>{
	 List<Deployment> findByDeploymentStatus(String deploymentStatus);

	List<Deployment> findByEmployee_Team_TeamLeadId(String teamLeadId);

	Deployment findTopByEmployeeOrderByDeploymentIdDesc(Employee emp);

}
