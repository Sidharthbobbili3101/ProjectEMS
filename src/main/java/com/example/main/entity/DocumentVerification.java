package com.example.main.entity;
import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DocumentVerification {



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
	    private BigDecimal overallCgpa;

	    private String degreeCertificatePath;
	    private String twelfthCertificatePath;
	    private String tenthCertificatePath;
	    private String aadhaarPath;
	    private String panPath;

	    private String confirmation;

	    // Getters and setters
	}

