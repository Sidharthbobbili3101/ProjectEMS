package com.example.main.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TeamScreeningDto {
    private String teamName;
    private String screeningDate;
    private String teamLeadName;
    private String status;
    
    private int screeningCount;
    private List<EmployeePerformanceDto> employees;
}
