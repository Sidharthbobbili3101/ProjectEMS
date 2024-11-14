package com.example.main.entity;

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
public class RejectedCandidates {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int rejectionId;

	private String employeeId;
	private String employeeName;
	private String role;
	private String clientName;
	private String clientLocation;
	private String interviewStatus;
	private String reason;

}
