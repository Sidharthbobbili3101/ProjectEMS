package com.example.main.service;

import java.util.List;

import com.example.main.entity.Employee;
import com.example.main.entity.Rms_Interview;

public interface RmsService {

	public Rms_Interview getInterviewById(int interviewId);

//	public List<Rms_Interview> getInterviewsByEmployeeId(String employeeId);

	public List<Rms_Interview> getAllInterviews();

	Rms_Interview scheduleInterview(Rms_Interview interview, String employeeId, String teamLeadId);

	List<Employee> getEmployees();

	List<Employee> getTeamLeads();

	//List<Employee> getAllEmployees();
	
	
}
