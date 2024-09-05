package com.example.main.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AttendedSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String status = "Not Attended"; // Default status

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id")
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id")
    private Sessions session;

    private boolean taskCompleted = false; // Default task completion status

    // Method to mark the session as attended
    public void markAsAttended() {
        this.status = "Attended";
    }

    // Method to mark the task as completed
    public void markTaskAsCompleted() {
        this.taskCompleted = true;
    }
//    private boolean attended;
}
