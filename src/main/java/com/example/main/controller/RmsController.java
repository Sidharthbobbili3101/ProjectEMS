package com.example.main.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.main.entity.Employee;
import com.example.main.entity.Rms_Interview;
import com.example.main.exception.InvalidAdminId;
import com.example.main.service.RmsService;

@RestController
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class RmsController {

	@Autowired
	private RmsService rmsService;

	@PreAuthorize("hasRole('RMS Admin')")
	@GetMapping("/getTeamLeads")
	public ResponseEntity<List<Employee>> getTeamLeads() {
		List<Employee> saveEmployee = rmsService.getTeamLeads();
		return new ResponseEntity<List<Employee>>(saveEmployee, HttpStatus.OK);

	}

	@PreAuthorize("hasRole('RMS Admin')")
	@GetMapping("/getEmployees")
	public ResponseEntity<List<Employee>> getEmployees() {
		List<Employee> saveEmployee = rmsService.getEmployees();
		return new ResponseEntity<List<Employee>>(saveEmployee, HttpStatus.OK);

	}


	@PreAuthorize("hasRole('RMS Admin')")
	@PostMapping("/scheduleInterview/{employeeId}/{teamLeadId}")
	public ResponseEntity<Rms_Interview> scheduleInterview(@RequestBody Rms_Interview interview,
			@PathVariable String employeeId, @PathVariable String teamLeadId) {
		Rms_Interview scheduledInterview = rmsService.scheduleInterview(interview, employeeId, teamLeadId);
		return new ResponseEntity<>(scheduledInterview, HttpStatus.CREATED);
	}

	@PreAuthorize("hasRole('RMS Admin')")
	@GetMapping("/getInterviewById/{interviewId}")
	public ResponseEntity<Rms_Interview> getInterviewById(@PathVariable int interviewId) {
		Rms_Interview interview = rmsService.getInterviewById(interviewId);
		return interview != null ? ResponseEntity.ok(interview) : ResponseEntity.notFound().build();
	}

//	@PreAuthorize("hasRole('RMS Admin')")
//	@GetMapping("/getInterviewsByEmployeeId/{employeeId}")
//	public ResponseEntity<List<Rms_Interview>> getInterviewsByEmployeeId(@PathVariable String employeeId) {
//		List<Rms_Interview> interviews = rmsService.getInterviewsByEmployeeId(employeeId);
//		return ResponseEntity.ok(interviews);
//	}

	@PreAuthorize("hasRole('RMS Admin')")
	@GetMapping("/getAllInterviews")
	public ResponseEntity<List<Rms_Interview>> getAllInterviews() {
		List<Rms_Interview> interviews = rmsService.getAllInterviews();
		return ResponseEntity.ok(interviews);
	}
	
//	@PreAuthorize("hasAnyRole('LMS Admin','RMS Admin')")
//	@GetMapping("/getEmployeeList")
//	public ResponseEntity<List<Employee>> getAllEmployees() throws InvalidAdminId {
//	    List<Employee> employees = rmsService.getAllEmployees();
//	    return new ResponseEntity<>(employees, HttpStatus.OK);
//	}
}
