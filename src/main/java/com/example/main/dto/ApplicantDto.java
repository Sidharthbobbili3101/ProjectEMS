package com.example.main.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApplicantDto {

    private Long id;
    private String firstName;
    private String lastName;
    private String email;

    // The Base64 encoded versions of BLOB fields
    private String degreeCertificate;
    private String aadhaar;
    private String pan;
}

