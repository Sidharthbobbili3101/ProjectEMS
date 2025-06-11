package com.example.main.serviceImplementation;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.main.dto.ClientHistoryDto;
import com.example.main.dto.EmployeeDto;
import com.example.main.dto.EmployeePerformanceDto;
import com.example.main.dto.TeamScreeningDto;
import com.example.main.emailUtil.EmailUtil;
import com.example.main.entity.Bdm_Client;
import com.example.main.entity.Course;
import com.example.main.entity.Deployment;
import com.example.main.entity.Employee;
import com.example.main.entity.Event;
import com.example.main.entity.Interview;
import com.example.main.entity.Rms_Interview;
import com.example.main.entity.Role;
import com.example.main.entity.SupportRequest;
import com.example.main.entity.Team;
import com.example.main.entity.lms_clients;
import com.example.main.exception.InvalidAdminId;
import com.example.main.exception.InvalidIdException;
import com.example.main.exception.ResourceNotFound;
import com.example.main.repository.Bdm_Client_Repository;
import com.example.main.repository.CourseRepository;
import com.example.main.repository.DeploymentRepository;
import com.example.main.repository.EmployeeRepository;
import com.example.main.repository.EventRepository;
import com.example.main.repository.InterviewRepository;
import com.example.main.repository.Lms_ClientRepository;
import com.example.main.repository.Rms_Interview_Repository;
import com.example.main.repository.RoleRepository;
import com.example.main.repository.SupportRequestRepository;
import com.example.main.repository.TeamRepository;
import com.example.main.service.AdminService;

import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;

@Service
public class AdminImpl implements AdminService {

	@Autowired
	private RoleRepository roleRepository;

	@Autowired
	private EmployeeRepository employeeRepository;

	@Autowired
	private CourseRepository courseRepository;

	@Autowired
	private EmailUtil emailUtil;
	
	@Autowired
	private TeamRepository teamRepository;
	
	@Autowired
	private SupportRequestRepository supportRequestRepository;
	
	@Autowired
	private EventRepository eventRepository;
	
	@Autowired
	private InterviewRepository interviewRepository;
	
	 @Autowired
	 private Lms_ClientRepository clientRepository;
	 
	 @Autowired
		private Rms_Interview_Repository rms_Interview_Repository;
	 
	 @Autowired
		private Bdm_Client_Repository bdm_Client_Repository;

	 @Autowired
		private DeploymentRepository deploymentRepository;
	 
	@SuppressWarnings("unused")
	private static final int MAX_IMAGE_SIZE = 1024 * 1024; // Example: 1 MB
	String uploadDir = "C:\\Users\\HP\\OneDrive\\Desktop\\Lms_Picture";

	private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

	@Override
	public String initRoleAndAdmin() {
		Role adminRole = new Role();
		adminRole.setRoleName("LMS Admin");
		roleRepository.save(adminRole);

		Role teamleadRole = new Role();
		teamleadRole.setRoleName("TeamLead");
		roleRepository.save(teamleadRole);

		Role developerRole = new Role();
		developerRole.setRoleName("Developer");
		roleRepository.save(developerRole);

		Role testerRole = new Role();
		testerRole.setRoleName("Tester");
		roleRepository.save(testerRole);

		Role rmsAdmin = new Role();
		rmsAdmin.setRoleName("RMS Admin");
		roleRepository.save(rmsAdmin);

		Role bdm = new Role();
		bdm.setRoleName("BDM");
		roleRepository.save(bdm);

		Role superAdmin = new Role();
		superAdmin.setRoleName("Super Admin");
		roleRepository.save(superAdmin);

		return "Success";
	}

	@Override
	public Employee addAdmin(String roleName, Employee admin) {
		Role role = roleRepository.findById(roleName).get();
		Set<Role> adminRole = new HashSet<>();
		adminRole.add(role);
		admin.setRoles(adminRole);
		String encodedPassword = encoder.encode(admin.getEmployeePassword());
		admin.setEmployeePassword(encodedPassword);
		return employeeRepository.save(admin);
	}

	public Course addCourse(Course course) {
		Course save = courseRepository.save(course);
		return save;
	}

	@Override
	public List<Course> getAllCourseDetails() {
		List<Course> list = courseRepository.findAll();
		return list;
	}

	@Override
	public Course getCourseById(String courseId) throws InvalidIdException {
		if (courseId != null) {
			Optional<Course> course = courseRepository.findById(courseId);
			return course.get();
		} else {
			throw new InvalidIdException("Id is invalid");
		}

	}
//	@Override
//	public Employee addEmployee(Employee employee, String roleName) throws Exception {
//		Role role = roleRepository.findById(roleName).get();
//		Set<Role> employeeRole = new HashSet<>();
//		employeeRole.add(role);
//		employee.setRoles(employeeRole);
//		String encodedPassword = getEncodedPassword(employee.getEmployeePassword());
//		employee.setEmployeePassword(encodedPassword);
//		emailUtil.sendMail(employee.getEmployeeId(), employee.getFirstName(), employee.getLastName(), employee.getWebMail(), employee.getWebMailPassword(), roleName, employee.getPhoneNumber(), employee.getEmployeePassword(), employee.getEmployeeEmail());
//		return employeeRepository.save(employee);
//		
//	}

	@Override
	public Employee addEmployee(Employee employee, String roleName) throws Exception {
		Role role = roleRepository.findById(roleName).get();
		Set<Role> employeeRole = new HashSet<>();
		employeeRole.add(role);
		employee.setRoles(employeeRole);

		// Store the original password before encoding
		String originalPassword = employee.getEmployeePassword();

		// Encode the password and set it to the employee object
		String encodedPassword = encoder.encode(originalPassword);
		employee.setEmployeePassword(encodedPassword);

		// Send the original password in the email
//		emailUtil.sendMail(employee.getEmployeeId(), employee.getFirstName(), employee.getLastName(),
//				employee.getWebMail(), employee.getWebMailPassword(), roleName, employee.getPhoneNumber(),
//				employee.getDateOfJoin(), originalPassword, employee.getEmployeeEmail());

		// Save the employee with the encoded password
		return employeeRepository.save(employee);
	}

	@Override
	public Employee getAdmin(String employeeId) throws InvalidAdminId {

		Optional<Employee> employee = employeeRepository.findById(employeeId);
		if (employee.isEmpty()) {
			throw new InvalidAdminId("give Valid AdminId");
		} else {
			return employee.get();
		}

	}

	@Override
	public Employee updateAdmin(String employeeId, Employee employee) throws InvalidAdminId {
		Employee employee1 = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new InvalidAdminId("Give valid AdminId"));

		if (employee.getAddress() != null) {
			employee1.setAddress(employee.getAddress());
		}
		if (employee.getEmployeeEmail() != null) {
			employee1.setEmployeeEmail(employee.getEmployeeEmail());
		}
		if (employee.getEmployeePassword() != null) {
			String encodedPassword = encoder.encode(employee.getEmployeePassword());
			employee1.setEmployeePassword(encodedPassword);
		}
		if (employee.getWebMail() != null) {
			employee1.setWebMail(employee.getWebMail());
		}
		if (employee.getWebMailPassword() != null) {
			employee1.setWebMailPassword(employee.getWebMailPassword());
		}
		if (employee.getFirstName() != null) {
			employee1.setFirstName(employee.getFirstName());
		}
		if (employee.getLastName() != null) {
			employee1.setLastName(employee.getLastName());
		}
		if (employee.getPhoneNumber() != 0) { // Assuming 0 is the default invalid value for phoneNumber
			employee1.setPhoneNumber(employee.getPhoneNumber());
		}

		return employeeRepository.save(employee1);
	}

//	@Override
//	public Employee resetPassword(String employeeId, String currentPassword, String newPassword) throws InvalidAdminId, InvalidPassword {
//		Employee employee = employeeRepository.findById(employeeId)
//				.orElseThrow(() -> new InvalidAdminId("Employee Id not found"));
//		if (passwordEncoder.matches(currentPassword, employee.getPassword())) {
//			employee.setEmployeePassword(passwordEncoder.encode(newPassword));
//			employeeRepository.save(employee);
//			return employee;
//			
//		}
//		else {
//			throw new InvalidPassword("Entered Password is Invalid");
//		}
//		
//	}

	@Override
	public List<Employee> getAllEmployee() {

		 return employeeRepository.findAllWithTeams();
	}

	@Override
	public List<Employee> getEmployeesByRole(String roleName) {

		List<Employee> filteredEmployees = employeeRepository.findAll().stream()
				.filter(emp -> emp.getRoles().stream().anyMatch(role -> role.getRoleName().equalsIgnoreCase(roleName)))
				.collect(Collectors.toList());
		Collections.sort(filteredEmployees, (e1, e2) -> e1.getFirstName().compareTo(e2.getFirstName()));
		// sortEmployeesDescending(filteredEmployees);
		return filteredEmployees;
	}

	@Override
	public List<Employee> getEmployeesNotAdmin() {
//		List<String> roles = new ArrayList<String>();
//		roles.add("TeamLead");
//		roles.add("Developer");
//		roles.add("Tester");
		List<Employee> list = employeeRepository.findAll();
		// Collections.sort(list, (e1, e2) ->
		// e1.getFirstName().compareTo(e2.getFirstName()));
		// sortEmployeesDescending(list);
		return list;
	}

	@Override
	public int getEmployeesNoByRole(String roleName) {
		List<Employee> filteredEmployees = employeeRepository.findAll().stream()
				.filter(emp -> emp.getRoles().stream().anyMatch(role -> role.getRoleName().equalsIgnoreCase(roleName)))
				.collect(Collectors.toList());
		// sortEmployeesDescending(filteredEmployees);
		return filteredEmployees.size();
	}

	@Override
	public int getTotalCourses() {
		List<Course> list = courseRepository.findAll();
		return list.size();
	}

//	@Override
//	public String updateEmployeeStatus(String employeeId, String status) throws InvalidIdException {
//		Employee employee = employeeRepository.findById(employeeId)
//				.orElseThrow(() -> new InvalidIdException("Give valid EmployeeId"));
//		if (status != null) {
//			employee.setStatus(status);
//		}
//		employeeRepository.save(employee);
//		return "status is updated to " + status + " successfully";
//
//	}

	@Override
	public List<Team> getAllTeams() {

		List<Team> list = teamRepository.findAll();

		return list;
	}

	@Override
	public int getTotalTeams() {
		List<Team> allTeams = getAllTeams();
		return allTeams.size();
	}

	public void sortEmployeesDescending(List<Employee> employees) {
		Collections.sort(employees, Comparator.comparing(Employee::getDateOfJoin).reversed());
	}

//	@Override
//	public List<Employee> getEmployeesByRoleAfterStatus(String roleName) {
//		List<Employee> byRoles_RoleNameAndStatus = employeeRepository.findByRoles_RoleNameAndStatus(roleName,
//				"Approved");
//		sortEmployeesDescending(byRoles_RoleNameAndStatus);
//		return byRoles_RoleNameAndStatus;
//	}

//	@Override
//	public List<Employee> getEmployeesNotAdminAfterStatus() {
//		List<Employee> list = employeeRepository.findByStatus("Approved");
////		List<Employee> list = employeeRepository.findByRoles_RoleNameNotAndStatus("Admin","Approved");
//		Collections.sort(list, (e1, e2) -> e1.getDateOfJoin().compareTo(e2.getDateOfJoin()));
//		sortEmployeesDescending(list);
//		return list;
//	}

	@Override
	public byte[] getProfilePicture(String employeeId) throws IOException {
		// Fetch the user entity by email
		Employee employee = employeeRepository.findByEmployeeId(employeeId);
		if (employee == null) {
			throw new IllegalArgumentException("User with employeeId does not exist.");
		}

		// Get the image path from the user object
		String imagePath = employee.getImagePath();
		if (imagePath == null || imagePath.isEmpty()) {
			throw new IllegalArgumentException("User with employeeId does not have a photo.");
		}

		// Read the photo bytes from the file
		Path photoPath = Paths.get(imagePath);
		return Files.readAllBytes(photoPath);
	}

	@Override
	@Transactional
	public void updatePhoto(String employeeId, MultipartFile photo) throws Exception {
		// Fetch the user from the database
		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new Exception("employee not found"));
		if (employee != null) {

			// Delete the old photo from the folder
			deletePhotoFromFileSystem(employee.getImagePath());

			// Save the new photo to the folder and update the user's photo path in the
			// database

			String imagePath = savePhotoToFileSystem(photo);
			employee.setImagePath(imagePath);
			employeeRepository.save(employee);
		} else {
			throw new IllegalArgumentException("User with employee does not exist.");
		}

	}

	private void deletePhotoFromFileSystem(String imagePath) throws IOException {
		if (imagePath != null) {
			Path path = Paths.get(imagePath);
			Files.deleteIfExists(path);
		}
	}

	private String savePhotoToFileSystem(MultipartFile photo) throws IOException {
		// Generate a unique filename for the new photo
		String fileName = System.currentTimeMillis() + "_" + photo.getOriginalFilename();
		// Define the upload directory
		// Create the directory if it doesn't exist
		Path directoryPath = Paths.get(uploadDir);
		Files.createDirectories(directoryPath);
		// Save the photo to the upload directory
		Path filePath = Paths.get(uploadDir, fileName);
		Files.write(filePath, photo.getBytes());
		return filePath.toString();
	}

	@Override
	@Transactional
	public void uploadPhoto(String employeeId, MultipartFile file) throws Exception {
		// Generate a unique filename
		String uniqueFileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();

		if (file.isEmpty()) {
			throw new IllegalArgumentException("File is empty");
		}

		// Save the image file to a local directory

		Path directoryPath = Paths.get(uploadDir);
		Files.createDirectories(directoryPath);

		String filePath = Paths.get(uploadDir, uniqueFileName).toString();
		Files.copy(file.getInputStream(), Paths.get(filePath), StandardCopyOption.REPLACE_EXISTING);

		// Store the image path in the database
		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new Exception("Employee not found"));
		;
		if (employee != null) {
			employee.setImagePath(filePath);
			employeeRepository.save(employee);
		} else {
			throw new IllegalArgumentException("User with employee id does not exist.");
		}

	}

	@Override
	public Boolean checkEmail(String email) {
		boolean result = employeeRepository.existsByEmployeeEmail(email);
		return result;
	}

	@Override
	public Boolean checkWebMail(String webMail) {
		boolean result = employeeRepository.existsByWebMail(webMail);
		return result;
	}

	@Override
	public Boolean checkPhoneNumber(long phoneNumber) {
		boolean result = employeeRepository.existsByPhoneNumber(phoneNumber);
		return result;
	}

	@Override
	public List<String> getAllEmployeeEmails() {
		return employeeRepository.findAllEmployeeEmails();
	}

	@Override
	public List<String> getAllWebMails() {
		return employeeRepository.findAllWebMails();
	}

	@Override
	public List<Long> getAllPhoneNumbers() {
		return employeeRepository.findAllPhoneNumbers();
	}

	@Override
	public Boolean checkEmailToUpdate(String employeeId, String email) {
		return employeeRepository.existsByEmailAndNotEmployeeId(email, employeeId);

	}

	@Override
	public Boolean checkPhoneNumberToUpdate(String employeeId, long phoneNumber) {
		return employeeRepository.existsByPhoneNumberAndNotEmployeeId(phoneNumber, employeeId);

	}

	@Override
	public SupportRequest createSupportRequest(SupportRequest request) throws Exception {
		if (request == null) {
			throw new Exception("invalid Data");
		} else {
			LocalDateTime now = LocalDateTime.now();

//			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

//			String formattedDateTime = now.format(now);

			request.setDateTime(now);
			request.setStatus(true);
			SupportRequest save = supportRequestRepository.save(request);
			return save;
		}
	}

//	@Override
//	public SupportRequest updateSupportRequest(int ticketId, SupportRequest request) throws InvalidIdException {
//
//		SupportRequest supportRequest = supportRequestRepository.findById(ticketId)
//				.orElseThrow(() -> new InvalidIdException(" TockenId not found"));
//
//		LocalDateTime now = LocalDateTime.now();
//
////		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
//
////		String formattedDateTime = now.format(formatter);
//		supportRequest.setDateTime(now);
//
//		if (request.getDateTime() != null) {
//			supportRequest.setDateTime(now);
//		}
//		if (request.getStatus() != null) {
//			supportRequest.setStatus(false);
//
//		}
//		if (request.getDescription() != null) {
//			supportRequest.setDescription(request.getDescription());
//		}
//		SupportRequest save = supportRequestRepository.save(supportRequest);
//		return save;
//	}

	@Override
	public SupportRequest updateSupportRequest(int ticketId, SupportRequest request) throws InvalidIdException {
		SupportRequest supportRequest = supportRequestRepository.findById(ticketId)
				.orElseThrow(() -> new InvalidIdException("Ticket ID not found"));

		LocalDateTime now = LocalDateTime.now();

		// Update only if fields are non-null
		if (request.getDescription() != null) {
			supportRequest.setDescription(request.getDescription());
		}


		if (request.getStatus() != null) {
			supportRequest.setStatus(request.getStatus());
		}

		supportRequest.setDateTime(now); // Always update dateTime
		return supportRequestRepository.save(supportRequest); // Save and return updated request

	}

	@Override
	public SupportRequest updateStatusSupportRequest(int ticketId) throws InvalidIdException {

		SupportRequest supportRequest = supportRequestRepository.findById(ticketId)
				.orElseThrow(() -> new InvalidIdException(" TockenId not found"));

		supportRequest.setStatus(false);

		SupportRequest save = supportRequestRepository.save(supportRequest);
		return save;
	}

	@Override
	public SupportRequest getSupportRequestById(int ticketId) throws InvalidIdException {
		SupportRequest supportRequest = supportRequestRepository.findById(ticketId)
				.orElseThrow(() -> new InvalidIdException("ticketId not found"));
		return supportRequest;
	}

	@Override
	public List<SupportRequest> getAllSupportRequest() {
		List<SupportRequest> supportRequests = supportRequestRepository.findAll();
		List<SupportRequest> list = supportRequests.stream()
				.sorted((r1, r2) -> r2.getDateTime().compareTo(r1.getDateTime())) // Descending order
				.collect(Collectors.toList());

		return list;
	}

//	@Override
//	public String sendRequestReply(int ticketId, String employeeId, String replyMsg)
//			throws InvalidIdException, UnsupportedEncodingException, MessagingException {
//		SupportRequest supportRequest = supportRequestRepository.findById(ticketId)
//				.orElseThrow(() -> new InvalidIdException("ticketId not found"));
//		Employee employee = employeeRepository.findByEmployeeId(employeeId);
////		emailUtil.sendRequestReplyMail(ticketId, supportRequest.getSubject(), employeeId, employee.getEmployeeEmail(),
////				replyMsg);
//		return "Reply send Successfully";
//		
//		
//	}

//	@Override
//	public String sendRequestReply(int ticketId, String employeeId, String replyMsg)
//			throws InvalidIdException, UnsupportedEncodingException, MessagingException {
//
//		// Fetch the support request and employee details
//		SupportRequest supportRequest = supportRequestRepository.findById(ticketId)
//				.orElseThrow(() -> new InvalidIdException("Ticket ID not found"));
//		Employee employee = employeeRepository.findByEmployeeId(employeeId);
//
//		// Send email reply
//		emailUtil.sendRequestReplyMail(ticketId, supportRequest.getSubject(), employeeId, employee.getEmployeeEmail(),
//				replyMsg);
//
//		return "Reply sent successfully";
//	}
	
	
	
	@Override
	public SupportRequest sendRequestReply(int ticketId, String employeeId, String replyMsg) throws InvalidIdException, UnsupportedEncodingException, MessagingException {

	    // Fetch the support request and employee details
	    SupportRequest supportRequest = supportRequestRepository.findById(ticketId)
	            .orElseThrow(() -> new InvalidIdException("Ticket ID not found"));

	    Employee employee = employeeRepository.findByEmployeeId(employeeId);

	    // Send email reply
	    emailUtil.sendRequestReplyMail(ticketId, supportRequest.getSubject(), employeeId, employee.getEmployeeEmail(), replyMsg);

	    // Return the support request after sending the reply
	    return supportRequest;
	}



	@Override
	public Event createEvent(Event event) throws Exception {
		if (event == null) {
			throw new Exception("invalid Data");
		} else {
			Event save = eventRepository.save(event);
			return save;
		}

	}
	
	@Override
	public Event updateEvent(int eventId, Event event) throws InvalidIdException {
	    Event event1 = eventRepository.findById(eventId)
	            .orElseThrow(() -> new InvalidIdException("EventId not found"));

	    if (event.getSubject() != null) {
	        event1.setSubject(event.getSubject());
	    }
	    if (event.getDateTime() != null) {
	        event1.setDateTime(event.getDateTime());
	    }
	    if (event.getDescription() != null) {
	        event1.setDescription(event.getDescription());
	    }
	    if (event.getStatus() != null) {
	        event1.setStatus(event.getStatus());
	        event1.setIsStatusManual(true); 
	    } else {
	        event1.setIsStatusManual(false); // Explicitly set to false if status is null
	    }
	    
	    return eventRepository.save(event1);
	}

	@Override
	public Event getEventById(int eventId) throws InvalidIdException {
		Event event = eventRepository.findById(eventId).orElseThrow(() -> new InvalidIdException("ticketId not found"));
		return event;
	}

	
	@Override
	public List<Event> getAllEvents() {
	    List<Event> events = eventRepository.findAll();
	    LocalDateTime now = LocalDateTime.now();

	    for (Event e : events) {
	        // Skip if status was manually set or event is CANCELLED
	    	if (Boolean.TRUE.equals(e.getIsStatusManual()) || "CANCELLED".equalsIgnoreCase(e.getStatus())) {
	            continue;
	        }

	        // Auto-set status only for non-manual events
	        if (e.getDateTime().isBefore(now)) {
	            e.setStatus("COMPLETED");
	        } else if (e.getDateTime().isEqual(now)) {
	            e.setStatus("INPROGRESS");
	        } else if (e.getDateTime().isAfter(now)) {
	            e.setStatus("YET_TO_BE");
	        }
	    }

	    return events.stream()
	        .sorted((r1, r2) -> r2.getDateTime().compareTo(r1.getDateTime()))
	        .collect(Collectors.toList());
	}


	public void scheduleInterview(String teamName, String employeeId, String interviewTimeStr) throws Exception {
	    Team team = teamRepository.findByTeamName(teamName)
	            .orElseThrow(() -> new Exception("Team not found: " + teamName));

	    Employee teamLead = employeeRepository.findById(employeeId)
	            .orElseThrow(() -> new Exception("Team Lead not found with ID: " + employeeId));

//	    Bdm_Client client = bdm_Client_Repository.findById(companyId)
//	            .orElseThrow(() -> new Exception("Client not found with ID: " + companyId));

	    LocalDateTime interviewTime = LocalDateTime.parse(interviewTimeStr);

	    Interview interview = new Interview();
	    interview.setTeam(team);
	    interview.setTeamLead(teamLead);
	    interview.setInterviewTime(interviewTime);
	    
	   
	    Rms_Interview rmsInterview = new Rms_Interview();
	    rmsInterview.setInterviewDateTime(interviewTime);
	    rmsInterview.setTeamLead(teamLead);


	    rms_Interview_Repository.save(rmsInterview);
	}


//	@Override
//	public List<lms_clients> getAllClient() {
//		// TODO Auto-generated method stub
//		 return clientRepository.findAll();
//	}

		@Override
		public Team updateTeams(String teamName, Team updatedTeam) throws Exception {
			Team existingTeam = teamRepository.findById(teamName)
					.orElseThrow(() -> new ResourceNotFound("Team with name " + teamName + " not found"));
			existingTeam.setMeetingLink(updatedTeam.getMeetingLink());
			if (updatedTeam.getCourse() != null && !updatedTeam.getCourse().isEmpty()) {
				Course newCourse = updatedTeam.getCourse().iterator().next();
				Course foundCourse = courseRepository.findById(newCourse.getCourseName()).orElseThrow(
						() -> new ResourceNotFound("Course with name " + newCourse.getCourseName() + " not found"));
				List<Course> updatedCourses = new ArrayList<>();
				updatedCourses.add(foundCourse);

				existingTeam.setCourse(updatedCourses);
			}
			if (updatedTeam.getEmployee() != null) {
				List<Employee> updatedEmployees = new ArrayList<>();
				for (Employee emp : updatedTeam.getEmployee()) {
					Employee employee = employeeRepository.findById(emp.getEmployeeId()).orElseThrow(
							() -> new ResourceNotFound("Employee with ID " + emp.getEmployeeId() + " not found"));
					updatedEmployees.add(employee);
					employee.setTeam(existingTeam);
				}
				existingTeam.setEmployee(updatedEmployees);
			}

			return teamRepository.save(existingTeam);
		}

		@Override
		public List<TeamScreeningDto> getTeamScreeningDetails() {
		    List<Team> teams = teamRepository.findAll();
		    List<TeamScreeningDto> result = new ArrayList<>();

		    for (Team team : teams) {
		        TeamScreeningDto dto = new TeamScreeningDto();
		        dto.setTeamName(team.getTeamName());

		        // Fetch all interviews and get count
		        List<Interview> interviews = interviewRepository.findByTeam(team);
		        dto.setScreeningCount(interviews.size());

		        if (!interviews.isEmpty()) {
		            Interview latest = interviews.get(interviews.size() - 1);
		            dto.setScreeningDate(latest.getInterviewTime().toLocalDate().toString());
		            dto.setTeamLeadName(latest.getTeamLead().getFirstName() + " " + latest.getTeamLead().getLastName());
		            dto.setStatus("Completed");
		        } else {
		            dto.setScreeningDate("N/A");
		            dto.setTeamLeadName("N/A");
		            dto.setStatus("Pending");
		        }

		        // Get latest deployment status for each employee as performance
		        List<EmployeePerformanceDto> employeePerformance = team.getEmployee().stream()
		            .map(emp -> {
		                Deployment latestDeployment = deploymentRepository.findTopByEmployeeOrderByDeploymentIdDesc(emp);
		                String performance = (latestDeployment != null) ? latestDeployment.getDeploymentStatus() : "Not Reviewed";
		                return new EmployeePerformanceDto(emp.getFirstName() + " " + emp.getLastName(), performance);
		            })
		            .collect(Collectors.toList());

		        dto.setEmployees(employeePerformance);
		        result.add(dto);
		    }

		    return result;
		}

		
		@Override
		public List<ClientHistoryDto> getAllClientHistory() {
		   
		    List<Rms_Interview> interviews = rms_Interview_Repository.findAll();
		    List<ClientHistoryDto> historyList = new ArrayList<>();
		    DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

		    for (Rms_Interview interview : interviews) {
		        String employeeName = interview.getEmployeeName();
		  
		        String companyName = "Unknown";

		        if (interview.getBdmClient() != null && interview.getBdmClient().getCompanyName() != null) {
		            companyName = interview.getBdmClient().getCompanyName();
		            System.out.println(" Company from bdmClient: " + companyName);
		        } else {
		            System.out.println(" No company assigned to this interview.");
		        }

		        // Build DTO
		        ClientHistoryDto dto = new ClientHistoryDto();
		        dto.setEmployeeNames(List.of(employeeName));
		        dto.setInterviewStatus(interview.getInterviewStatus());
		        dto.setDate(interview.getInterviewDateTime());
		        dto.setCompanyName(companyName);

		        if (interview.getInterviewDateTime() != null) {
		            System.out.println(" Interview Date: " + interview.getInterviewDateTime().format(dtf));
		        } else {
		            System.out.println("Interview Date is null");
		        }

		        historyList.add(dto);
		    }
		    return historyList;
		}
		
	    @Override
	    public EmployeeDto getEmployeeByName(String firstName, String lastName) {
	        Employee employee = employeeRepository.findByFirstNameAndLastName(firstName, lastName);
	        if (employee == null) {
	            return null;
	        }
	        
	        EmployeeDto dto = new EmployeeDto();
	        dto.setEmployeeId(employee.getEmployeeId());
	        dto.setFirstName(employee.getFirstName());
	        dto.setLastName(employee.getLastName());
	        dto.setEmployeeEmail(employee.getEmployeeEmail());
	        dto.setPhoneNumber(employee.getPhoneNumber());
	        dto.setJobRole(employee.getJobRole());
	        dto.setExperience(employee.getExperience());
	        dto.setStatus(employee.getStatus());
	        dto.setTeamName(employee.getTeam() != null ? employee.getTeam().getTeamName() : "No Team");	        
	        return dto;
	    }


	    @Override
	    public List<EmployeeDto> getLatestEmployeePerformances(String employeeId) {
	        return employeeRepository.findLatestPerformanceByEmployeeId(employeeId);
	    }
}
