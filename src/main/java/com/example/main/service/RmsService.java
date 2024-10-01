package com.example.main.service;

import java.util.List;
import java.util.Optional;

import com.example.main.entity.Employee;
import com.example.main.entity.Rms_Interview;
import com.example.main.dto.EmployeeInterviewDetailsDto;



public interface RmsService {

	public Rms_Interview getInterviewById(int interviewId);

//	public List<Rms_Interview> getInterviewsByEmployeeId(String employeeId);

	public List<Rms_Interview> getAllInterviews();

//	Rms_Interview scheduleInterview(Rms_Interview interview, String employeeId, String teamLeadId);

	List<Employee> getEmployees();

	List<Employee> getTeamLeads();


	Rms_Interview scheduleInterview(Rms_Interview interview, String teamLeadId);

	Optional<Rms_Interview> getInterviewById(Integer interviewId);

	List<EmployeeInterviewDetailsDto> getAllEmployeeInterviewDetails();

	Rms_Interview updateInterviewStatus(Integer interviewId, String status);

	//List<Employee> getAllEmployees();
	Rms_Interview updateInterviewStatus(Integer interviewId, String status);
	
}
