package com.example.main.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmailConfirmationDto {
    private String recipientEmail;
    private String employeeName;
    // If needed, you can also include other fields from EmployeeInterviewDetailsDto
//    private Integer interviewId; // or any other relevant fields
}

