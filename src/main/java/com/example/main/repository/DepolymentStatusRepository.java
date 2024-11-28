package com.example.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.main.entity.DeploymentStatus;

@Repository
public interface DepolymentStatusRepository extends JpaRepository<DeploymentStatus, Long> {

	// @SuppressWarnings("unchecked")
	// DeploymentStatus save(DeploymentStatus deploymentStatus);

	List<DeploymentStatus> findByRole(String role);

	

}
