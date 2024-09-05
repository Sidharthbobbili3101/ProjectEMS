package com.example.main.entity;

import java.time.LocalDate;
import java.time.LocalTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateSessionsRequest {
    private LocalDate startDate;  // Start date for sessions
    private LocalDate endDate;    // End date for sessions
    private LocalTime startTime;  // Start time of sessions
    private LocalTime endTime;    // End time of sessions
}
