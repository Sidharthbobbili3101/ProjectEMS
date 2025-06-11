package com.example.main.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.main.entity.Interview;
import com.example.main.entity.Team;

public interface InterviewRepository extends JpaRepository<Interview, Long> {

	Interview findTopByTeamOrderByInterviewTimeDesc(Team team);

	List<Interview> findByTeam(Team team);
	
}

