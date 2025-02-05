package com.example.main.entity;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Bdm_TappedClient {
	@Id
	private String clientname;
	private String tappedperson;
	private int date;
	private String status;
	private String role;
	

}
