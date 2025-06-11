package com.example.main.controller;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.main.dto.ClientHistoryDto;
import com.example.main.dto.CourseDto;
import com.example.main.dto.SessionsDTO;
import com.example.main.dto.TeamScreeningDto;
import com.example.main.entity.Course;
import com.example.main.entity.CreateSessionsRequest;
import com.example.main.entity.Deployment;
import com.example.main.entity.Employee;
import com.example.main.entity.EmployeeTaskStatus;
import com.example.main.entity.Leave;
import com.example.main.entity.RelieveReq;
import com.example.main.entity.Sessions;
import com.example.main.entity.SubCourse;
import com.example.main.entity.Task;
import com.example.main.entity.Team;
import com.example.main.exception.InvalidDurationException;
import com.example.main.exception.ResourceNotFound;
import com.example.main.service.TeamLeadService;

@RestController
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class TeamLeadController {

	@Autowired
	private TeamLeadService teamLeadService;

	@PreAuthorize("hasRole('TeamLead')")
	@GetMapping("/getTeamLead/{employeeId}")
	public ResponseEntity<Employee> getTeamLead(@PathVariable String employeeId) throws Exception {

		Employee employee = teamLeadService.getTeamLead(employeeId);
		return ResponseEntity.ok(employee);

	}

	@PreAuthorize("hasRole('TeamLead')")
	@GetMapping("/getAllEmployees")
	public ResponseEntity<List<Employee>> getAllEmployees() {
		List<Employee> emp = teamLeadService.getAllEmployees();
		return ResponseEntity.ok(emp);
	}

	@PreAuthorize("hasAnyRole('LMS Admin','TeamLead')")
	@PostMapping("/addCourse")
	public ResponseEntity<Course> addCourse(@RequestBody CourseDto courseDTO) {
		try {
			Course course = new Course();
			course.setCourseName(courseDTO.getCourseName());
			course.setCourseDuration(courseDTO.getCourseDuration());

			List<SubCourse> subCourses = courseDTO.getSubCourses().stream().map(subCourseDTO -> {
				SubCourse subCourse = new SubCourse();
				subCourse.setSubCourseName(subCourseDTO.getSubCourseName());
				subCourse.setSubCourseDuration(subCourseDTO.getSubCourseDuration());
				return subCourse;
			}).collect(Collectors.toList());

			Course createdCourse = teamLeadService.addCourse(course, subCourses);
			return ResponseEntity.ok(createdCourse);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
		}
	}

	@PreAuthorize("hasAnyRole('LMS Admin','TeamLead')")
	@PostMapping("/addTeamToEmployee/{employeeId}")
	public ResponseEntity<Team> addTeamToEmployee(@RequestBody Team team, @PathVariable String employeeId)
			throws Exception {
		Team employee = teamLeadService.addTeamToEmployee(team, employeeId);
		return ResponseEntity.ok(employee);

	}

	@PreAuthorize("hasAnyRole('TeamLead','LMS Admin')")
	@GetMapping("/getAllCourses")
	public ResponseEntity<List<Course>> getAllCourses() throws Exception {

		List<Course> list = teamLeadService.getAllCourses();
		return ResponseEntity.ok(list);
	}

	@PreAuthorize("hasRole('TeamLead')")
	@GetMapping("/getallCourselist")
	public ResponseEntity<List<Course>> getallCourseLists() {
		List<Course> courses = teamLeadService.getAllCourseLists();
		return new ResponseEntity<List<Course>>(courses, HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('TeamLead','LMS Admin')")
	@GetMapping("/getAllTeams/{employeeId}")
	public ResponseEntity<List<Team>> getAllTeams(@PathVariable String employeeId) throws Exception {
		List<Team> teams = teamLeadService.getAllTeams(employeeId);
		return new ResponseEntity<>(teams, HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('TeamLead','LMS Admin')")
	@GetMapping("/getTeamByName/{teamName}")
	public ResponseEntity<Team> getTeamByName(@PathVariable String teamName) throws Exception {
		Team teamByName = teamLeadService.getTeamByName(teamName);
		return ResponseEntity.ok(teamByName);

	}

	@PreAuthorize("hasRole('TeamLead')")
	@DeleteMapping("/deleteEmployeeFromTeam/{employeeId}")
	public ResponseEntity<String> deleteEmployeeFromTeam(@PathVariable String employeeId) throws Exception {
		String deleteEmployeeFromTeam = teamLeadService.deleteEmployeeFromTeam(employeeId);
		return ResponseEntity.ok(deleteEmployeeFromTeam);
	}

	@PreAuthorize("hasRole('TeamLead')")
	@PutMapping("/updateTeam/{teamName}")
	public ResponseEntity<Team> updateTeam(@PathVariable String teamName, @RequestBody Team updatedTeam)
			throws Exception {
		Team updateTeam = teamLeadService.updateTeam(teamName, updatedTeam);
		return ResponseEntity.ok(updateTeam);
	}

	@PreAuthorize("hasRole('TeamLead')")
	@DeleteMapping("/deleteTeam/{teamName}")
	public ResponseEntity<String> deleteTeam(@PathVariable String teamName) throws Exception {
		String deleteTeam = teamLeadService.deleteTeam(teamName);
		return ResponseEntity.ok(deleteTeam);
	}

	@PreAuthorize("hasRole('TeamLead')")
	@GetMapping("/getCourses/{employeeId}")
	public ResponseEntity<Set<Course>> getCourses(@PathVariable String employeeId) throws Exception {
		Set<Course> course = teamLeadService.getCourses(employeeId);
		return ResponseEntity.ok(course);
	}

	@PreAuthorize("hasAnyRole('ROLE_TeamLead', 'ROLE_Developer', 'ROLE_Tester','LMS Admin','RMS Admin')")
	@PostMapping("/uploadPhoto/{employeeId}")
	public ResponseEntity<String> uploadPhoto(@PathVariable String employeeId, @RequestParam("file") MultipartFile file)
			throws Exception {
		try {
			teamLeadService.uploadPhoto(employeeId, file);
			return ResponseEntity.ok("Photo uploaded successfully for user with employeeId ");
		} catch (IOException e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Error uploading photo: " + e.getMessage());
		}
	}

	@PreAuthorize("hasAnyRole('ROLE_TeamLead', 'ROLE_Developer', 'ROLE_Tester','LMS Admin','RMS Admin')")
	@GetMapping("/getPhoto/{employeeId}")
	public ResponseEntity<ByteArrayResource> getPhoto(@PathVariable String employeeId) {
		try {
			// Get the photo bytes for the given email
			byte[] photoBytes = teamLeadService.getProfilePicture(employeeId);

			// Create a ByteArrayResource from the photo bytes
			ByteArrayResource resource = new ByteArrayResource(photoBytes);
			// Return ResponseEntity with the resource
			return ResponseEntity.ok().header("Content-Type", "image/jpeg").body(resource);
		} catch (IOException e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
		} catch (IllegalArgumentException e) {
			return ResponseEntity.notFound().build();
		}
	}

	@PreAuthorize("hasAnyRole('ROLE_TeamLead', 'ROLE_Developer', 'ROLE_Tester','LMS Admin','RMS Admin')")
	@PutMapping("/updatePhoto/{employeeId}")
	public ResponseEntity<?> updatePhoto(@PathVariable String employeeId, @RequestParam("photo") MultipartFile photo)
			throws Exception {
		try {
			teamLeadService.updatePhoto(employeeId, photo);
			return ResponseEntity.ok().build(); // Return 200 OK if photo is updated successfully
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().build(); // Return 400 Bad Request if photo is empty or user does not
														// exist
		} catch (IOException e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // Return 500 Internal Server Error
																					// for other IO exceptions
		}
	}

	@PreAuthorize("hasRole('TeamLead')")
	@GetMapping("/getTotalTeamsByTeamLead/{employeeId}")
	public ResponseEntity<Long> getTotalTeamsByTeamLead(@PathVariable String employeeId) {
		long totalTeams = teamLeadService.getTotalTeamsByTeamLead(employeeId);
		return ResponseEntity.ok(totalTeams);
	}

	@PreAuthorize("hasRole('TeamLead')")
	@GetMapping("/getTasksByTeamlead/{teamName}")
	public ResponseEntity<List<Task>> getTasksByTeamlead(@PathVariable String teamName) throws Exception {
		List<Task> list = teamLeadService.getTasksByTeamlead(teamName);
		return ResponseEntity.ok(list);
	}

	@PreAuthorize("hasRole('TeamLead')")
	@PostMapping("/createListOfSessions/{teamName}/{subCourseName}")
	public ResponseEntity<List<Sessions>> createSessions(@PathVariable String teamName,
			@PathVariable String subCourseName, @RequestBody CreateSessionsRequest request) {
		try {
			List<Sessions> createdSessions = teamLeadService.createListOfSessions(teamName, subCourseName, request);
			return ResponseEntity.ok(createdSessions);
		} catch (InvalidDurationException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
		}
	}

	// Endpoint to update a single session
	@PreAuthorize("hasRole('TeamLead')")
	@PutMapping("/updateSession/sessions/{classId}")
	public ResponseEntity<Sessions> updateSession(@PathVariable int classId, @RequestBody SessionsDTO sessionsDTO) {
		Sessions updatedSession = teamLeadService.updateSession(classId, sessionsDTO);
		if (updatedSession != null) {
			return ResponseEntity.ok(updatedSession);
		} else {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}
	}

	@PreAuthorize("hasAnyRole('Developer','Tester')")
	@GetMapping("/getSessionsByEmployeeId/{employeeId}")
	public List<Sessions> getSessionsByEmployeeId(@PathVariable String employeeId) {
		return teamLeadService.getSessionsByEmployeeId(employeeId);
	}

	@PreAuthorize("hasRole('TeamLead')")
	@GetMapping("/getEmployeeCount/{employeeId}")
	public ResponseEntity<Integer> getEmployeeCount(@PathVariable String employeeId) {
		try {
			int employeeCount = teamLeadService.getEmployeeCount(employeeId);
			return ResponseEntity.ok(employeeCount);
		} catch (Exception e) {
			return ResponseEntity.status(404).body(0);
		}
	}

	@PreAuthorize("hasAnyRole('TeamLead','Developer','Tester','LMS Admin','BDM','RMS Admin')")
	@PostMapping("/createLeave/{employeeId}")
	public ResponseEntity<Leave> createLeave(@RequestBody Leave leave, @PathVariable String employeeId) {
		Leave createdLeave = teamLeadService.createLeave(leave, employeeId);
		return ResponseEntity.ok(createdLeave);
	}

	@PreAuthorize("hasAnyRole('TeamLead','Developer','Tester','LMS Admin','BDM','RMS Admin')")
	@PostMapping("/createRelieve/{employeeId}")
	public ResponseEntity<RelieveReq> createRelieve(@RequestBody RelieveReq relieveReq, @PathVariable String employeeId)
			throws Exception {
		RelieveReq createdRelieve = teamLeadService.createRelieve(relieveReq, employeeId);
		return ResponseEntity.ok(createdRelieve);
	}

	@PreAuthorize("hasAnyRole('TeamLead','Developer','Tester','LMS Admin','BDM')")
	@GetMapping("/getLeave/{leaveId}")
	public ResponseEntity<Leave> getLeave(@PathVariable Long leaveId) {
		Leave leave = teamLeadService.getLeave(leaveId);
		return ResponseEntity.ok(leave);
	}

	@PreAuthorize("hasAnyRole('TeamLead','Developer','LMS Admin')")
	@GetMapping("/getAllLeaves")
	public ResponseEntity<List<Leave>> getAllLeaves() {
		List<Leave> leaves = teamLeadService.getAllLeaves();
		return ResponseEntity.ok(leaves);
	}

	@PreAuthorize("hasRole('LMS Admin','BDM')")
	@PutMapping("/updateLeaveStatus/{leaveId}")
	public ResponseEntity<Leave> updateLeaveStatus(@PathVariable Long leaveId, @RequestParam String status) {
		Leave updatedLeave = teamLeadService.updateLeaveStatus(leaveId, status);
		return ResponseEntity.ok(updatedLeave);
	}

	@PostMapping("/{leaveId}/approve")
	public ResponseEntity<Leave> approveLeave(@PathVariable Long leaveId) {
		Leave approvedLeave = teamLeadService.approveLeave(leaveId);
		return ResponseEntity.ok(approvedLeave);
	}

	@PostMapping("/{leaveId}/reject")
	public ResponseEntity<Leave> rejectLeave(@PathVariable Long leaveId) {
		Leave rejectedLeave = teamLeadService.rejectLeave(leaveId);
		return ResponseEntity.ok(rejectedLeave);
	}

	@PreAuthorize("hasRole('TeamLead')")
	@GetMapping("/getAllTask")
	public ResponseEntity<List<Task>> getAllTask() {
		List<Task> allTask = teamLeadService.getAllTask();
		return ResponseEntity.ok(allTask);
	}

	@PreAuthorize("hasRole('TeamLead')")
	@PostMapping("/addDeploymentStatus/{employeeId}/{deploymentStatus}")
	public ResponseEntity<Deployment> addDeploymentStatus(@PathVariable String employeeId,
			@PathVariable String deploymentStatus) throws Exception {
		Deployment deployment = teamLeadService.addDeploymentStatus(employeeId, deploymentStatus);
		return ResponseEntity.ok(deployment);
	}

	@PreAuthorize("hasRole('TeamLead')")
	@GetMapping("/getDeploymentStatusById/{deploymentId}")
	public ResponseEntity<Deployment> getDeploymentStatusById(@PathVariable Long deploymentId) throws Exception {
		Deployment deployment = teamLeadService.getDeploymentStatusById(deploymentId);
		return ResponseEntity.ok(deployment);
	}

	@PreAuthorize("hasRole('TeamLead')")
	@GetMapping("/getAllDeploymentStatuses")
	public ResponseEntity<List<Deployment>> getAllDeploymentStatuses() {
		List<Deployment> deployments = teamLeadService.getAllDeploymentStatuses();
		return ResponseEntity.ok(deployments);
	}

	@PreAuthorize("hasRole('TeamLead')")
	@GetMapping("/getDeploymentsByTeamLead/{teamLeadId}")
	public List<Deployment> getDeploymentsByTeamLead(@PathVariable String teamLeadId) {
		return teamLeadService.getDeploymentsByTeamLead(teamLeadId);
	}

	@PreAuthorize("hasRole('TeamLead')")
	@PutMapping("/updateDeploymentStatus")
	public void updateDeploymentStatus(@RequestParam Long deploymentId, @RequestParam String status) {
		teamLeadService.updateDeploymentStatus(deploymentId, status);
	}

	@PreAuthorize("hasRole('TeamLead')")
	@GetMapping("/getAllEmployeesByTeamLead/{teamLeadId}")
	public List<Employee> getAllEmployeesByTeamLead(@PathVariable String teamLeadId) throws Exception {
		return teamLeadService.getAllEmployeesByTeamLead(teamLeadId);
	}

	@PreAuthorize("hasRole('TeamLead')")
	@GetMapping("/getTaskStatusByEmployee/{employeeId}")
	public ResponseEntity<List<EmployeeTaskStatus>> getTaskStatusByEmployee(@PathVariable String employeeId) {
		List<EmployeeTaskStatus> statuses = teamLeadService.getTaskStatusByEmployee(employeeId);
		return ResponseEntity.ok(statuses);
	}

	// Update task status for an employee
	@PreAuthorize("hasRole('TeamLead')")
	@PutMapping("/updateTaskStatusForEmployee/{employeeId}/{taskId}/{newStatus}")
	public ResponseEntity<EmployeeTaskStatus> updateTaskStatusForEmployee(@PathVariable String employeeId,
			@PathVariable String taskId, @PathVariable String newStatus) {
		EmployeeTaskStatus updatedStatus = teamLeadService.updateTaskStatusForEmployee(employeeId, taskId, newStatus);
		return ResponseEntity.ok(updatedStatus);

	}

	@PreAuthorize("hasRole('TeamLead')")
	@GetMapping("/teamscreeningdetails/{employeeId}")
	public ResponseEntity<List<TeamScreeningDto>> getScreeningDataByLead(@PathVariable String employeeId) {
		List<TeamScreeningDto> data = teamLeadService.getTeamScreeningDetails(employeeId);
		return ResponseEntity.ok(data);
	}

	@PreAuthorize("hasRole('TeamLead')")
	@GetMapping("/clienthistory/{employeeId}")
	public ResponseEntity<List<ClientHistoryDto>> getClientHistoryByTeamLeadId(@PathVariable String employeeId) {
		List<ClientHistoryDto> data = teamLeadService.getClientHistoryByTeamLeadId(employeeId);
		return ResponseEntity.ok(data);
	}

	@PreAuthorize("hasRole('TeamLead')")
	@GetMapping("/getSubCourseByCourseName/{courseName}")
	public ResponseEntity<Course> getSubCourseByCourseName(@PathVariable String courseName) {
		Course courseByCourseName = teamLeadService.getSubCourseByCourseName(courseName);
		return new ResponseEntity<Course>(courseByCourseName, HttpStatus.OK);
	}

	@PreAuthorize("hasRole('TeamLead')")
	@GetMapping("/allSubCourses")
	public ResponseEntity<List<SubCourse>> getAllSubCourses() {
		List<SubCourse> subcourse = teamLeadService.getAllSubCourses();
		return new ResponseEntity<List<SubCourse>>(subcourse, HttpStatus.OK);
	}

	@PreAuthorize("hasRole('TeamLead')")
	@PostMapping("/addSubCourses/{courseName}")
	public ResponseEntity<List<SubCourse>> addSubCoursesToCourse(@PathVariable String courseName,
			@RequestBody List<SubCourse> subCourses) {
		List<SubCourse> addedSubCourses = teamLeadService.addSubCourses(courseName, subCourses);
		return new ResponseEntity<>(addedSubCourses, HttpStatus.CREATED);
	}

	@PreAuthorize("hasAnyRole('TeamLead','Developer','Tester','LMS Admin','BDM','RMS Admin')")
	@GetMapping("/getAllRelievedEmployees")
	public ResponseEntity<List<RelieveReq>> getAllRelievedEmployees() {
		List<RelieveReq> relievedList = teamLeadService.getAllRelievedEmployees();
		return ResponseEntity.ok(relievedList);
	}

	@GetMapping("/pendingRelieveRequests")
	@PreAuthorize("hasAnyRole('RMS Admin','TeamLead')")
	public ResponseEntity<List<RelieveReq>> getPendingRelieveRequests() {
		List<RelieveReq> list = teamLeadService.getPendingRelieveRequests();
		return ResponseEntity.ok(list);
	}

	@PreAuthorize("hasAnyRole('TeamLead','RMS Admin')")
	@PutMapping("/updateRelieveStatus/{relieveId}")
	public ResponseEntity<RelieveReq> updateRelieveStatus(@PathVariable Long relieveId, @RequestParam String status) {
		RelieveReq updated = teamLeadService.updateRelieveStatus(relieveId, status);
		return ResponseEntity.ok(updated);
	}
}