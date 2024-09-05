package com.example.main.entity;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Sessions {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int classId;

    private int classDuration;
    private LocalDate classDate;
    private LocalTime startTime;
    private LocalTime endTime;

    @ManyToOne
    @JsonBackReference(value = "subcourse-sessions")
    private SubCourse subCourse;

    @ManyToOne
    @JoinColumn(name = "team_name")
    @JsonBackReference(value = "team-sessions")
    private Team team;

    
    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<AttendedSession> attendedSessions = new HashSet<>();
    
    // Add this transient field
    @Transient
    private boolean isActive;
}
