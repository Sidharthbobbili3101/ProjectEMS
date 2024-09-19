package com.example.main.entity;


import java.util.Set;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Task {

    @Id
    private String taskId;
    private String taskName;
    private String description;
    private String startDate;
    private String endDate;
    private String status;
    private String fileName;

    @ManyToOne
    private Team team;
    
    @ManyToOne
    @JoinColumn(name = "employee_id")
    @JsonBackReference
    private Employee employee;
    
}


    @ManyToOne
    private SubCourse subCourse;

    @ManyToMany(mappedBy = "tasks")
    private Set<Employee> employees; // Many-to-many relationship with Employee
}
