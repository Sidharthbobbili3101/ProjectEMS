package com.example.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.main.entity.DeployedCandidates;

@Repository
public interface DeployedCandidatesRepository  extends JpaRepository<DeployedCandidates, Long>{

	List<DeployedCandidates> findByRole(String role);
	

}
