package com.example.main.entity;

import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SubCourse {

    @Id
    private String subCourseName;
    private int subCourseDuration;

    @ManyToOne
    private Course course;

    @OneToMany(mappedBy = "subCourse")
    private Set<Task> tasks = new HashSet<>();
}