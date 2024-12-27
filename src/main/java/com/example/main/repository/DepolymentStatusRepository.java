package com.example.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.main.entity.DeploymentStatus;

@Repository
public interface DepolymentStatusRepository extends JpaRepository<DeploymentStatus, Long> {

	// @SuppressWarnings("unchecked")
	// DeploymentStatus save(DeploymentStatus deploymentStatus);

	List<DeploymentStatus> findByRole(String role);


	@Query("SELECT ds.clientId, ds.clientName, ds.dateOfJoin, ds.employeeName, ds.interviewStatus, ds.interviewDate " +
		       "FROM DeploymentStatus ds WHERE ds.role = :role")
		List<Object[]> findByRole1(String role);


}
