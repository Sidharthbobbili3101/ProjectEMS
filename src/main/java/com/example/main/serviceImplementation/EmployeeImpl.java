package com.example.main.serviceImplementation;

import java.io.UnsupportedEncodingException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.main.dto.AttendanceDTO;
import com.example.main.emailUtil.EmailUtil;
import com.example.main.entity.Attendance;
import com.example.main.entity.AttendedSession;
import com.example.main.entity.Course;
import com.example.main.entity.Employee;
import com.example.main.entity.EmployeeTask;
import com.example.main.entity.Leave;
import com.example.main.entity.RelieveReq;
import com.example.main.entity.Sessions;
import com.example.main.entity.SubCourse;
import com.example.main.entity.Task;
import com.example.main.entity.Team;
import com.example.main.repository.AttendanceRepository;
import com.example.main.repository.AttendedSessionRepository;
import com.example.main.repository.CourseRepository;
import com.example.main.repository.EmployeeRepository;
import com.example.main.repository.EmployeeTaskRepository;
import com.example.main.repository.LeaveRepository;
import com.example.main.repository.RelieveReqRepository;
import com.example.main.repository.SessionRepository;
import com.example.main.repository.SubCourseRepository;
import com.example.main.repository.TaskRepository;
import com.example.main.repository.TeamRepository;
import com.example.main.service.EmployeeService;

import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;

@Service
public class EmployeeImpl implements EmployeeService {

	@Autowired
	private EmployeeRepository employeeRepository;

	private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(12);

	@Autowired
	private CourseRepository courseRepository;

	@Autowired
	private TeamRepository teamRepository;

	@Autowired
	private TaskRepository taskRepository;

	@Autowired
	private SubCourseRepository subCourseRepository;

	@Autowired
	private SessionRepository sessionRepository;

	@Autowired
	private AttendanceRepository attendanceRepository;

	@Autowired
	private AttendedSessionRepository attendedSessionRepository;

	@Autowired
	private EmployeeTaskRepository employeeTaskRepository;
	
	@Autowired
	private LeaveRepository leaveRepository;
	@Autowired
	private RelieveReqRepository relieveReqRepository;
	@Autowired
	private EmailUtil emailUtil;

//	private final java.nio.file.Path tempLocation = Paths.get("E:\\LMS_Backup_Folder\\TaskFiles");
//	private final Path finalLocation = Paths.get("E:\\LMS_Backup_Folder\\TaskFiles");

	@Override
	public Employee getEmployeeDetails(String employeeId) throws Exception {

		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new Exception(" This Employee ID " + employeeId + " not found"));
		return employee;
	}

	@Override
	public Employee updateEmployeeDetails(String employeeId, Employee employee) throws Exception {

		Employee existingEmployee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new Exception("Employee ID " + employeeId + " not found"));

		existingEmployee.setFirstName(employee.getFirstName());
		existingEmployee.setLastName(employee.getLastName());
		existingEmployee.setAddress(employee.getAddress());
		existingEmployee.setEmployeeEmail(employee.getEmployeeEmail());
		existingEmployee.setPhoneNumber(employee.getPhoneNumber());
		existingEmployee.setState(employee.getState());
		return employeeRepository.save(existingEmployee);
	}

	@Override
	public Employee resetPassword(String employeeId, String currentPassword, String newPassword) throws Exception {
		// Retrieve the employee based on employeeId
		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new Exception("Employee Id not found"));
		// Check if the provided current password matches the stored encoded password
		if (passwordEncoder.matches(currentPassword, employee.getEmployeePassword())) {
			// If the password matches, encode the new password and save it
			employee.setEmployeePassword(passwordEncoder.encode(newPassword));
			employeeRepository.save(employee);
			return employee;
		} else {
			// If the current password does not match, throw an exception
			throw new Exception("Current password is incorrect");
		}
	}

	@Override
	public List<Course> getCoursesByEmployeeId(String employeeId) throws Exception {
		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new Exception("Employee ID not found"));
		return employee.getTeam().getCourse();
	}

	@Override
	public Course getCourseByCourseName(String courseName) {
		return courseRepository.findById(courseName).orElse(null);
	}

//	@Override
//	public List<Task> assignTasksToTeam(List<Task> tasks, String teamName) {
//
//		Team team = teamRepository.findById(teamName)
//				.orElseThrow(() -> new RuntimeException("Team not found with name: " + teamName));
//		tasks.forEach(task -> task.setTeam(team));
//		return taskRepository.saveAll(tasks);
//	}

	@Override
	public List<Task> getTasksByEmployeeId(String employeeId) throws Exception {
		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new Exception("Employee not found...!!!"));
		Team team = teamRepository.findById(employee.getTeam().getTeamName())
				.orElseThrow(() -> new Exception("No Team found...!!!"));
		return team.getTask();
	}

	@Override
	public List<Task> assignTasksToTeam(List<Task> tasks, String teamName, String subCourseName) {

		Team team = teamRepository.findById(teamName)
				.orElseThrow(() -> new RuntimeException("Team not found with name: " + teamName));
		tasks.forEach(task -> task.setTeam(team));
		return taskRepository.saveAll(tasks);
	}

	@Override
	public String getMeetingLinkByTeamName(String teamName) throws Exception {

		Team team = teamRepository.findById(teamName).orElseThrow(() -> new Exception("Team Name not found"));
		if (team != null) {
			return team.getMeetingLink();
		}
		return null;
	}

	@Override
	public SubCourse getSubCourseBySubName(String subCourseName) {
		return subCourseRepository.findById(subCourseName).orElse(null);
	}

//	@Override
//	public Team getTeamByEmployeeIdd(String employeeId) throws Exception {
//
//		Employee employee = employeeRepository.findById(employeeId)
//				.orElseThrow(() -> new Exception("Employee not found"));
//		return employee.getTeam();
//	}

	@Override
	public Team getTeamByEmployeeIdd(String employeeId) throws Exception {
		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new Exception("Employee not found"));
		// Initialize the team entity to avoid lazy loading issues
		Hibernate.initialize(employee.getTeam());
		return employee.getTeam();
	}

//	@Override
//	public Sessions createSession(Sessions session) {
//		// Assign session to all employees in the team
//		Team team = session.getTeam();
//		if (team != null && team.getEmployee() != null) {
//			session = sessionRepository.save(session);
//			for (Employee employee : team.getEmployee()) {
//				employee.getSessions().add(session);
//				employeeRepository.save(employee);
//			}
//
//		}
//		return sessionRepository.save(session);
//	}
	@Override
	public Sessions createSession(Sessions session) {
		Team team = session.getTeam();
		if (team != null) {
			session = sessionRepository.save(session);

			team.getSessions().add(session);

			teamRepository.save(team);
		}

		return session;
	}

	@Override
	public long countSessions() {
		return sessionRepository.count();
	}

	@Override
	public List<Sessions> getAllSessions() {
		return sessionRepository.findAll();
	}

	@Override
	public Employee findById(String employeeId) {
		return employeeRepository.findById(employeeId).orElse(null);
	}

	@Override
	public Sessions updateSession(int id, Sessions updatedSession) {
		return sessionRepository.findById(id).map(existingSession -> {
			existingSession.setClassDuration(updatedSession.getClassDuration());
			existingSession.setClassDate(updatedSession.getClassDate());
//			existingSession.setClassStatus(updatedSession.getClassStatus());
			existingSession.setStartTime(updatedSession.getStartTime());
			existingSession.setEndTime(updatedSession.getEndTime());
//			existingSession.setSessionNumber(updatedSession.getSessionNumber());
//			existingSession.setMeetingLink(updatedSession.getMeetingLink());

			// Update SubCourse if present
			if (updatedSession.getSubCourse() != null) {
				existingSession.setSubCourse(
						subCourseRepository.findById(updatedSession.getSubCourse().getSubCourseName()).orElse(null));
			}

			// Update Team if present
			if (updatedSession.getTeam() != null) {
				existingSession.setTeam(teamRepository.findById(updatedSession.getTeam().getTeamName()).orElse(null));
			}

			return sessionRepository.save(existingSession);
		}).orElse(null);
	}

	@Override
	public List<Task> getTotalTask() {

		List<Task> list = taskRepository.findAll();

		return list;
	}

//	public Map<String, Long> getTaskStatusCountByEmployeeId1(String employeeId) {
//		Map<String, Long> taskStatusCount = new HashMap<>();
//		Employee employee = employeeRepository.findByEmployeeId(employeeId);
//
//		if (employee != null && employee.getTeam() != null) {
//			String teamName = employee.getTeam().getTeamName();
//
//			List<Task> allTasks = taskRepository.findByTeam_TeamName(teamName);
//			long completedTasks = allTasks.stream().filter(task -> "completed".equalsIgnoreCase(task.getStatus()))
//					.count();
//			long incompleteTasks = allTasks.stream().filter(task -> !"completed".equalsIgnoreCase(task.getStatus()))
//					.count();
//
//			taskStatusCount.put("completed", completedTasks);
//			taskStatusCount.put("incomplete", incompleteTasks);
//		}
//
//		return taskStatusCount;
//	}

//	public double calculateCompletionPercentage(SubCourse subCourse) {
//		int totalSessions = sessionRepository.countBySubCourse(subCourse);
//		int completedSessions = sessionRepository.countCompletedBySubCourse(subCourse);
//
//		if (totalSessions == 0) {
//			return 0;
//		}
//
//		return (double) completedSessions / totalSessions * 100;
//	}

//	@Override
//	public Attendance saveAttendance(Attendance attendance) {
//		attendance.setCheckIn(LocalTime.now());
//		attendance.setCheckOut(LocalTime.now().plusHours(8));
//		return attendanceRepository.save(attendance);
//	}

	public List<AttendanceDTO> getAttendancesByEmployee(String employeeId) {
		List<Attendance> attendances = attendanceRepository.findByEmployee_EmployeeId(employeeId);
		return attendances.stream().map(attendance -> {
			AttendanceDTO dto = new AttendanceDTO();
			dto.setId(attendance.getId());
			dto.setEmployeeId(attendance.getEmployee().getEmployeeId());
			dto.setDate(attendance.getDate());
			dto.setCheckIn(attendance.getCheckIn());
			dto.setCheckOut(attendance.getCheckOut());
			return dto;
		}).collect(Collectors.toList());
	}

	@Override
	public Optional<Attendance> getAttendancesById(Long id) {
		Optional<Attendance> id2 = attendanceRepository.findById(id);
		return id2;

	}

//	@Override
//	public List<Sessions> getSessionsByTeamName(String teamName) {
//		Team team = teamRepository.findById(teamName)
//				.orElseThrow(() -> new RuntimeException("Team not found: " + teamName));
//
//		return sessionRepository.findByTeam(team); // You may need to implement this method in your repository.
//	}

	@Override
	public List<Sessions> getSessionsByTeamName(String teamName) {
		// Fetch the team by teamName
		Team team = teamRepository.findById(teamName)
				.orElseThrow(() -> new RuntimeException("Team not found: " + teamName));

		List<Sessions> sessions = sessionRepository.findByTeam(team);
		LocalDateTime now = LocalDateTime.now();

		for (Sessions session : sessions) {
			LocalDateTime sessionStart = LocalDateTime.of(session.getClassDate(), session.getStartTime());
			LocalDateTime sessionEnd = LocalDateTime.of(session.getClassDate(), session.getEndTime());

			session.setActive(now.isAfter(sessionStart) && now.isBefore(sessionEnd));
		}

		return sessions;
	}

	private void calculateWorkingHours(Attendance attendance) {
		if (attendance.getCheckIn() != null && attendance.getCheckOut() != null) {
			Duration duration = Duration.between(attendance.getCheckIn(), attendance.getCheckOut());
			attendance.setWorkingHours(duration.toHours());
		} else {
			attendance.setWorkingHours(0L);
		}
	}

	@Override
	public List<Attendance> getAttendanceByEmployeeId(String employeeId) {
		return attendanceRepository.findByEmployee_EmployeeId(employeeId);

	}

	@Override
	public Attendance saveAttendance(String employeeId) {
		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new RuntimeException("Employee not found with id: " + employeeId));

		Attendance attendance = new Attendance();
		attendance.setEmployee(employee);
		attendance.setDate(LocalDate.now());
		attendance.setCheckIn(LocalTime.now());
		attendance.setAttendanceStatus("Checked In");
		attendance.setCheckStatus(true);

		return attendanceRepository.save(attendance);
	}

	@Override
	public void updateAttendanceStatus() {
		List<Attendance> attendances = attendanceRepository.findAll();
		LocalDate today = LocalDate.now();

		for (Attendance attendance : attendances) {
			if (attendance.getDate().equals(today) && attendance.getCheckOut() == null) {
				attendance.setCheckOut(LocalTime.now());
				calculateWorkingHours(attendance);

				long duration = attendance.getWorkingHours();

				if (duration >= 6) {
					attendance.setAttendanceStatus("Present");
				} else if (duration >= 4) {
					attendance.setAttendanceStatus("Half Leave");
				} else if (duration < 4) {
					attendance.setAttendanceStatus("Leave");
				}

				attendanceRepository.save(attendance);
			}
		}
	}

	@Override
	public Attendance getCheckStatus(String employeeId) throws Exception {
		// Find the employee by their ID
		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new Exception("Employee not found with id: " + employeeId));

		// Fetch the latest checked-in attendance record by sorting check-in times in
		// descending order
		Optional<Attendance> latestAttendance = attendanceRepository
				.findTopByEmployeeAndCheckStatusOrderByCheckInDesc(employee, true);

		// Return the attendance record if found, or throw an exception
		return latestAttendance
				.orElseThrow(() -> new Exception("No check-in record found for employee with id: " + employeeId));
	}

	@Override
	public Attendance updateCheckout(Long id, LocalTime checkOutTime) {
		Attendance attendance = attendanceRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Attendance not found with id: " + id));
		attendance.setCheckStatus(false);
		attendance.setCheckOut(checkOutTime);
		calculateWorkingHours(attendance);

		long duration = attendance.getWorkingHours();

		if (duration >= 6) {
			attendance.setAttendanceStatus("Present");
		} else if (duration >= 4) {
			attendance.setAttendanceStatus("Half Leave");
		} else if (duration < 4) {
			attendance.setAttendanceStatus("Leave");
		}

		return attendanceRepository.save(attendance);
	}

	@Override
	public Task getTaskById(int taskId) {
		return taskRepository.findById(taskId).orElseThrow(() -> new RuntimeException("Task not found"));
	}

	@Override
	public List<Task> getTasksByTeamLead(String teamLeadId) {
		// Step 1: Fetch all teams by teamLeadId
		List<Team> teams = teamRepository.findByTeamLeadId(teamLeadId);

		// Step 2: Get all employees from those teams
		List<String> employeeIds = teams.stream().flatMap(team -> team.getEmployee().stream())
				.map(Employee::getEmployeeId).collect(Collectors.toList());

		// Step 3: Fetch tasks for all employees in those teams
		List<Task> tasks = new ArrayList<>();
		for (String employeeId : employeeIds) {
			List<Task> employeeTasks = taskRepository.findAllByTeam_Employee_EmployeeId(employeeId);
			tasks.addAll(employeeTasks);
		}
		return tasks;
	}

	@Override
	public List<Task> getAllTasks() {
		return taskRepository.findAll();
	}

//	@Override
//	public void uploadTaskFile(String taskId, MultipartFile file) {
//		try {
//			if (file.isEmpty()) {
//				throw new RuntimeException("Failed to store empty file.");
//			}
//
//			// Create the temporary directory if it doesn't exist
//			if (!Files.exists(tempLocation)) {
//				Files.createDirectories(tempLocation);
//			}
//
//			// Store the file in the temporary directory
//			Path tempFile = tempLocation.resolve(Paths.get(file.getOriginalFilename())).normalize().toAbsolutePath();
//
//			Files.copy(file.getInputStream(), tempFile);
//
//			// Create the final directory if it doesn't exist
//			if (!Files.exists(finalLocation)) {
//				Files.createDirectories(finalLocation);
//			}
//
//			// Move the file to the final directory
//			Path finalFile = finalLocation.resolve(Paths.get(file.getOriginalFilename())).normalize().toAbsolutePath();
//
//			Files.move(tempFile, finalFile);
//
//			// Update the task entity with the file name
//			Task task = taskRepository.findById(taskId).orElseThrow(() -> new RuntimeException("Task not found"));
//			task.setFileName(file.getOriginalFilename());
//			taskRepository.save(task);
//
//		} catch (IOException e) {
//			throw new RuntimeException("Failed to store file.", e);
//		}
//	}
//
//	@Override
//	public Path getTaskFile(String taskId) {
//		Optional<Task> optionalTask = taskRepository.findById(taskId);
//		if (optionalTask.isPresent()) {
//			Task task = optionalTask.get();
//			Path filePath = this.finalLocation.resolve(task.getFileName()).normalize();
//			if (Files.exists(filePath)) {
//				return filePath;
//			} else {
//				throw new RuntimeException("File not found");
//			}
//		} else {
//			throw new RuntimeException("Task not found");
//		}
//	}

//	@Override
//	public List<Task> getAllCompletedTasks() {
//		return taskRepository.findAllByStatus("Completed");
//	}

//	@Override
//	public Task updateTaskStatus(String taskId, String status) throws Exception {
//
//		Task task = taskRepository.findById(taskId).orElseThrow(() -> new Exception("Task Id not found..!!"));
//
//		if (status.equals("Completed") || status.equals("InComplete")) {
//			task.setStatus(status);
//			return taskRepository.save(task);
//		} else {
//			throw new Exception("Only Completed and InComplete allowded");
//		}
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
	public long getTotalSessions(String employeeId) {
		return sessionRepository.countByTeam_Employee_EmployeeId(employeeId);
	}

	@Override
	public long getAttendedSessions(String employeeId) {
		return attendedSessionRepository.countByEmployeeEmployeeIdAndStatus(employeeId, "Attended");
	}

//	@Override
//	public List<Task> getCompletedTasksByEmployeeId(String employeeId) {
//		return taskRepository.findByEmployeeIdAndStatus(employeeId, "Completed");
//	}
//
//	@Override
//	public long countCompletedTasksByEmployeeId(String employeeId) {
//		return taskRepository.countByEmployeeIdAndStatus(employeeId, "Completed");
//	}

//	Progress bar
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

//	@Override
//	public long getCompletedTasks(String employeeId) {
//		return taskRepository.countByEmployeeIdAndStatus(employeeId, "Completed");
//	}

	@Override
	public List<Sessions> getSessionsBySubCourse(String teamName, String SubCourseName) {
		List<Sessions> sessions = sessionRepository.findByTeamNameAndSubCourseName(teamName, SubCourseName);
		return sessions;
	}

	@Override
	public Integer getSubCourseDuration(String subCourseName, String courseName) {
		return subCourseRepository.findDurationBySubCourseNameAndCourseName(subCourseName, courseName);
	}

	@Override
	public int getTaskCountByEmployeeId(String employeeId) {
		// Fetch the employee by ID
		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new RuntimeException("Employee not found with ID: " + employeeId));

		// Return the count of tasks assigned to the employee
		return employee.getTasks().size();
	}

//	@Override
//	public int getTaskCountByEmployeeId(String employeeId) {
//	    Employee employee = employeeRepository.findById(employeeId)
//	            .orElseThrow(() -> new RuntimeException("Employee not found with ID: " + employeeId));
//
//	    int taskCount = employee.getTasks() != null ? employee.getTasks().size() : 0;
//
//	    System.out.println("Tasks for employee " + employeeId + ": " + taskCount); // Debug log
//
//	    return taskCount;
//	}

	@Override
	public Task updateTaskStatus(String taskId, String status) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Map<String, Long> getTaskStatusCountByEmployeeId(String employeeId) {
		// TODO Auto-generated method stub
		return null;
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
	public Task getTaskById(String taskId) {
		// TODO Auto-generated method stub
		return null;
	}

	
	
	@Override
	public String getTaskStatusByTaskId(String taskId) {
		// TODO Auto-generated method stub
		return null;
	}

//	@Override
//	public boolean hasEmployeeAttendedSession(Employee employee, Sessions session) {
//	    Optional<AttendedSession> attendedSession = attendedSessionRepository.findByEmployeeAndSession(employee, session);
//	    return attendedSession.isPresent() && attendedSession.get().isAttended();
//	}

//	  @Override
//	    public String getTaskStatusByTaskId(String taskId) {
//	        Task task = taskRepository.findByTaskId(taskId);
//	        return task != null ? task.getStatus() : null;
//	    }

//	  @Override
//	    public String getTaskStatusByTaskId(String taskId) {
//	        Task task = taskRepository.findByTaskId(taskId);
//	        return task != null ? task.getStatus() : null;
//	    }

	@Override
	public Task assignTaskToTeamAndSubCourse(Task task, String teamName, String subCourseName) {
		// Find the team and sub-course
		Team team = teamRepository.findById(teamName).orElseThrow(() -> new RuntimeException("Team not found"));
		SubCourse subCourse = subCourseRepository.findById(subCourseName)
				.orElseThrow(() -> new RuntimeException("SubCourse not found"));

		// Set team and sub-course in the task
		task.setTeam(team);
		task.setSubCourse(subCourse);

		// Save the task first
		Task savedTask = taskRepository.save(task);

		// Create a new EmployeeTask with status "pending"
		EmployeeTask employeeTask = new EmployeeTask();
//	    employeeTask.setTask(savedTask);
		employeeTask.setTaskStatus("pending");

		// Assuming that you're associating this with the task's assigned employee(s)
		Employee employee = savedTask.getEmployee(); // Or however you're determining the employee
		if (employee != null) {
			employeeTask.setEmployee(employee);
		}

		// Save the employee task
		employeeTaskRepository.save(employeeTask);

		// Set the employee task in the task and save the task again if needed
		savedTask.setEmployeeTask(employeeTask);

		return taskRepository.save(savedTask);
	}

	@Override
	public List<SubCourse> getSubCoursesByTeam(String teamName) {
		Team team = teamRepository.findById(teamName).orElseThrow(() -> new RuntimeException("Team not found"));

		List<Course> courses = team.getCourse().stream().collect(Collectors.toList());

		// Extract all SubCourses from the courses related to the team
		return courses.stream().flatMap(course -> course.getSubCourses().stream()).collect(Collectors.toList());
	}
	
	@Override
	public List<Leave> getSpecificLeaveTypes() {
		return leaveRepository.findSpecificLeaveTypes();
	}
	
//	@Override
//    public List<Leave> getPaySlipRequests() {
//        return leaveRepository.findByLeaveType("PaySlip Request");
//    }
	@Override
	public List<Leave> getPaySlipRequests() {
	    return leaveRepository.findByLeaveTypeAndStatus("PaySlip Request", "Pending");
	}
//	@Override
//	public List<Leave> getLeavesRequests() {
//	    return leaveRepository.findSpecificLeavesTypes();
//	}
//	@Override
//	public List<Leave> getLeavesRequests() {
//	    return leaveRepository.findByLeaveTypeNot("PaySlip Request");
//	}
	
	@Override
	public List<Leave> getLeavesRequests() {
	    return leaveRepository.findByLeaveTypeNotAndStatus("PaySlip Request", "Pending");
	}




	

	@Override
	public Leave updateLeaveRequest(long leaveId, String tlApproval, String hrApproval) throws Exception{
		Leave leave= leaveRepository.findById(leaveId).orElseThrow(() -> new RuntimeException("LeaveId not found"));
		leave.setHrApproval(hrApproval);
		leave.setTlApproval(tlApproval);
		LocalDate startDate=leave.getStartDate();
		LocalDate endDate=leave.getEndDate();
		
		Employee employee = leave.getEmployee();
	    String employeeId = employee.getEmployeeId();
	    String employeeEmail = employee.getEmployeeEmail();
	    String employeeName=employee.getFirstName()+employee.getLastName();
	    
//	    String employeeEmail = employee != null ? employee.getEmployeeEmail() : null;
	    
		if ("Approved".equals(leave.getHrApproval()) && "Approved".equals(leave.getTlApproval())) {
	        leave.setStatus("Approved");
	        emailUtil.sendLeaveRequestAcceptedEmail(employeeName,employeeId, employeeEmail,startDate,endDate);
	    }
		else if ("Rejected".equals(leave.getHrApproval()) && "Rejected".equals(leave.getTlApproval())) {
	        leave.setStatus("Rejected");
	        emailUtil.sendLeaveRequestRejectedEmail(employeeName,employeeId, employeeEmail,startDate,endDate);
	    }else {
	        leave.setStatus("Pending");
	    }
		return leaveRepository.save(leave);
	}
	@Override
		  public List<RelieveReq> getRelievedRequests() {
		        // Define the statuses you want to filter
		        List<String> statuses = List.of("Approved", "Generated");
		        
		        // Fetch the records with the desired statuses
		        return relieveReqRepository.findByStatusIn(statuses);
		    }
	@Override
    public List<RelieveReq> getRelieveRequests() {
        return relieveReqRepository.findByStatus("Pending");
    }

	

	@Transactional
    @Override
    public RelieveReq createRelieveReq(String employeeId, RelieveReq relieveReq) throws UnsupportedEncodingException, MessagingException {
        // Fetch Employee based on employeeId
        Optional<Employee> employeeOptional = employeeRepository.findById(employeeId);
        if (employeeOptional.isPresent()) {
            Employee employee = employeeOptional.get();
            relieveReq.setEmployee(employee);

            // Save the RelieveReq entity
            RelieveReq savedRelieveReq = relieveReqRepository.save(relieveReq);

            // Send the email notification to both employee and HR
            emailUtil.sendRelieveRequestEmails(
                employeeId,
                employee.getEmployeeEmail(),
                relieveReq.getReason(),
                relieveReq.getResignDate(),
                relieveReq.getRelieveDate()
            );

            return savedRelieveReq;
        } else {
            throw new RuntimeException("Employee with ID " + employeeId + " not found");
        }
    }

	@Override
	public RelieveReq updateRelievingStatus(Long relieveId, String status)throws Exception {
		RelieveReq relieveReq=relieveReqRepository.findById(relieveId).orElseThrow(() -> new Exception("RelieveId not found"));
		relieveReq.setStatus(status);
    relieveReq.setStatus(status);
    Employee employee = relieveReq.getEmployee();
    String employeeId = employee.getEmployeeId();
    String employeeEmail = employee.getEmployeeEmail();
    String employeeName = employee.getFirstName() + " " + employee.getLastName();
    if ("Approved".equals(status)) {
        emailUtil.sendReleaveRequestAcceptedEmail(employeeName, employeeId, employeeEmail);
        employee.setState("Inactive");
    }
    if ("Rejected".equals(status)) {
        emailUtil.sendReleaveRequestRejectedEmail(employeeName, employeeId, employeeEmail);
    }
    return relieveReqRepository.save(relieveReq);
}


	@Override
	public RelieveReq createRelieveEmployee(String employeeId, RelieveReq relieveReq) throws Exception {
	    // Fetch the employee by employeeId from the database
//	    Optional<Employee> optionalEmployee = employeeRepository.findByEmployeeId1(employeeId);
		Employee employee = employeeRepository.findByEmployeeId(employeeId);
		if (employee == null) {
	        throw new Exception("Employee with ID " + employeeId + " not found");
	    }

	    // Set the fetched employee to the relieve request
	    relieveReq.setEmployee(employee);
	    relieveReq.setStatus("Generated");
	    employee.setState("Inactive");
	    employeeRepository.save(employee);
	    String employeeEmail = employee.getEmployeeEmail();
	    String employeeName = employee.getFirstName() + " " + employee.getLastName();
	    if ("Generated".equals(relieveReq.getStatus())) {
	        emailUtil.sendReleaveEmployeeEmail(employeeName, employeeId, employeeEmail,relieveReq.getReason(),relieveReq.getResignDate(),relieveReq.getRelieveDate());
	    }
	    // Validate and set default values
//	    if (relieveReq.getRelieveDate() == null) {
//	        throw new Exception("Relieve date cannot be null");
//	    }
//
//	    if (relieveReq.getReason() == null || relieveReq.getReason().trim().isEmpty()) {
//	        throw new Exception("Reason for relieving is required");
//	    }
//
//	    // Save the relieve request to the database
	    return relieveReqRepository.save(relieveReq);
	}
//	    if (optionalEmployee.isEmpty()) {
//	        throw new Exception("Employee with ID " + employeeId + " not found");
//	    }
//
//	    // Set the fetched employee to the relieve request
//	    Employee employee = optionalEmployee.get();
//	    relieveReq.setEmployee(employee);
//
//	    // Validate and set default values
//	    if (relieveReq.getRelieveDate() == null) {
//	        throw new Exception("Relieve date cannot be null");
//	    }
//
//	    if (relieveReq.getReason() == null || relieveReq.getReason().trim().isEmpty()) {
//	        throw new Exception("Reason for relieving is required");
//	    }
//
//	    // Save the relieve request to the database
//	    return relieveReqRepository.save(relieveReq);
//	}

	
//	  @Override
//	    public String getTaskStatusByTaskId(String taskId) {
//	        Task task = taskRepository.findByTaskId(taskId);
//	        return task != null ? task.getStatus() : null;
//	    }
	
	
	 @Override
	    public List<Leave> getLeavesByTeamLeadId(String teamLeadId) {
	        return leaveRepository.findLeavesByTeamLeadId(teamLeadId);
	    }

}