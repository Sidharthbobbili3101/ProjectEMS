package com.example.main.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeTaskStatus {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String status; // Status can be 'Complete' or 'Incomplete'
	
	
//	// Relationship to Employee
//	@ManyToOne(fetch = FetchType.EAGER)
//	@JsonBackReference
//	private Employee employee;
//
//	// Relationship to Task
//	@ManyToOne
//	private Task task;

}
