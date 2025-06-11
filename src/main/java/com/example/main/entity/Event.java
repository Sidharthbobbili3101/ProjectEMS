package com.example.main.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Event {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	int eventId;
	String subject;
	String description;
	LocalDateTime dateTime;
	
	private String status;
	
	 @Column(name = "is_status_manual")
	    private Boolean isStatusManual = false;
}
