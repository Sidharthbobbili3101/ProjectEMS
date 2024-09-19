package com.example.main.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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

    // Relationship to Employee
    @ManyToOne(fetch = FetchType.EAGER)
    @JsonBackReference
    private Employee employee;

    // Relationship to Task
    @ManyToOne
    @JoinColumn(name = "task_id")
    private Task task;
}
