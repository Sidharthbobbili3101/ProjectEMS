package com.example.main.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.main.dto.EmployeeInterviewDetailsDto;
import com.example.main.entity.Employee;
import com.example.main.entity.Rms_Interview;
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
	@PostMapping("/scheduleInterview/{teamLeadId}")
	public ResponseEntity<Rms_Interview> scheduleInterview(@PathVariable String teamLeadId,
			@RequestBody Rms_Interview interviewRequest) {

		Rms_Interview scheduledInterview = rmsService.scheduleInterview(interviewRequest, teamLeadId);
		return new ResponseEntity<>(scheduledInterview, HttpStatus.CREATED);

	}


	@PreAuthorize("hasRole('RMS Admin')")
	@GetMapping("/getInterviewById/{id}")
	public ResponseEntity<Rms_Interview> getInterviewById(@PathVariable Integer id) {
		Optional<Rms_Interview> interviewData = rmsService.getInterviewById(id);

		return interviewData.map(interview -> new ResponseEntity<>(interview, HttpStatus.OK))
				.orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
	}

	@PreAuthorize("hasRole('RMS Admin')")
	@GetMapping("/getAllInterviews")
	public ResponseEntity<List<Rms_Interview>> getAllInterviews() {
		try {
			List<Rms_Interview> interviews = rmsService.getAllInterviews();
			if (interviews.isEmpty()) {
				return new ResponseEntity<>(HttpStatus.NO_CONTENT);
			}
			return new ResponseEntity<>(interviews, HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PreAuthorize("hasRole('RMS Admin')")
	@GetMapping("/getAllEmployeeInterviewDetails")
	public ResponseEntity<List<EmployeeInterviewDetailsDto>> getAllEmployeeInterviewDetails() {
		try {
			List<EmployeeInterviewDetailsDto> employeeDetails = rmsService.getAllEmployeeInterviewDetails();
			if (employeeDetails.isEmpty()) {
				return new ResponseEntity<>(HttpStatus.NO_CONTENT);
			}
			return new ResponseEntity<>(employeeDetails, HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PreAuthorize("hasRole('RMS Admin')")
	@PutMapping("/updateInterviewStatus/{interviewId}/{status}")
	public ResponseEntity<Rms_Interview> updateInterviewStatus(@PathVariable Integer interviewId,
			@PathVariable String status) {
<<<<<<< HEAD

=======
>>>>>>> a214df6d8478bc95cc72bb2c57ddf74f7ec8da85
		Rms_Interview updatedInterview = rmsService.updateInterviewStatus(interviewId, status);
		return ResponseEntity.ok(updatedInterview);
	}
}
