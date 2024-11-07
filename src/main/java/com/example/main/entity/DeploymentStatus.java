package com.example.main.entity;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeploymentStatus {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long deploymentId;

	private Integer clientId;
	
	private String clientName;

	private String employeeId;

	private String employeeName;

	private String status;

	private String role;

	private String additionalInfo;

//	@ManyToMany
//	@JoinTable(name = "deployment_employees", joinColumns = @JoinColumn(name = "deployment_id"), inverseJoinColumns = @JoinColumn(name = "employee_id"))
//	private List<Employee> employees;

}
