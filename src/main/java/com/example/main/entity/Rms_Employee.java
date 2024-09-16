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
public class Rms_Employee
{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private String employeeId;
	private String firstName;
	private String lastName;
	private String employeeEmail;
	private long phoneNumber;
	private String referencePersonId;
	
	
}
