package com.example.main.dto;


import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClientHistoryDto {
    private List<String> employeeNames;
    private String interviewStatus;
    private LocalDateTime date;
    private String companyName;
} 