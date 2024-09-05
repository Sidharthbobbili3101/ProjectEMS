package com.example.main.entity;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "attendances")
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    @JsonBackReference
    private Employee employee;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Column(name = "check_in", nullable = true)
    private LocalTime checkIn;

    @Column(name = "check_out", nullable = true)
    private LocalTime checkOut;

    @Column(name = "attendance_status", nullable = true)
    private String attendanceStatus;

    @Column(name = "working_hours", nullable = true)
    private Long workingHours;
    
    @Column(name = "checkStatus", nullable = false)
    private boolean checkStatus;

    public void setCheckOut(LocalTime checkOut) {
        this.checkOut = checkOut;
        calculateWorkingHours();
    }

    private void calculateWorkingHours() {
        if (this.checkIn != null && this.checkOut != null) {
            Duration duration = Duration.between(this.checkIn, this.checkOut);
            this.workingHours = duration.toHours();
        } else {
            this.workingHours = 0L;
        }
    }
}
