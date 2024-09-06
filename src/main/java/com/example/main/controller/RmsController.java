package com.example.main.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.main.entity.Employee;
import com.example.main.entity.Rms_Interview;
import com.example.main.service.RmsService;

@RestController
public class RmsController {
	
	@Autowired
	private RmsService rmsService;
	
	
	@GetMapping("/getTeamLeads")
	public ResponseEntity<List<Employee>> getTeamLeads() {
		List<Employee> saveEmployee = rmsService.getTeamLeads();
		return new ResponseEntity<List<Employee>>(saveEmployee, HttpStatus.OK);

	}
	
	@GetMapping("/getEmployees")
	public ResponseEntity<List<Employee>> getEmployees() {
		List<Employee> saveEmployee = rmsService.getEmployees();
		return new ResponseEntity<List<Employee>>(saveEmployee, HttpStatus.OK);

	}
	
	

	@PostMapping("/scheduleInterview/{employeeId}/{teamLeadId}")
	public ResponseEntity<Rms_Interview> scheduleInterview(@RequestBody Rms_Interview interview,@PathVariable String employeeId,@PathVariable String teamLeadId) {
		Rms_Interview scheduledInterview = rmsService.scheduleInterview(interview, employeeId, teamLeadId);
	        return new ResponseEntity<>(scheduledInterview, HttpStatus.CREATED);
	}


	@GetMapping("/getInterviewById/{interviewId}")
	public ResponseEntity<Rms_Interview> getInterviewById(@PathVariable int interviewId) {
		Rms_Interview interview = rmsService.getInterviewById(interviewId);
		return interview != null ? ResponseEntity.ok(interview) : ResponseEntity.notFound().build();
	}

	@GetMapping("/getInterviewsByEmployeeId/{employeeId}")
	public ResponseEntity<List<Rms_Interview>> getInterviewsByEmployeeId(@PathVariable String employeeId) {
		List<Rms_Interview> interviews = rmsService.getInterviewsByEmployeeId(employeeId);
		return ResponseEntity.ok(interviews);
	}

	@GetMapping("/getAllInterviews")
	public ResponseEntity<List<Rms_Interview>> getAllInterviews() {
		List<Rms_Interview> interviews = rmsService.getAllInterviews();
		return ResponseEntity.ok(interviews);
	}
}
