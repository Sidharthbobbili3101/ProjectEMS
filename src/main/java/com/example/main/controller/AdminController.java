package com.example.main.controller;

import java.io.IOException;

import java.io.UnsupportedEncodingException;
import java.util.List;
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
import com.example.main.dto.EmployeeDto;
import com.example.main.dto.TeamScreeningDto;
import com.example.main.entity.Bdm_Client;
import com.example.main.entity.Course;
import com.example.main.entity.Employee;
import com.example.main.entity.Event;
import com.example.main.entity.SupportRequest;
import com.example.main.entity.Team;
import com.example.main.entity.lms_clients;
import com.example.main.exception.InvalidAdminId;
import com.example.main.exception.InvalidIdException;
import com.example.main.service.AdminService;
import com.example.main.service.BdmService;
import com.example.main.service.TeamLeadService;

import jakarta.annotation.PostConstruct;
import jakarta.mail.MessagingException;

@RestController
@CrossOrigin(origins = "*", allowedHeaders = "*")

public class AdminController {

	@Autowired
	private AdminService adminService;
	
	@Autowired
	private BdmService bdmService;
	
	@Autowired
	private TeamLeadService teamLeadService;

	// private static final String UPLOAD_DIR = "./uploads";

	@PostConstruct
	public void initRoleAndAdmin() {
		adminService.initRoleAndAdmin();
	}

	@PostMapping("/addAdmin")
	public ResponseEntity<Employee> addAdmin(@RequestParam String roleName, @RequestBody Employee admin) {

		Employee addAdmin = adminService.addAdmin(roleName, admin);
		return new ResponseEntity<Employee>(addAdmin, HttpStatus.OK);

	}

	@PreAuthorize("hasRole('LMS Admin')")
	@GetMapping("/checkEmail/{email}")
	public ResponseEntity<Boolean> checkEmail(@PathVariable String email) {
		Boolean result = adminService.checkEmail(email);
		return new ResponseEntity<Boolean>(result, HttpStatus.OK);
	}

	@PreAuthorize("hasRole('LMS Admin')")
	@GetMapping("/checkWebMail/{webMail}")
	public ResponseEntity<Boolean> checkWebMail(@PathVariable String webMail) {
		Boolean result = adminService.checkWebMail(webMail);
		return new ResponseEntity<Boolean>(result, HttpStatus.OK);
	}

	@PreAuthorize("hasRole('LMS Admin')")
	@GetMapping("/checkPhoneNumber/{phoneNumber}")
	public ResponseEntity<Boolean> checkPhoneNumber(@PathVariable long phoneNumber) {
		Boolean result = adminService.checkPhoneNumber(phoneNumber);
		return new ResponseEntity<Boolean>(result, HttpStatus.OK);
	}

	@PreAuthorize("hasRole('LMS Admin')")
	@GetMapping("/checkEmailToUpdate/{employeeId}/{email}")
	public ResponseEntity<Boolean> checkEmailToUpdate(@PathVariable String employeeId, @PathVariable String email) {
		Boolean result = adminService.checkEmailToUpdate(employeeId, email);
		return new ResponseEntity<Boolean>(result, HttpStatus.OK);
	}

	@PreAuthorize("hasRole('LMS Admin')")
	@GetMapping("/checkPhoneNumberToUpdate/{employeeId}/{phoneNumber}")
	public ResponseEntity<Boolean> checkPhoneNumberToUpdate(@PathVariable String employeeId,
			@PathVariable long phoneNumber) {
		Boolean result = adminService.checkPhoneNumberToUpdate(employeeId, phoneNumber);
		return new ResponseEntity<Boolean>(result, HttpStatus.OK);
	}

	@PreAuthorize("hasRole('LMS Admin')")
	@GetMapping("/AllEmails")
	public List<String> getAllEmployeeEmails() {
		return adminService.getAllEmployeeEmails();
	}

	@PreAuthorize("hasRole('LMS Admin')")
	@GetMapping("/AllWebMails")
	public List<String> getAllWebmails() {
		return adminService.getAllWebMails();
	}

	@PreAuthorize("hasRole('LMS Admin')")
	@GetMapping("/AllPhoneNumbers")
	public List<Long> getAllPhoneNumbers() {
		return adminService.getAllPhoneNumbers();
	}

	@PreAuthorize("hasRole('LMS Admin')")
	@GetMapping("/getCourselist")
	public ResponseEntity<List<Course>> getAllCourses() {
		List<Course> courses = adminService.getAllCourseDetails();
		return new ResponseEntity<List<Course>>(courses, HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('LMS Admin','RMS Admin')")
	@GetMapping("/getAdmin/{employeeId}")
	public ResponseEntity<Employee> getAdmin(@PathVariable String employeeId) throws InvalidAdminId {
		Employee admin = adminService.getAdmin(employeeId);
		return new ResponseEntity<Employee>(admin, HttpStatus.OK);
	}

	@PreAuthorize("hasRole('LMS Admin','RMS Admin')")
	@PutMapping("/updateAdmin/{employeeId}")
	public ResponseEntity<Employee> updateAdmin(@PathVariable String employeeId, @RequestBody Employee employee)
			throws InvalidAdminId {
		Employee admin = adminService.updateAdmin(employeeId, employee);
		return new ResponseEntity<Employee>(admin, HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('RMS Admin','LMS Admin')")
	@PostMapping("/addEmployee/{roleName}")
	public ResponseEntity<Employee> addEmployee(@RequestBody Employee employee, @PathVariable String roleName)
			throws Exception {

		Employee addEmployee = adminService.addEmployee(employee, roleName);
		return new ResponseEntity<Employee>(addEmployee, HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('LMS Admin','RMS Admin')")
	@GetMapping("/getEmployeeList")
	public ResponseEntity<List<Employee>> getAllEmployee() throws InvalidAdminId {
		List<Employee> employees = adminService.getAllEmployee();
		return new ResponseEntity<List<Employee>>(employees, HttpStatus.OK);
	}

	@PreAuthorize("hasRole('LMS Admin')")
	@GetMapping("/employees/byRole")
	public ResponseEntity<List<Employee>> getEmployeesByRole(@RequestParam String roleName) {
		List<Employee> employees = adminService.getEmployeesByRole(roleName);
		return ResponseEntity.ok(employees);
	}

	@PreAuthorize("hasAnyRole('LMS Admin','RMS Admin')")
	@GetMapping("/employees/notAdmin")
	public ResponseEntity<List<Employee>> getEmployeesNotAdmin() {
		List<Employee> employees = adminService.getEmployeesNotAdmin();
		return ResponseEntity.ok(employees);

	}

//	@PreAuthorize("hasRole('Admin')")
//	@PutMapping("/resetPassword/{employeeId}/{currentPassword}/{newPassword}")
//	public  void resetPassword(@PathVariable String employeeId,@PathVariable String currentPassword,
//			@PathVariable String newPassword) throws InvalidAdminId, InvalidPassword {
//
//	 adminService.resetPassword(employeeId, currentPassword, newPassword);
//		
//	}

	@PreAuthorize("hasRole('LMS Admin')")
	@GetMapping("/getTotalCourses")
	public ResponseEntity<Integer> getTotalCourses() {
		int courses = adminService.getTotalCourses();
		return new ResponseEntity<Integer>(courses, HttpStatus.OK);
	}

//	@PreAuthorize("hasRole('Admin')")
//	@PutMapping("/updateEmployeeStatus/{employeeId}")
//	public ResponseEntity<String> updateEmployeeStatus(@PathVariable String employeeId, @RequestBody String  status)
//			throws InvalidAdminId, InvalidIdException {
//		String result = adminService.updateEmployeeStatus(employeeId, status);
//		return new ResponseEntity<String>(result, HttpStatus.OK);
//	}

//	@PreAuthorize("hasRole('Admin')")
//	@PutMapping("/updateEmployeeStatus/{employeeId}")
//	public ResponseEntity<String> updateEmployeeStatus(@PathVariable String employeeId, @RequestBody String status)
//			throws InvalidAdminId, InvalidIdException {
//		try {
//			String result = adminService.updateEmployeeStatus(employeeId, status);
//			return new ResponseEntity<>(result, HttpStatus.OK);
//		} catch (InvalidAdminId | InvalidIdException e) {
//			return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
//		} catch (Exception e) {
//			return new ResponseEntity<>("An error occurred while updating employee status.",
//					HttpStatus.INTERNAL_SERVER_ERROR);
//		}
//	}

//	@PreAuthorize("hasRole('Admin')")
//	@GetMapping("/employeesAfterStatus/byRole")
//	public ResponseEntity<List<Employee>> getEmployeesByRoleAfterStatus(@RequestParam String roleName) {
//		List<Employee> employees = adminService.getEmployeesByRoleAfterStatus(roleName);
//
//		return ResponseEntity.ok(employees);
//
//	}

	@PreAuthorize("hasRole('LMS Admin')")
	@GetMapping("/employeesNumber/byRole/{roleName}")
	public ResponseEntity<Integer> getEmployeesNoByRole(@PathVariable String roleName) {
		int employees = adminService.getEmployeesNoByRole(roleName);
		return ResponseEntity.ok(employees);
	}

//	@PreAuthorize("hasRole('Admin')")
//	@GetMapping("/employeesAfterStatus/notAdmin")
//	public ResponseEntity<List<Employee>> getEmployeesNotAdminAfterStatus() {
//		List<Employee> employees = adminService.getEmployeesNotAdminAfterStatus();
//		return ResponseEntity.ok(employees);
//
//	}
//
	@PreAuthorize("hasRole('LMS Admin')")
	@GetMapping("/getAllTeam")
	public ResponseEntity<List<Team>> getAllTeams() {
		List<Team> teams = adminService.getAllTeams();
		return ResponseEntity.ok(teams);

	}

	@PreAuthorize("hasRole('LMS Admin')")
	@GetMapping("/getTotalTeams")
	public ResponseEntity<Integer> getTotalTeams() {
		int teams = adminService.getTotalTeams();
		return ResponseEntity.ok(teams);

	}

	@PreAuthorize("hasAnyRole('LMS Admin','Developer', 'Tester','TeamLead')")
	@PostMapping("/addSupportRequest")
	public ResponseEntity<SupportRequest> addSupportRequest(@RequestBody SupportRequest request) throws Exception {

		SupportRequest SupportRequest = adminService.createSupportRequest(request);
		return new ResponseEntity<SupportRequest>(SupportRequest, HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('LMS Admin','Developer', 'Tester')")
	@GetMapping("/getSupportRequest/{ticketId}")
	public ResponseEntity<SupportRequest> getSupportRequest(@PathVariable int ticketId) throws InvalidIdException {
		SupportRequest supportRequest = adminService.getSupportRequestById(ticketId);
		return new ResponseEntity<SupportRequest>(supportRequest, HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('LMS Admin','Developer', 'Tester')")
	@GetMapping("/getAllSupportRequest")
	public ResponseEntity<List<SupportRequest>> getAllSupportRequest() {
		List<SupportRequest> supportRequest = adminService.getAllSupportRequest();
		return new ResponseEntity<List<SupportRequest>>(supportRequest, HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('LMS Admin','TeamLead','Developer', 'Tester')")
	@PutMapping("/updateSupportRequest/{ticketId}")
	public ResponseEntity<SupportRequest> updateSupportRequest(@PathVariable int ticketId,
			@RequestBody SupportRequest request) throws InvalidIdException {
		SupportRequest supportRequest = adminService.updateSupportRequest(ticketId, request);
		return new ResponseEntity<SupportRequest>(supportRequest, HttpStatus.OK);
	}

//	@PreAuthorize("hasRole('LMS Admin')")
//	@PostMapping("/sendRequestReply/{ticketId}/{employeeId}")
//	public ResponseEntity<String> SendRequestReply(@PathVariable int ticketId, @PathVariable String employeeId,
//			@RequestBody String replyMsg) throws InvalidIdException, UnsupportedEncodingException, MessagingException {
//		String result = adminService.sendRequestReply(ticketId, employeeId, replyMsg);
//		adminService.updateStatusSupportRequest(ticketId);
//		return ResponseEntity.ok(result);
//	}
	
	@PreAuthorize("hasRole('LMS Admin')")
	@PostMapping("/sendRequestReply/{ticketId}/{employeeId}")
	public ResponseEntity<String> sendRequestReply(@PathVariable int ticketId, @PathVariable String employeeId,
	        @RequestBody String replyMsg) throws InvalidIdException, UnsupportedEncodingException, MessagingException {

	    // Send the reply and email
	    SupportRequest supportRequest = adminService.sendRequestReply(ticketId, employeeId, replyMsg);

	    // Optionally, update the status of the support request
	    adminService.updateStatusSupportRequest(ticketId);

	    return ResponseEntity.ok("Reply sent successfully to " + supportRequest.getSubject());
	}


//	@PreAuthorize("hasRole('LMS Admin')")
//	@PostMapping("/sendRequestReply/{ticketId}/{employeeId}")
//	public ResponseEntity<String> SendRequestReply(@PathVariable int ticketId, @PathVariable String employeeId,
//			@RequestBody String replyMsg) throws InvalidIdException, UnsupportedEncodingException, MessagingException {
//
//		// Send the reply and email
//		String result = adminService.sendRequestReply(ticketId, employeeId, replyMsg);
//
//		// Update the status of the support request
//		adminService.updateStatusSupportRequest(ticketId);
//
//		return ResponseEntity.ok(result);
//	}

	@PreAuthorize("hasRole('LMS Admin')")
	@PostMapping("/addEvent")
	public ResponseEntity<Event> addEvent(@RequestBody Event event) throws Exception {

		Event save = adminService.createEvent(event);
		return new ResponseEntity<Event>(save, HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('LMS Admin','Developer', 'Tester')")
	@GetMapping("/getEvent/{eventId}")
	public ResponseEntity<Event> getEvent(@PathVariable int eventId) throws InvalidIdException {
		Event event = adminService.getEventById(eventId);
		return new ResponseEntity<Event>(event, HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('LMS Admin','Developer', 'Tester')")
	@GetMapping("/getAllEvents")
	public ResponseEntity<List<Event>> getAllEvents() {
		List<Event> events = adminService.getAllEvents();
		return new ResponseEntity<List<Event>>(events, HttpStatus.OK);
	}

	@PreAuthorize("hasRole('LMS Admin')")
	@PutMapping("/updateEvent/{eventId}")
	public ResponseEntity<Event> updateEvent(@PathVariable int eventId, @RequestBody Event event)
			throws InvalidIdException {
		Event save = adminService.updateEvent(eventId, event);
		return new ResponseEntity<Event>(save, HttpStatus.OK);
	}
//	@PreAuthorize("hasRole('Admin')")
//	@PostMapping("/sendRequestReply/{ticketId}/{employeeId}")
//	public ResponseEntity<String> SendRequestReply(@PathVariable int ticketId, @PathVariable String employeeId,@RequestBody String replyMsg)
//			throws InvalidIdException, UnsupportedEncodingException, MessagingException {
//		String result = adminService.sendRequestReply(ticketId,employeeId,replyMsg);
//		return new ResponseEntity<String>(result, HttpStatus.OK);
//	}

	@PreAuthorize("hasRole('LMS Admin')")
	@PostMapping("/uploadPhotoAdmin/{employeeId}")
	public ResponseEntity<String> uploadPhoto(@PathVariable String employeeId, @RequestParam("file") MultipartFile file)
			throws Exception {
		try {
			adminService.uploadPhoto(employeeId, file);
			return ResponseEntity.ok("Photo uploaded successfully for user with employeeId ");
		} catch (IOException e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Error uploading photo: " + e.getMessage());
		}
	}

	@PreAuthorize("hasRole('LMS Admin')")
	@GetMapping("/getPhotoAdmin/{employeeId}")
	public ResponseEntity<ByteArrayResource> getPhoto(@PathVariable String employeeId) {
		try {
			// Get the photo bytes for the given email
			byte[] photoBytes = adminService.getProfilePicture(employeeId);

			// Create a ByteArrayResource from the photo bytes
			ByteArrayResource resource = new ByteArrayResource(photoBytes);
			// Return ResponseEntity with the resource
			return ResponseEntity.ok().header("Content-Type", "image/jpeg").body(resource);
		} catch (IOException e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
		}
	}
	
	@PreAuthorize("hasRole('LMS Admin')")
	 @PostMapping("/scheduleInterview/{teamName}/{employeeId}/{interviewTime}")
	    public ResponseEntity<String> scheduleInterview(
	            @PathVariable String teamName,
	            @PathVariable String employeeId,
	            @PathVariable String interviewTime) {

	        try {
	        	adminService.scheduleInterview(teamName, employeeId, interviewTime);
	            return ResponseEntity.ok("Interview scheduled successfully.");
	        } catch (Exception e) {
	            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
	        }
	    }

	@PreAuthorize("hasRole('LMS Admin')")
	@GetMapping("/AllClientHistory")
	public ResponseEntity<List<ClientHistoryDto>> AllClientsHistory() {
	    List<ClientHistoryDto> data = adminService.getAllClientHistory();
	    return ResponseEntity.ok(data);
	}

	
//	@GetMapping("/AllClient")
//	public List<lms_clients> AllClients() {
//		return adminService.getAllClient();
//	}
	
	
	@PreAuthorize("hasRole('LMS Admin')")
	@PutMapping("/updateTeams/{teamName}")
	public ResponseEntity<Team> updateTeams(@PathVariable String teamName, @RequestBody Team updatedTeam)
			throws Exception {
		Team updateTeam = adminService.updateTeams(teamName, updatedTeam);
		return ResponseEntity.ok(updateTeam);
	}
	
	@PreAuthorize("hasRole('LMS Admin')")
	@DeleteMapping("/deleteTeams/{teamName}")
	public ResponseEntity<String> deleteTeams(@PathVariable String teamName) throws Exception {
		String deleteTeam = teamLeadService.deleteTeam(teamName);
		return ResponseEntity.ok(deleteTeam);
	}
	
	// TeamLeadController.java or any appropriate controller
	@PreAuthorize("hasRole('LMS Admin')")
	@GetMapping("/teamscreening-details")
	public ResponseEntity<List<TeamScreeningDto>> getTeamScreeningDetails() {
	    List<TeamScreeningDto> list = adminService.getTeamScreeningDetails();
	    return ResponseEntity.ok(list);
	}

	@PreAuthorize("hasRole('LMS Admin')")
	 @GetMapping("/employee/by-name")
	    public ResponseEntity<EmployeeDto> getEmployeeByName(
	            @RequestParam String firstName,
	            @RequestParam String lastName) {
	        EmployeeDto employee = adminService.getEmployeeByName(firstName, lastName);
	        if (employee != null) {
	            return ResponseEntity.ok(employee);
	        }
	        return ResponseEntity.notFound().build();
	    }
	
	
	@GetMapping("/performance-latest/{employeeId}")
	public ResponseEntity<List<EmployeeDto>> getScreeningReport(@PathVariable String employeeId) {
	    List<EmployeeDto> reports = adminService.getLatestEmployeePerformances(employeeId);
	    return ResponseEntity.ok(reports);
	}
	
}
