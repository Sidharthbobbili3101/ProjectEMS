package com.example.main.entity;

import java.sql.Date;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeploymentStatus {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long deploymentId;

	private int clientId;

	private String clientName;

	private String clientLocation;

	private String employeeId;

	private String employeeName;

	private Date dateOfJoin;

	private String interviewStatus;

	private String role;

	private Integer totalRounds;

	private Integer noOfRoundsHeld;
	
	private Date interviewDate;
	
	private String reason;

}
