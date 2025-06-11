package com.example.main.serviceImplementation;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.main.dto.ClientHistoryDto;
import com.example.main.dto.SessionsDTO;
import com.example.main.dto.TeamScreeningDto;
import com.example.main.entity.AttendedSession;
import com.example.main.entity.Course;
import com.example.main.entity.CreateSessionsRequest;
import com.example.main.entity.Deployment;
import com.example.main.entity.Employee;
import com.example.main.entity.EmployeeTask;
import com.example.main.entity.EmployeeTaskStatus;
import com.example.main.entity.Interview;
import com.example.main.entity.Leave;
import com.example.main.entity.RelieveReq;
import com.example.main.entity.Rms_Interview;
import com.example.main.entity.Role;
import com.example.main.entity.Sessions;
import com.example.main.entity.SubCourse;
import com.example.main.entity.Task;
import com.example.main.entity.Team;
import com.example.main.exception.InvalidDurationException;
import com.example.main.exception.ResourceNotFound;
import com.example.main.repository.AttendedSessionRepository;
import com.example.main.repository.CourseRepository;
import com.example.main.repository.DeploymentRepository;
import com.example.main.repository.EmployeeRepository;
import com.example.main.repository.EmployeeTaskRepository;
import com.example.main.repository.EmployeeTaskStatusRepository;
import com.example.main.repository.InterviewRepository;
import com.example.main.repository.LeaveRepository;
import com.example.main.repository.RelieveReqRepository;
import com.example.main.repository.Rms_Interview_Repository;
import com.example.main.repository.SessionRepository;
import com.example.main.repository.SubCourseRepository;
import com.example.main.repository.TaskRepository;
import com.example.main.repository.TeamRepository;
import com.example.main.service.TeamLeadService;

import jakarta.transaction.Transactional;

@Service

public class TeamLeadImplementation implements TeamLeadService {

	@Autowired

	private EmployeeRepository employeeRepository;

	@Autowired

	private CourseRepository courseRepository;

	@Autowired

	private SubCourseRepository subCourseRepository;

	@Autowired

	private RelieveReqRepository relieveReqRepository;

	@Autowired

	private TeamRepository teamRepository;

	@Autowired

	private TaskRepository taskRepository;

	@Autowired

	private SessionRepository sessionRepository;

	@Autowired

	private LeaveRepository leaveRepository;

	@Autowired

	private AttendedSessionRepository attendedSessionRepository;

	@Autowired

	private DeploymentRepository deploymentRepository;

	@Autowired

	private EmployeeTaskStatusRepository taskStatusRepository;

	@Autowired

	private InterviewRepository interviewRepository;

	@Autowired

	private Rms_Interview_Repository rms_Interview_Repository;
	
	@Autowired

	private EmployeeTaskRepository employeeTaskRepository;

	@SuppressWarnings("unused")

	private static final int MAX_IMAGE_SIZE = 1024 * 1024; // Example: 1 MB

//	String uploadDir = "C:\\Users\\91910\\Desktop\\LMS_PROJECT\\Photos";

	String uploadDir = "C:\\Users\\moini\\Desktop\\W3Softech\\RMS\\rms_back_end\\images";

	@Override

	public Employee getTeamLead(String employeeId) throws Exception {

		Employee employee = employeeRepository.findById(employeeId)

				.orElseThrow(() -> new Exception("Employee Id not found"));

		return employee;

	}

	@SuppressWarnings("unlikely-arg-type")

	@Override

	public List<Employee> getAllEmployees() {

		List<Employee> all = employeeRepository.findAll();

		List<Employee> teamLead = new ArrayList<>();

		for (Employee employee : all) {

			Set<Role> roles = employee.getRoles(); // Assuming roles are stored as a Set of Strings

			if (roles.contains("TeamLead")) {

				teamLead.add(employee);

			}

		}

		return teamLead;

	}

	@Override

	public Course addCourse(Course course, List<SubCourse> subCourses) throws Exception {

		Course savedCourse = courseRepository.save(course);

		for (SubCourse subCourse : subCourses) {

			subCourse.setCourse(savedCourse);

			subCourseRepository.save(subCourse);

		}

		savedCourse.setSubCourses(subCourses);

		return courseRepository.save(savedCourse);

	}

	@Override

	public Team addTeamToEmployee(Team team, String teamleadId) throws Exception {

		Employee teamlead = employeeRepository.findById(teamleadId)

				.orElseThrow(() -> new ResourceNotFound("Team lead with ID " + teamleadId + " not found"));

		List<Employee> employees = new ArrayList<>();

		for (Employee emp : team.getEmployee()) {

			Employee employee = employeeRepository.findById(emp.getEmployeeId())

					.orElseThrow(() -> new ResourceNotFound("Employee with ID " + emp.getEmployeeId() + " not found"));

			employees.add(employee);

			employee.setTeam(team);

		}

		List<Course> course = new ArrayList<Course>();

		for (Course course2 : team.getCourse()) {

			Course course3 = courseRepository.findById(course2.getCourseName())

					.orElseThrow(() -> new ResourceNotFound("Course ID not found"));

			course.add(course3);

		}

		team.setCourse(course);

		team.setEmployee(employees);

		team.setTeamLeadId(teamlead.getEmployeeId());

		return teamRepository.save(team);

	}

	@Override

	public List<Team> getAllTeams(String employeeId) throws Exception {

		return teamRepository.findByTeamLeadId(employeeId);

	}

	@Override

	public Team getTeamByName(String teamName) throws Exception {

		return teamRepository.findById(teamName).orElseThrow(() -> new Exception("Team name not found"));

	}

	@Override

	public String deleteEmployeeFromTeam(String employeeId) throws Exception {

		Employee employee = employeeRepository.findById(employeeId)

				.orElseThrow(() -> new Exception("Employee not found with id: " + employeeId));

		Team team = employee.getTeam();

		if (team != null) {

			team.getEmployee().remove(employee);

			employee.setTeam(null);

			teamRepository.save(team);

			employeeRepository.save(employee);

			return "Employee deleted from the team successfully";

		} else {

			throw new Exception("Employee does not belong to any team");

		}

	}

	@Override

	public Team updateTeam(String teamName, Team updatedTeam) throws Exception {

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

	public String deleteTeam(String teamName) throws Exception {

		Team team = teamRepository.findById(teamName)

				.orElseThrow(() -> new ResourceNotFound("Team with name " + teamName + " not found"));

//		List<Employee> employees = team.getEmployee();

//		for (Employee employee : employees) {

//			employee.setTeam(null);

//			employeeRepository.save(employee);

//		}

//

//		List<Course> courses = team.getCourse();

//		for (Course course : courses) {

//			team.getCourse().remove(course);

//		}

		teamRepository.delete(team);

		return "Team deleted successfully";

	}

	@Override

	public Set<Course> getCourses(String employeeId) throws Exception {

		List<Team> byTeamLeadId = teamRepository.findByTeamLeadId(employeeId);

		Set<Course> courses = new HashSet<Course>();

		for (Team team : byTeamLeadId) {

			List<Course> course = team.getCourse();

			courses.addAll(course);

		}

		return courses;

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
	public List<Course> getAllCourses() throws Exception {
		List<Course> all = courseRepository.findAll();
		return all;
	}

	@Override
	public long getTotalTeamsByTeamLead(String employeeId) {
		List<Team> teamLeadId = teamRepository.findByTeamLeadId(employeeId);
		return teamLeadId.size();
	}

	@Override
	public List<Task> getTasksByTeamlead(String teamName) throws Exception {
		List<Task> list = taskRepository.findByTeam_TeamName(teamName);
		return list;
	}

	@Override
	public List<Sessions> createListOfSessions(String teamName, String subCourseName, CreateSessionsRequest request)
			throws Exception {
		// Fetch the team and subcourse entities
		Team team = teamRepository.findById(teamName).orElseThrow(() -> new Exception(teamName));
		SubCourse subCourse = subCourseRepository.findById(subCourseName)
				.orElseThrow(() -> new Exception(subCourseName));

		List<Sessions> createdSessions = new ArrayList<>();

		// Calculate duration in minutes
		long durationInMinutes;
		try {
			durationInMinutes = Duration.between(request.getStartTime(), request.getEndTime()).toMinutes();
			if (durationInMinutes < 0) {
				throw new InvalidDurationException();
			}
		} catch (Exception e) {
			throw new InvalidDurationException();
		}

		LocalDate currentDate = request.getStartDate();
		LocalDate endDate = request.getEndDate();

		while (!currentDate.isAfter(endDate)) {
			// Skip Saturdays and Sundays
			if (currentDate.getDayOfWeek() != java.time.DayOfWeek.SATURDAY
					&& currentDate.getDayOfWeek() != java.time.DayOfWeek.SUNDAY) {

				Sessions newSession = new Sessions();
				newSession.setClassDate(currentDate);
				newSession.setStartTime(request.getStartTime());
				newSession.setEndTime(request.getEndTime());
				newSession.setClassDuration((int) durationInMinutes);
				newSession.setTeam(team);
				newSession.setSubCourse(subCourse);

				Sessions savedSession = sessionRepository.save(newSession);
				createdSessions.add(savedSession);
			}
			currentDate = currentDate.plusDays(1);
		}

		return createdSessions;
	}

	@Override
	public int getEmployeeCount(String employeeId) throws Exception {
		// Find the employee by ID
		var employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new Exception("Employee not found with id: " + employeeId));

		// Get the team(s) related to this employee
		List<Team> teams = teamRepository.findByTeamLeadId(employeeId);

		// Count the number of employees across these teams
		int employeeCount = 0;
		for (Team team : teams) {
			employeeCount += team.getEmployee().size();
		}

		return employeeCount;
	}

	@Override
	public Sessions updateSession(int classId, SessionsDTO sessionsDTO) {
		Optional<Sessions> optionalSession = sessionRepository.findById(classId);
		if (optionalSession.isPresent()) {
			Sessions session = optionalSession.get();
			// Update session properties with values from sessionsDTO
//	            session.setClassDuration(sessionsDTO.getClassDuration());
//	            session.setClassDate(sessionsDTO.getClassDate());
//	            session.setClassStatus(sessionsDTO.getClassStatus());
			session.setStartTime(sessionsDTO.getStartTime());
			session.setEndTime(sessionsDTO.getEndTime());
//	            session.setSessionNumber(sessionsDTO.getSessionNumber());
//	            session.setMeetingLink(sessionsDTO.getMeetingLink());
			return sessionRepository.save(session);
		}
		return null; // Or throw an exception if session is not found
	}

	@Override
	public Sessions getSessionById(int classId) {
		return sessionRepository.findById(classId)
				.orElseThrow(() -> new RuntimeException("Session not found with id: " + classId));
	}

	@Override
	public void deleteSession(int classId) {
		sessionRepository.deleteById(classId);
	}

	public List<Sessions> getSessionsByEmployeeId(String employeeId) {
		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new RuntimeException("Employee not found: " + employeeId));
		return employee.getTeam().getSessions();
	}

	@Override
	public Leave createLeave(Leave leave, String employeeId) {
		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new RuntimeException("Employee not found: " + employeeId));
		leave.setEmployee(employee);
		return leaveRepository.save(leave);
	}

	@Override
	public Leave getLeave(Long leaveId) {
		return leaveRepository.findById(leaveId)
				.orElseThrow(() -> new RuntimeException("Leave not found with id: " + leaveId));
	}

	@Override
	public List<Leave> getAllLeaves() {
		List<Leave> leaves = leaveRepository.findAll();
		return leaves;
	}

	@Override
	public Leave approveLeave(Long leaveId) {
		Optional<Leave> leave = leaveRepository.findById(leaveId);
		if (leave.isPresent()) {
			Leave existingLeave = leave.get();
			existingLeave.setStatus("Granted");
			return leaveRepository.save(existingLeave);
		}
		throw new RuntimeException("Leave not found with id: " + leaveId);
	}

	@Override
	public Leave rejectLeave(Long leaveId) {
		Optional<Leave> leave = leaveRepository.findById(leaveId);
		if (leave.isPresent()) {
			Leave existingLeave = leave.get();
			existingLeave.setStatus("Rejected");
			return leaveRepository.save(existingLeave);
		}
		throw new RuntimeException("Leave not found with id: " + leaveId);
	}

	@Override
	public Leave updateLeaveStatus(Long leaveId, String status) {
		Leave leave = leaveRepository.findById(leaveId)
				.orElseThrow(() -> new RuntimeException("Leave not found with id: " + leaveId));
		if (leave.getStatus() != null) {
			throw new RuntimeException("Leave status has already been set and cannot be changed.");
		}
		leave.setStatus(status);
		return leaveRepository.save(leave);
	}

	@Override
	public List<Task> getAllTask() {
		return taskRepository.findAll();

	}

//	@Override
//	public long getCompletedTasks(String employeeId) {
//		return taskRepository.countByEmployeeIdAndStatus(employeeId, "Completed");
//	}

	@Override
	public void markSessionAsAttended(int sessionId, String employeeId) {
		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new RuntimeException("Employee not found"));

		Sessions session = sessionRepository.findById(sessionId)
				.orElseThrow(() -> new RuntimeException("Session not found"));

		AttendedSession attendedSession = attendedSessionRepository.findByEmployeeAndSession(employee, session)
				.orElse(new AttendedSession());

		attendedSession.setEmployee(employee);
		attendedSession.setSession(session);
		attendedSession.markAsAttended();

		attendedSessionRepository.save(attendedSession);
	}

	@Override
	public List<Task> getTasksByTeamLead(String employeeId) {
		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new RuntimeException("Employee not found"));

		return taskRepository.findAllByTeam_Employee_EmployeeId(employeeId);
	}

	@Override
	public List<Task> getAllTasks() {
		return taskRepository.findAll();
	}

//	@Override
//	public List<Task> getAllCompletedTasks() {
//		return taskRepository.findAllByStatus("Completed");
//	}
//
//	@Override
//	public long countCompletedTasksByEmployeeId(String employeeId) {
//		return taskRepository.countByEmployeeIdAndStatus(employeeId, "Completed");
//	}
//
//	@Override
//	public List<Task> getCompletedTasksByEmployeeId(String employeeId) {
//		return taskRepository.findByEmployeeIdAndStatus(employeeId, "Completed");
//	}

	@Override
	public double calculateAttendancePercentage(String employeeId) {
		long totalSessions = getTotalSessions(employeeId);
		long attendedSessions = getAttendedSessions(employeeId);
		long completedTasks = getCompletedTasks(employeeId);

		long totalCount = totalSessions + completedTasks;

		if (totalCount == 0) {
			return 0.0;
		}

		long attendedCount = attendedSessions + completedTasks; // Considering all tasks are marked as completed
		return (attendedCount / (double) totalCount) * 100;
	}

	@Override
	public long getTotalSessions(String employeeId) {
		return sessionRepository.countByTeam_Employee_EmployeeId(employeeId);
	}

	@Override
	public long getAttendedSessions(String employeeId) {
		return attendedSessionRepository.countByEmployeeEmployeeIdAndStatus(employeeId, "Attended");
	}

	@Override
	public Deployment addDeploymentStatus(String employeeId, String deploymentStatus) throws Exception {
		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new Exception("Employee not found"));

		Deployment deployment = new Deployment();
		deployment.setEmployee(employee);
		deployment.setDeploymentStatus(deploymentStatus);

		return deploymentRepository.save(deployment);
	}

	@Override
	public Deployment getDeploymentStatusById(Long deploymentId) throws Exception {
		return deploymentRepository.findById(deploymentId).orElseThrow(() -> new Exception("Deployment not found"));
	}

	@Override
	public List<Deployment> getAllDeploymentStatuses() {
		return deploymentRepository.findAll();
	}

	@Override
	public List<Deployment> getDeploymentsByTeamLead(String teamLeadId) {
		return deploymentRepository.findByEmployee_Team_TeamLeadId(teamLeadId);
	}

	@Override
	public List<Employee> getAllEmployeesByTeamLead(String teamLeadId) throws Exception {
		// Find all teams led by the given team lead
		List<Team> teams = teamRepository.findByTeamLeadId(teamLeadId);

		if (teams.isEmpty()) {
			throw new Exception("No teams found for the team lead with ID: " + teamLeadId);
		}

		List<Employee> employees = new ArrayList<>();

		// Iterate through each team and collect all employees
		for (Team team : teams) {
			employees.addAll(team.getEmployee());
		}

		return employees;
	}

	@Override
	public List<EmployeeTaskStatus> getTaskStatusByEmployee(String employeeId) {

//		Employee employee = employeeRepository.findById(employeeId)
//				.orElseThrow(() -> new RuntimeException("Employee not found"));
//		List<EmployeeTaskStatus> statuses = employee.getTaskStatuses();
		return null;
	}

	public List<EmployeeTaskStatus> getTaskStatusesByTaskId(String taskId) {
		return null;
	}

	@Override
	public EmployeeTaskStatus updateTaskStatus(Long id, String status) {
		EmployeeTaskStatus taskStatus = taskStatusRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Task not found"));
		taskStatus.setStatus(status);
		return taskStatusRepository.save(taskStatus);
	}

	@Override
	public EmployeeTaskStatus assignTaskToEmployee(EmployeeTaskStatus taskStatus) {
		return taskStatusRepository.save(taskStatus);
	}

	@Override
	public List<Employee> getEmployeesByTeam(String teamName) {
		return employeeRepository.findByTeam_TeamName(teamName);
	}

	@Override
	public void updateDeploymentStatus(Long deploymentId, String status) {
		Deployment deployment = deploymentRepository.findById(deploymentId)
				.orElseThrow(() -> new RuntimeException("Deployment not found with ID: " + deploymentId));

		deployment.setDeploymentStatus(status);
		deploymentRepository.save(deployment); // Persist updated status
	}

	@Override
	public long getCompletedTasks(String employeeId) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public List<Task> getAllCompletedTasks() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public long countCompletedTasksByEmployeeId(String employeeId) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public List<Task> getCompletedTasksByEmployeeId(String employeeId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public EmployeeTaskStatus updateTaskStatusForEmployee(String employeeId, String taskId, String newStatus) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public RelieveReq createRelieve(RelieveReq relieveReq, String employeeId) throws Exception {
		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new RuntimeException("Employee not found: " + employeeId));
		relieveReq.setEmployee(employee);
		return relieveReqRepository.save(relieveReq);
	}

	@Override
	public List<TeamScreeningDto> getTeamScreeningDetails(String employeeId) {
		List<Team> teams = teamRepository.findByTeamLeadId(employeeId);
		List<TeamScreeningDto> result = new ArrayList<>();

		for (Team team : teams) {
			TeamScreeningDto dto = new TeamScreeningDto();
			dto.setTeamName(team.getTeamName());

			// Get the actual lead employee info for this team
			String leadId = team.getTeamLeadId();
			Optional<Employee> leadOpt = employeeRepository.findById(leadId);

			String teamLeadName = leadOpt.map(lead -> lead.getFirstName() + " " + lead.getLastName()).orElse("N/A");
			dto.setTeamLeadName(teamLeadName);

			// Find latest interview for the team
			Interview interview = interviewRepository.findTopByTeamOrderByInterviewTimeDesc(team);
			if (interview != null) {
				dto.setScreeningDate(interview.getInterviewTime().toLocalDate().toString());
				dto.setStatus("Completed");
			} else {
				dto.setScreeningDate("N/A");
				dto.setStatus("Pending");
			}

			result.add(dto);
		}

		return result;
	}

	public List<ClientHistoryDto> getClientHistoryByTeamLeadId(String employeeId) {
		Optional<Employee> leadOpt = employeeRepository.findById(employeeId);
		if (leadOpt.isEmpty()) {
			return Collections.emptyList();
		}

		Employee lead = leadOpt.get();
		List<Rms_Interview> interviews = rms_Interview_Repository.findByTeamLead(lead);

		List<ClientHistoryDto> result = new ArrayList<>();
		for (Rms_Interview interview : interviews) {
			ClientHistoryDto dto = new ClientHistoryDto();
			dto.setEmployeeNames(List.of(interview.getEmployeeName()));
			dto.setInterviewStatus(interview.getInterviewStatus());
			dto.setDate(interview.getInterviewDateTime());

			String companyName = (interview.getBdmClient() != null && interview.getBdmClient().getCompanyName() != null)
					? interview.getBdmClient().getCompanyName()
					: "Unknown";
			dto.setCompanyName(companyName);

			result.add(dto);
		}

		return result;
	}

	@Override
	public List<Course> getAllCourseLists() {
		List<Course> list = courseRepository.findAll();
		return list;
	}

	public Course getSubCourseByCourseName(String courseName) {
		return courseRepository.findById(courseName).orElse(null);
	}

	@Override
	public List<SubCourse> getAllSubCourses() {
		return subCourseRepository.findAll();
	}

	@Override
	public List<SubCourse> addSubCourses(String courseName, List<SubCourse> subCourses) {
		Course course = courseRepository.findById(courseName).orElse(null);
		if (course == null)
			throw new RuntimeException("Course not found: " + courseName);

		for (SubCourse sub : subCourses) {
			sub.setCourse(course); // Set relationship
		}

		return subCourseRepository.saveAll(subCourses);
	}
	
//	@Override
//	public RelieveReq createRelieve(RelieveReq relieveReq, String employeeId) throws Exception {
//		Employee employee = employeeRepository.findById(employeeId)
//				.orElseThrow(() -> new RuntimeException("Employee not found: " + employeeId));
//		relieveReq.setEmployee(employee);
//		return relieveReqRepository.save(relieveReq);
//	}

	@Override
	public EmployeeTask assignTask(EmployeeTask employeeTask) {
	    // Fetch existing Employee and Task
	    Employee employee = employeeRepository.findById(employeeTask.getEmployee().getEmployeeId())
	        .orElseThrow(() -> new RuntimeException("Employee not found"));

	    Task task = taskRepository.findById(employeeTask.getTask().getTaskId())
	        .orElseThrow(() -> new RuntimeException("Task not found"));

	    // Set managed instances
	    employeeTask.setEmployee(employee);
	    employeeTask.setTask(task);

	    return employeeTaskRepository.save(employeeTask);
	}
	
//	@Override
//    public RelieveReq createRelieve(RelieveReq relieveReq, String employeeId) throws Exception {
//        Employee employee = employeeRepository.findById(employeeId)
//            .orElseThrow(() -> new Exception("Employee not found"));
//
//        relieveReq.setEmployee(employee);
//        relieveReq.setStatus("Relieved");
//        return relieveReqRepository.save(relieveReq);
//    }

    @Override
    public List<RelieveReq> getAllRelievedEmployees() {
        return relieveReqRepository.findByStatus("approved");
    }

    @Override
    public List<RelieveReq> getPendingRelieveRequests() {
        return relieveReqRepository.findByStatus("Pending");
    }

    @Override
    public RelieveReq updateRelieveStatus(Long relieveId, String status) {
        RelieveReq relieveReq = relieveReqRepository.findById(relieveId)
            .orElseThrow(() -> new RuntimeException("Relieve Request not found with ID: " + relieveId));
        
        relieveReq.setStatus(status);
        return relieveReqRepository.save(relieveReq);  // Hibernate fires the update query here
    }

}
