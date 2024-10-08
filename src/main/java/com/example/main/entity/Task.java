package com.example.main.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Task {


public class Task {


	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int taskId;
	private String taskName;
	private String description;
	private String endDate;
	
	@ManyToOne
	@JoinColumn(name = "team_team_name")
	private Team team;  // Correctly mapped as a String
<<<<<<< HEAD


	@ManyToOne
	private Employee employee;

	@ManyToOne
	private EmployeeTask employeeTask;

	@ManyToOne
	private SubCourse subCourse; // Many tasks can belong to one sub-course


//    @ManyToMany(mappedBy = "task")
//    private Set<Employee> employees; // Many-to-many relationship with Employee
=======


	@ManyToOne
	private Employee employee;

	@ManyToOne
	private EmployeeTask employeeTask;

	@ManyToOne
	private SubCourse subCourse; // Many tasks can belong to one sub-course

>>>>>>> a214df6d8478bc95cc72bb2c57ddf74f7ec8da85
}





