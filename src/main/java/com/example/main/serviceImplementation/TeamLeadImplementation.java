package com.example.main.serviceImplementation;

import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.main.dto.SessionsDTO;
import com.example.main.entity.AttendedSession;
import com.example.main.entity.Course;
import com.example.main.entity.CreateSessionsRequest;
import com.example.main.entity.Deployment;
import com.example.main.entity.Employee;
import com.example.main.entity.EmployeeTaskStatus;
import com.example.main.entity.Leave;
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
import com.example.main.repository.EmployeeTaskStatusRepository;
import com.example.main.repository.LeaveRepository;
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

	@SuppressWarnings("unused")
	private static final int MAX_IMAGE_SIZE = 1024 * 1024; // Example: 1 MB
//	String uploadDir = "C:\\Users\\91910\\Desktop\\LMS_PROJECT\\Photos";
	String uploadDir = "C:\\Users\\91910\\Desktop\\EMS_PROJECT\\photos";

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

		Set<Course> course = new HashSet<>();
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
			Set<Course> updatedCourses = new HashSet<>();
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

		List<Employee> employees = team.getEmployee();
		for (Employee employee : employees) {
			employee.setTeam(null);
			employeeRepository.save(employee);
		}

		Set<Course> courses = team.getCourse();
		for (Course course : courses) {
			team.getCourse().remove(course);
		}
		teamRepository.delete(team);
		return "Team deleted successfully";
	}

	@Override
	public Set<Course> getCourses(String employeeId) throws Exception {
		List<Team> byTeamLeadId = teamRepository.findByTeamLeadId(employeeId);
		Set<Course> courses = new HashSet<Course>();
		for (Team team : byTeamLeadId) {
			Set<Course> course = team.getCourse();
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

	public Set<Sessions> getSessionsByEmployeeId(String employeeId) {
		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new RuntimeException("Employee not found: " + employeeId));
		return employee.getSessions();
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
		// You can choose to filter or process the leaves here if needed
		return leaves;
	}

	@Override
	public Leave approveLeave(Long leaveId) {
		Optional<Leave> leave = leaveRepository.findById(leaveId);
		if (leave.isPresent()) {
			Leave existingLeave = leave.get();
			existingLeave.setStatus("APPROVED");
			return leaveRepository.save(existingLeave);
		}
		throw new RuntimeException("Leave not found with id: " + leaveId);
	}

	@Override
	public Leave rejectLeave(Long leaveId) {
		Optional<Leave> leave = leaveRepository.findById(leaveId);
		if (leave.isPresent()) {
			Leave existingLeave = leave.get();
			existingLeave.setStatus("REJECTED");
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

<<<<<<< HEAD

=======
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
>>>>>>> a214df6d8478bc95cc72bb2c57ddf74f7ec8da85

	@Override
	public double calculateAttendancePercentage(String employeeId) {
		long totalSessions = getTotalSessions(employeeId);
		long attendedSessions = getAttendedSessions(employeeId);
		long completedTasks = getCompletedTasks(employeeId);

		long totalCount = totalSessions + completedTasks;

		if (totalCount == 0) {
			return 0.0;
		}

		long attendedCount = attendedSessions + completedTasks; 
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
		// Fetch employee by ID and ensure they exist
		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new RuntimeException("Employee not found"));

		// Get the tasks associated with the employee
		List<Task> tasks = employee.getTeam().getTask();

		// Extract task statuses of the employee from the tasks
		List<EmployeeTaskStatus> taskStatuses = new ArrayList<>();

<<<<<<< HEAD


		return taskStatuses;
=======
//		for (Task task : tasks) {
//			// Filter the statuses for this specific employee
//			task.getEmployeeTaskStatus().stream().filter(status -> status.getTask().getEmployee().equals(employee))
//					.forEach(taskStatuses::add);
//		}

		return taskStatuses;
	}

//	@Override
//	public EmployeeTaskStatus updateTaskStatusForEmployee(String employeeId, String taskId, String newStatus) {
//		// Fetch the employee and task by their respective IDs
//		Employee employee = employeeRepository.findById(employeeId)
//				.orElseThrow(() -> new RuntimeException("Employee not found"));
//
//		Task task = taskRepository.findById(taskId).orElseThrow(() -> new RuntimeException("Task not found"));
//
//		// Find the EmployeeTaskStatus entry for this task and employee
//		EmployeeTaskStatus employeeTaskStatus = task.getEmployeeTaskStatus().stream()
//				.filter(status -> status.getTask().getEmployee().equals(employee)).findFirst()
//				.orElseThrow(() -> new RuntimeException("Task status for employee not found"));
//
//		// Update the status
//		employeeTaskStatus.setStatus(newStatus);
//
//		// Save and return the updated status
//		return taskStatusRepository.save(employeeTaskStatus);
//	}



	@Override
	public void updateDeploymentStatus(Long deploymentId, String status) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public EmployeeTaskStatus updateTaskStatus(Long id, String status) {
		// TODO Auto-generated method stub
		return null;
>>>>>>> a214df6d8478bc95cc72bb2c57ddf74f7ec8da85
	}



<<<<<<< HEAD


	@Override
	public void updateDeploymentStatus(Long deploymentId, String status) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public EmployeeTaskStatus updateTaskStatus(Long id, String status) {
		// TODO Auto-generated method stub
		return null;
	}



=======
>>>>>>> a214df6d8478bc95cc72bb2c57ddf74f7ec8da85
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


<<<<<<< HEAD
	
=======
	@Override
	public List<Task> getCompletedTasksByEmployeeId(String employeeId) {
		// TODO Auto-generated method stub
		
	}

>>>>>>> a214df6d8478bc95cc72bb2c57ddf74f7ec8da85
	@Override
	public EmployeeTaskStatus updateTaskStatusForEmployee(String employeeId, String taskId, String newStatus) {
		// TODO Auto-generated method stub
		return null;
	}


	@Override
	public EmployeeTaskStatus assignTaskToEmployee(EmployeeTaskStatus taskStatus) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Employee> getEmployeesByTeam(String teamName) {
		// TODO Auto-generated method stub
		return null;
	}

<<<<<<< HEAD
	@Override
	public List<Task> getCompletedTasksByEmployeeId(String employeeId) {
		// TODO Auto-generated method stub
		return null;
	}
=======
//	@Override
//	public EmployeeTaskStatus updateTaskStatusForEmployee(String employeeId, String taskId, String newStatus) {
//		// Fetch the employee and task by their respective IDs
//		Employee employee = employeeRepository.findById(employeeId)
//				.orElseThrow(() -> new RuntimeException("Employee not found"));
//
//		Task task = taskRepository.findById(taskId).orElseThrow(() -> new RuntimeException("Task not found"));
//
//		// Find the EmployeeTaskStatus entry for this task and employee
//		EmployeeTaskStatus employeeTaskStatus = task.getEmployeeTaskStatus().stream()
//				.filter(status -> status.getTask().getEmployee().equals(employee)).findFirst()
//				.orElseThrow(() -> new RuntimeException("Task status for employee not found"));
//
//		// Update the status
//		employeeTaskStatus.setStatus(newStatus);
//
//		// Save and return the updated status
//		return taskStatusRepository.save(employeeTaskStatus);
//	}
>>>>>>> a214df6d8478bc95cc72bb2c57ddf74f7ec8da85




}
