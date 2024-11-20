package com.example.main.dto;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeInterviewDetailsDto {
	@Id
    private int interviewId; // Add interviewId here
	 private String employeeName;
	    private String employeeEmail;
	    private String reference;
	    private String interviewStatus;
	    private String jobRole;
	    //confirmation mail
//	    private String recipientEmail;
//	    private String employeeName;

}
