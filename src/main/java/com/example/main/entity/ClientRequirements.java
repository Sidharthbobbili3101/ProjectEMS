package com.example.main.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;



	@Entity
	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public class ClientRequirements {

	    @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    private String clientName;
	    private String clientLocation;
	    private String requiredRole;

	    private Integer experience;

	    private String skills; // comma-separated values

	    private Integer openings;

	    private String noticePeriod; // e.g., Immediate, 15 Days

	    private Double budget; // in LPA or CTC

	    private String description;

	    private LocalDate createdDate;

	
	}


