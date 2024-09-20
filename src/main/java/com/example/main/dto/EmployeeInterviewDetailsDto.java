package com.example.main.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeInterviewDetailsDto {
	 private String employeeName;
	    private String employeeEmail;
	    private String reference;
	    private String interviewStatus;

}
