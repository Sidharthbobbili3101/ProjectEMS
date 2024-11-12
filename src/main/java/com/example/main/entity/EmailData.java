package com.example.main.entity;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmailData {

	private String subject;
	private String body;
	private List<String> employeeIds;
	private Integer clientId;
}
