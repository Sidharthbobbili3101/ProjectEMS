package com.example.main.dto;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeDto {
	   private String employeeId;
	    private String firstName;
	    private String lastName;
	    private String employeeEmail;
	    private long phoneNumber;
	    private String jobRole;
	    private String experience;
	    private String status;
	    private String teamName;
	    private String deploymentStatus;
	    private LocalDateTime interviewTime;
}
