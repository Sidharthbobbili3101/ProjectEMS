package com.example.main.entity;

import java.time.LocalDateTime;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Screening {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int screeningid;
	
	private String employeeId;
	private String employeeName;
	private String role;
	private String Feedback;
    private LocalDateTime screeningDate;
    private LocalTime interviewTime;
    private LocalTime interviewEndTime;
    private String status;
    private String link;

    @ManyToOne
    @JoinColumn(name = "team_team_name")
    @JsonBackReference(value = "team-screening") // Back reference for Team
    private Team team;
}
