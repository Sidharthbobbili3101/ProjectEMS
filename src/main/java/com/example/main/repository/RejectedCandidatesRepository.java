package com.example.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.main.entity.RejectedCandidates;

@Repository
public interface RejectedCandidatesRepository extends JpaRepository<RejectedCandidates, Integer> {

	List<RejectedCandidates> findByRole(String role);
	

}
