package com.example.main.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SessionsDTO {
    private int classId;
    private int classDuration; // Duration in minutes
    private LocalDate classDate;
    private LocalTime startTime;
    private LocalTime endTime;
}
