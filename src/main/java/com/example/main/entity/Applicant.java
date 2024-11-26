package com.example.main.entity;

import java.io.Serializable;

import jakarta.persistence.Basic;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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
    @Basic(fetch = FetchType.LAZY)
    private byte[] degreeCertificate;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    private byte[] twelthCertificate;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    private byte[] tenthCertificate;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    private byte[] aadhaar;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    private byte[] pan;
}
