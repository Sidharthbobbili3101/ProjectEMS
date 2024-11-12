package com.example.main.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Applicant implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstName;
    private String lastName;
    private String email;
    private String address;
    private String phoneNumber;
    private String collegeName;
    private String fieldOfStudy;
    private Double overallCgpa;
    private String status = "Pending";
    private String uncheckedList;

    // Store the actual document content as BLOBs
    @Lob
    private byte[] degreeCertificate;

    @Lob
    private byte[] twelthCertificate;

    @Lob
    private byte[] tenthCertificate;

    @Lob
    private byte[] aadhaar;

    @Lob
    private byte[] pan;
}
