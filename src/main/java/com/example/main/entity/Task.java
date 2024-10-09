package com.example.main.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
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

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int taskId;
    private String taskName;
    private String description;
    private String endDate;

    @ManyToOne
    @JoinColumn(name = "team_team_name")
    private Team team; // Correctly mapped as a String

    @ManyToOne
    @JsonBackReference // Reference to avoid cyclic reference during serialization
    private Employee employee;

    @ManyToOne
    private EmployeeTask employeeTask;

    @ManyToOne
    private SubCourse subCourse; // Many tasks can belong to one sub-course
}
