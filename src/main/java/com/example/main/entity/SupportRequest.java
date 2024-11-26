package com.example.main.entity;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
//@ToString
public class SupportRequest {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private int ticketId;
	
	private String subject;
	private String description;
	private Boolean status;
    @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss") // Specify the format
	private LocalDateTime dateTime;
	private String postedBy; 
}

