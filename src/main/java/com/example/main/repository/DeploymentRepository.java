package com.example.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.main.entity.Deployment;

@Repository
public interface DeploymentRepository extends JpaRepository<Deployment, Long>{

	  // Find deployments by employee ID
    List<Deployment> findByEmployee_EmployeeId(String employeeId);

    // Find deployments by team lead ID
    List<Deployment> findByEmployee_Team_TeamLeadId(String teamLeadId);
  List<Deployment> findByDeploymentStatus(String deploymentStatus);

}
