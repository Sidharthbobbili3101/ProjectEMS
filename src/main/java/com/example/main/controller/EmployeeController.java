package com.example.main.controller;

import java.io.UnsupportedEncodingException;
import java.time.LocalDateTime;
import java.time.LocalTime;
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

import com.example.main.dto.AttendanceDTO;
import com.example.main.entity.Attendance;
import com.example.main.entity.Course;
import com.example.main.entity.Employee;
import com.example.main.entity.Leave;
import com.example.main.entity.RelieveReq;
import com.example.main.entity.Sessions;
import com.example.main.entity.SubCourse;
import com.example.main.entity.Task;
import com.example.main.entity.Team;
import com.example.main.service.EmployeeService;

import jakarta.mail.MessagingException;

@RestController
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class EmployeeController {
	@Autowired
	private EmployeeService employeeService;

	@PreAuthorize("hasAnyRole('Developer', 'Tester', 'TeamLead','LMS Admin','BDM','RMS Admin')")

	@GetMapping("/getEmployeeDetails/{employeeId}")
	public ResponseEntity<Employee> getEmployeeDetails(@PathVariable String employeeId) throws Exception {

		Employee employeeDetails = employeeService.getEmployeeDetails(employeeId);
		return new ResponseEntity<Employee>(employeeDetails, HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester', 'TeamLead','LMS Admin','BDM','RMS Admin')")
	@PutMapping("/updateEmployeeDetails/{employeeId}")
	public ResponseEntity<Employee> updateEmployeeDetails(@PathVariable String employeeId,
			@RequestBody Employee employee) throws Exception {
		Employee updateEmployeeDetails = employeeService.updateEmployeeDetails(employeeId, employee);
		return new ResponseEntity<Employee>(updateEmployeeDetails, HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester','TeamLead','LMS Admin','BDM','RMS Admin')")
	@PutMapping("/resetPassword/{employeeId}/{currentPassword}/{newPassword}")
	public ResponseEntity<Employee> resetPassword(@PathVariable String employeeId, @PathVariable String currentPassword,
			@PathVariable String newPassword) throws Exception {

		Employee resetPassword = employeeService.resetPassword(employeeId, currentPassword, newPassword);
		return new ResponseEntity<Employee>(resetPassword, HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester')")
	@GetMapping("/getCoursesByEmployeeId/{employeeId}")
	public ResponseEntity<List<Course>> getCoursesByEmployeeId(@PathVariable String employeeId) {
		try {
			List<Course> courses = employeeService.getCoursesByEmployeeId(employeeId);
			return ResponseEntity.ok(courses);
		} catch (Exception e) {
			return ResponseEntity.status(404).body(null);
		}
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester','LMS Admin')")
	@GetMapping("/getCourseByCourseName/{courseName}")
	public ResponseEntity<Course> getCourseByCourseName(@PathVariable String courseName) {
		Course courseByCourseName = employeeService.getCourseByCourseName(courseName);
		return new ResponseEntity<Course>(courseByCourseName, HttpStatus.OK);
	}

//	@PreAuthorize("hasRole('TeamLead')")
//	@PostMapping("/assignTasksToTeam/{teamName}")
//	public ResponseEntity<List<Task>> assignTasksToTeam(@RequestBody List<Task> tasks, @PathVariable String teamName) {
//		List<Task> assignTasksToTeam = employeeService.assignTasksToTeam(tasks, teamName);
//		return ResponseEntity.ok(assignTasksToTeam);
//	}

	@PreAuthorize("hasRole('TeamLead')")
	@PostMapping("/assignTasksToTeam/{teamName}/{subCourse}")
	public ResponseEntity<List<Task>> assignTasksToTeam(@RequestBody List<Task> tasks, @PathVariable String teamName,
			@PathVariable String subCourse) {
		List<Task> assignTasksToTeam = employeeService.assignTasksToTeam(tasks, teamName, subCourse);
		return ResponseEntity.ok(assignTasksToTeam);
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester')")
	@GetMapping("/getTasksByEmployeeId/{employeeId}")
	public ResponseEntity<List<Task>> getTasksByEmployeeId(@PathVariable String employeeId) throws Exception {

		List<Task> tasksByEmployeeId = employeeService.getTasksByEmployeeId(employeeId);
		return ResponseEntity.ok(tasksByEmployeeId);
	}

//	@PreAuthorize("hasAnyRole('Developer', 'Tester')")
//	@PutMapping("/updateCourseProgress/{courseName}/{progress}")
//	public ResponseEntity<Course> updateCourseProgress(@PathVariable String courseName, @PathVariable int progress) {
//		Course updateCourseProgress = employeeService.updateCourseProgress(courseName, progress);
//		return new ResponseEntity<Course>(updateCourseProgress, HttpStatus.OK);
//	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester')")
	@GetMapping("/getMeetingLinkByTeamName/{teamName}")
	public ResponseEntity<String> getMeetingLinkByTeamName(@PathVariable String teamName) throws Exception {
		String meetingLinkByTeamName = employeeService.getMeetingLinkByTeamName(teamName);
		return new ResponseEntity<String>(meetingLinkByTeamName, HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester')")
	@GetMapping("/getSubCourseBySubName/{subCourseName}")
	public ResponseEntity<SubCourse> getSubCourseBySubName(@PathVariable String subCourseName) {
		SubCourse courseByCourseName = employeeService.getSubCourseBySubName(subCourseName);
		return new ResponseEntity<SubCourse>(courseByCourseName, HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester','TeamLead')")
	@GetMapping("/getTeamByEmployeeId/{employeeId}")
	public ResponseEntity<Team> getTeamByEmployeeIdd(@PathVariable String employeeId) throws Exception {
		Team team = employeeService.getTeamByEmployeeIdd(employeeId);
		return ResponseEntity.ok(team);

	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester','TeamLead')")
	@GetMapping("/countSessions")
	public long countSessions() {
		return employeeService.countSessions();
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester','TeamLead')")
	@GetMapping("/getAllSessions")
	public List<Sessions> getAllSessions() {
		return employeeService.getAllSessions();
	}

	@PreAuthorize("hasAnyRole('TeamLead')")
	@PostMapping("/createSession")
	public ResponseEntity<Sessions> createSession(@RequestBody Sessions session) {
		Sessions session2 = employeeService.createSession(session);
		return ResponseEntity.ok(session2);
	}

	@PreAuthorize("hasAnyRole('TeamLead')")
	@PutMapping("/updateSession/{id}")
	public ResponseEntity<Sessions> updateSession(@PathVariable("id") int id, @RequestBody Sessions updatedSession)
			throws Exception {
		Sessions session = employeeService.updateSession(id, updatedSession);
		if (session != null) {
			return ResponseEntity.ok(session);
		} else {
			return ResponseEntity.notFound().build();
		}
	}

	class StartSessionRequest {
		private LocalDateTime startTime;
		private int sessionNumber;

		// Getters and setters
		public LocalDateTime getStartTime() {
			return startTime;
		}

		public void setStartTime(LocalDateTime startTime) {
			this.startTime = startTime;
		}

		public int getSessionNumber() {
			return sessionNumber;
		}

		public void setSessionNumber(int sessionNumber) {
			this.sessionNumber = sessionNumber;
		}
	}
	
	
	@PreAuthorize("hasAnyRole('Developer', 'Tester')")
	@GetMapping("/getTotalTask")
	public ResponseEntity<List<Task>> getTotalTask() {
		List<Task> totalTask = employeeService.getTotalTask();
		return ResponseEntity.ok(totalTask);

	}
	
//	@PreAuthorize("hasAnyRole('Developer', 'Tester')")
//	@GetMapping("/getTaskStatusCountByEmployeeId/{employeeId}")
//	public ResponseEntity<Map<String, Long>> getTaskStatusCountByEmployeeId(@PathVariable String employeeId) {
//		Map<String, Long> taskStatusCount = employeeService.getTaskStatusCountByEmployeeId(employeeId);
//		return ResponseEntity.ok(taskStatusCount);
//	}


	@PreAuthorize("hasAnyRole('Developer', 'Tester')")
	@GetMapping("/getSessionsByTeamName/{teamName}")
	public ResponseEntity<List<Sessions>> getSessionsByTeamName(@PathVariable String teamName) {
		List<Sessions> sessions = employeeService.getSessionsByTeamName(teamName);
		return ResponseEntity.ok(sessions);
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester','TeamLead', 'BDM')")
	@GetMapping("/getAttendancesByEmployee/{employeeId}")
	public ResponseEntity<List<AttendanceDTO>> getAttendancesByEmployee(@PathVariable String employeeId) {
		List<AttendanceDTO> attendances = employeeService.getAttendancesByEmployee(employeeId);
		return ResponseEntity.ok(attendances);
	}

	
	@PreAuthorize("hasAnyRole('Developer', 'Tester','TeamLead', 'BDM')")
	@GetMapping("/getAttendancesById/{id}")
	public ResponseEntity<Optional<Attendance>> getAttendancesById(@PathVariable Long id) {
		Optional<Attendance> attendances = employeeService.getAttendancesById(id);
		return ResponseEntity.ok(attendances);
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester','TeamLead', 'BDM')")
	@PostMapping("/saveAttendance")
	public Attendance saveAttendance(@RequestParam String employeeId) {
		return employeeService.saveAttendance(employeeId);
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester','TeamLead', 'BDM')")
	@PostMapping("/checkout")
	public Attendance checkOut(@RequestParam Long id) {
		// Use server's current time for checkout
		LocalTime checkOutTime = LocalTime.now();
		return employeeService.updateCheckout(id, checkOutTime);
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester','TeamLead')")
	@PutMapping("/update-status")
	public void updateAttendanceStatus() {
		employeeService.updateAttendanceStatus();
	}
	
	@PreAuthorize("hasAnyRole('Developer', 'Tester','TeamLead','BDM')")
	@GetMapping("/getAttendanceByEmployeeId/{employeeId}")
	public ResponseEntity<List<Attendance>> getAttendanceByEmployeeId(@PathVariable String employeeId) {
		List<Attendance> attendances = employeeService.getAttendanceByEmployeeId(employeeId);
		return ResponseEntity.ok(attendances);
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester','BDM')")
	@GetMapping("/getAttendanceStatus/{employeeId}")
	public ResponseEntity<Attendance> getAttendanceStatus(@PathVariable String employeeId) throws Exception {

		Attendance attendance = employeeService.getCheckStatus(employeeId);
		return ResponseEntity.ok(attendance);

	}

	@PreAuthorize("hasRole('TeamLead')")
	@PutMapping("/updateTaskStatus/{taskId}/{status}")
	public ResponseEntity<Task> updateTaskStatus(@PathVariable String taskId, @PathVariable String status)
			throws Exception {

		Task updateTaskStatus = employeeService.updateTaskStatus(taskId, status);
		return new ResponseEntity<Task>(updateTaskStatus, HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester')")
	@PostMapping("/markSessionAsAttended/{sessionId}/{employeeId}")
	public ResponseEntity<String> markSessionAsAttended(@PathVariable int sessionId, @PathVariable String employeeId) {

		employeeService.markSessionAsAttended(sessionId, employeeId);
		return ResponseEntity.ok("Session marked as attended");
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester')")
	@GetMapping("/getTotalSessions/{employeeId}")
	public long getTotalSessions(@PathVariable String employeeId) {
		return employeeService.getTotalSessions(employeeId);
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester')")
	@GetMapping("/getAttendedSessions/{employeeId}")
	public long getAttendedSessions(@PathVariable String employeeId) {
		return employeeService.getAttendedSessions(employeeId);
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester')")
	@GetMapping("/getCompletedTasks/{employeeId}")
	public ResponseEntity<Long> getCompletedTasks(@PathVariable String employeeId) {
		long completedTasks = employeeService.getCompletedTasks(employeeId);
		return ResponseEntity.ok(completedTasks);
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester')")
	@GetMapping("/calculateAttendancePercentage/{employeeId}")
	public double calculateAttendancePercentage(@PathVariable String employeeId) {
		return employeeService.calculateAttendancePercentage(employeeId);
	}

	@PreAuthorize("hasRole('TeamLead')")
	@GetMapping("/getTaskById/{taskId}")
	public ResponseEntity<Task> getTaskById(@PathVariable String taskId) {
		Task task = employeeService.getTaskById(taskId);
		return ResponseEntity.ok(task);
	}

//	@PreAuthorize("hasAnyRole('Developer', 'Tester')")
//	@PostMapping("/uploadTaskFile/{taskId}")
//	public String uploadTaskFile(@PathVariable("taskId") String taskId, @RequestBody MultipartFile file) {
//		employeeService.uploadTaskFile(taskId, file);
//		return "File uploaded successfully";
//	}
//
//	@PreAuthorize("hasRole('TeamLead')")
//	@GetMapping("/getTaskFile/{taskId}")
//	public ResponseEntity<Resource> getTaskFile(@PathVariable String taskId) {
//		try {
//			Path filePath = employeeService.getTaskFile(taskId);
//			Resource resource = new UrlResource(filePath.toUri());
//			if (resource.exists() || resource.isReadable()) {
//				return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,
//						"attachment; filename=\"" + resource.getFilename() + "\"").body(resource);
//			} else {
//				throw new RuntimeException("Could not read the file!");
//			}
//		} catch (Exception e) {
//			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
//		}
//	}

	@PreAuthorize("hasRole('TeamLead')")
	@GetMapping("/getTasksByTeamLead/{employeeId}")
	public ResponseEntity<List<Task>> getTasksByTeamLead(@PathVariable String employeeId) {
		List<Task> tasks = employeeService.getTasksByTeamLead(employeeId);
		return ResponseEntity.ok(tasks);
	}

	@PreAuthorize("hasRole('TeamLead')")
	@GetMapping("/getAllTasks")
	public ResponseEntity<List<Task>> getAllTasks() {
		List<Task> tasks = employeeService.getAllTasks();
		return ResponseEntity.ok(tasks);
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester')")
	@GetMapping("/getAllCompletedTasks")
	public ResponseEntity<List<Task>> getAllCompletedTasks() {
		List<Task> completedTasks = employeeService.getAllCompletedTasks();
		return ResponseEntity.ok(completedTasks);
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester')")
	@GetMapping("/getCompletedTasksByEmployeeId/{employeeId}")
	public ResponseEntity<List<Task>> getCompletedTasksByEmployeeId(@PathVariable String employeeId) {
		List<Task> completedTasks = employeeService.getCompletedTasksByEmployeeId(employeeId);
		return ResponseEntity.ok(completedTasks);
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester')")
	@GetMapping("/countCompletedTasksByEmployeeId/{employeeId}")
	public ResponseEntity<Long> countCompletedTasksByEmployeeId(@PathVariable String employeeId) {
		long count = employeeService.countCompletedTasksByEmployeeId(employeeId);
		return ResponseEntity.ok(count);
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester')")
	@GetMapping("/getSessionsBySubCourse/{teamName}/{subCourseName}")
	public ResponseEntity<List<Sessions>> getSessionsBySubCourse(@PathVariable String teamName,
			@PathVariable String subCourseName) {
		List<Sessions> subCourse = employeeService.getSessionsBySubCourse(teamName, subCourseName);
		return ResponseEntity.ok(subCourse);
	}

	@PreAuthorize("hasRole('TeamLead')")
	@GetMapping("/status/{taskId}")
	public ResponseEntity<String> getTaskStatus(@PathVariable String taskId) {
		String status = employeeService.getTaskStatusByTaskId(taskId);
		if (status != null) {
			return ResponseEntity.ok(status);
		} else {
			return ResponseEntity.notFound().build();
		}
	}

	// Assign Task
	@PreAuthorize("hasRole('TeamLead')")
	@PostMapping("/assignTaskToTeamAndSubCourse")
	public ResponseEntity<Task> assignTaskToTeamAndSubCourse(@RequestBody Task task, @RequestParam String teamName,
			@RequestParam String subCourseName) {
		Task assignedTask = employeeService.assignTaskToTeamAndSubCourse(task, teamName, subCourseName);
		return ResponseEntity.ok(assignedTask);
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester')")
	@GetMapping("/getSubCoursesByTeam/{teamName}")
	public ResponseEntity<List<SubCourse>> getSubCoursesByTeam(@PathVariable String teamName) {
		List<SubCourse> subCourses = employeeService.getSubCoursesByTeam(teamName);
		return ResponseEntity.ok(subCourses);
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester')")
	@GetMapping("/getTaskStatusCountByEmployeeId/{employeeId}")
	public int getTaskStatusCountByEmployeeId(@PathVariable String employeeId) {
		int taskCount = employeeService.getTaskCountByEmployeeId(employeeId);
		return taskCount;
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester','TeamLead')")
	@GetMapping("/getSpecificLeaveType")
	public List<Leave> getSpecificLeaveTypes() {
		return employeeService.getSpecificLeaveTypes();
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester','TeamLead','RMS Admin')")
	@GetMapping("/getPaySlipRequests")
	public List<Leave> getPaySlipRequests() {
		return employeeService.getPaySlipRequests();
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester','TeamLead','RMS Admin')")
	@GetMapping("/getLeavesRequests")
	public List<Leave> getLeaveRequests() {
		return employeeService.getLeavesRequests();
	}

	@PreAuthorize("hasAnyRole('RMS Admin')")
	@PutMapping("/updateLeaveRequest/{leaveId}/{tlApproval}/{hrApproval}")
	public ResponseEntity<Leave> updateLeaveRequest(@PathVariable long leaveId, @PathVariable String tlApproval,
			@PathVariable String hrApproval) throws Exception {
		Leave leave = employeeService.updateLeaveRequest(leaveId, tlApproval, hrApproval);
		return ResponseEntity.ok(leave);
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester','TeamLead','RMS Admin')")
	@GetMapping("/getRelieveRequests")
	public List<RelieveReq> getRelieveRequests() {
		return employeeService.getRelieveRequests();

	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester','TeamLead','RMS Admin')")
	@GetMapping("/getRelievedRequests")
	public List<RelieveReq> getRelievedRequests() {
		return employeeService.getRelievedRequests();

	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester','TeamLead','RMS Admin')")
	@PostMapping("/createRelieveReq/{employeeId}")
	public ResponseEntity<RelieveReq> createRelieveReq(@PathVariable String employeeId,
			@RequestBody RelieveReq relieveReq) throws UnsupportedEncodingException, MessagingException {
		RelieveReq createdRelieveReq = employeeService.createRelieveReq(employeeId, relieveReq);
		return ResponseEntity.ok(createdRelieveReq);
	}

	@PreAuthorize("hasAnyRole('RMS Admin')") // Restrict access to 'TeamLead' role
	@PutMapping("/updateRelievingStatus/{relieveId}/{status}")
	public ResponseEntity<RelieveReq> updateRelievingStatus(@PathVariable("relieveId") Long relieveId,
			@PathVariable("status") String status) throws Exception {

		// Call the service to update the relieving status
		RelieveReq updatedRelieveReq = employeeService.updateRelievingStatus(relieveId, status);

		// Return updated entity as response
		return ResponseEntity.ok(updatedRelieveReq);
	}

	@PreAuthorize("hasAnyRole('RMS Admin')")
	@PostMapping("/relieveEmployee/{employeeId}")
	public ResponseEntity<RelieveReq> createRelieveEmployee(@PathVariable String employeeId,
			@RequestBody RelieveReq relieveReq) throws Exception {
		RelieveReq createdRelieveReq = employeeService.createRelieveEmployee(employeeId, relieveReq);
		return ResponseEntity.status(HttpStatus.CREATED).body(createdRelieveReq);
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester','TeamLead')")
	@GetMapping("/getLeavesByTeamLeadId/{teamLeadId}")
	public ResponseEntity<List<Leave>> getLeavesByTeamLeadId(@PathVariable String teamLeadId) {
		List<Leave> leaves = employeeService.getLeavesByTeamLeadId(teamLeadId);
		return ResponseEntity.ok(leaves);
	}

//	@PreAuthorize("hasAnyRole('Developer', 'Tester')")
//	 @GetMapping("/getTaskStatusCountByEmployeeId/{employeeId}")
//	    public ResponseEntity<Integer> getTaskStatusCountByEmployeeId(@PathVariable String employeeId) {
//	        // Fetch the task count for the given employee ID
//	        int taskCount = employeeService.getTaskCountByEmployeeId(employeeId);
//
//	        // Return the count as a response entity
//	        return ResponseEntity.ok(taskCount);
//	    }

}
