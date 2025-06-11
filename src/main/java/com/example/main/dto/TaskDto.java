package com.example.main.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TaskDto {

	private String employeeName;
	private String taskName;
	private String status; // Add status if it's part of EmployeeTask or another field
	private String date; // Use endDate here or modify as needed
	private String role; // <-- add this

}
