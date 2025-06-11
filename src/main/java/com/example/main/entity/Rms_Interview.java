package com.example.main.entity;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Rms_Interview {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int interviewId;

	private String employeeName;
	private String employeeEmail;
	private String reference;
	private LocalDateTime interviewDateTime;
	private String interviewLocation;
	private String employeePackage;
	private String interviewStatus = "Pending";
	private String jobRole;
	private String interviewMode;
	private String interviewPackage;
	
	
	  private String panCardPath; // Path for the Pan Card
	    private String aadharCardPath; // Path for the Aadhar Card

	    @ElementCollection
	    private List<String> certificatePaths; // Paths for the certificates

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "team_lead_id", nullable = false)
	@JsonIgnore
	private Employee teamLead;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "company_id") // Make sure this column exists in the DB
	private Bdm_Client bdmClient;

}
