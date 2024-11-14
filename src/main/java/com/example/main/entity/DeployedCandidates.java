package com.example.main.entity;

import java.sql.Date;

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
public class DeployedCandidates {
	
	   @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long deployedId;  // Unique identifier for deployed candidates

	    private String employeeId; 
	    private String employeeName;  
	    private String role;
	    private String clientName;  
	    private String clientLocation;  
	    private Date dateOfJoin; 
	    

}
