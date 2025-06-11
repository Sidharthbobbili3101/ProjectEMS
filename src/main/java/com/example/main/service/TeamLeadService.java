package com.example.main.service;
 
import java.io.IOException;
import java.util.List;
import java.util.Set;

import org.springframework.web.multipart.MultipartFile;

import com.example.main.dto.ClientHistoryDto;
import com.example.main.dto.SessionsDTO;
import com.example.main.dto.TeamScreeningDto;
import com.example.main.entity.Course;
import com.example.main.entity.CreateSessionsRequest;
import com.example.main.entity.Deployment;
import com.example.main.entity.Employee;
import com.example.main.entity.EmployeeTask;
import com.example.main.entity.EmployeeTaskStatus;
import com.example.main.entity.Leave;
import com.example.main.entity.RelieveReq;
import com.example.main.entity.Sessions;
import com.example.main.entity.SubCourse;
import com.example.main.entity.Task;
import com.example.main.entity.Team;
 
public interface TeamLeadService {
 
	public Employee getTeamLead(String employeeId) throws Exception;
 
	public List<Employee> getAllEmployees();
 
	public Team addTeamToEmployee(Team team, String employeeId) throws Exception;
 
	public Course addCourse(Course course, List<SubCourse> subCourse) throws Exception;
 
	public List<Team> getAllTeams(String employeeId) throws Exception;
 
	public Set<Course> getCourses(String employeeId) throws Exception;
 
	public List<Course> getAllCourses() throws Exception;
 
	public Team getTeamByName(String teamName) throws Exception;
 
	public String deleteEmployeeFromTeam(String employeeId) throws Exception;
 
	public Team updateTeam(String teamName, Team updatedTeam) throws Exception;
 
	public String deleteTeam(String teamName) throws Exception;
 
	public void uploadPhoto(String employeeId, MultipartFile file) throws IOException, Exception;
 
	byte[] getProfilePicture(String employeeId) throws IOException;
 
	public void updatePhoto(String employeeId, MultipartFile photo) throws IOException, Exception;
 
	public long getTotalTeamsByTeamLead(String employeeId);
 
	public List<Task> getTasksByTeamlead(String teamName) throws Exception;
 
//	public List<Sessions> createSessions(String teamName, String subCourseName, int numberOfSessions,
//			List<LocalDate> dates, SessionsDTO sessionDTO);
 
//    List<Sessions> createSessions(String teamName, String subCourseName, CreateSessionsRequest request);
 
	// Method to update a single session
	public Sessions updateSession(int classId, SessionsDTO sessionsDTO);
 
	// Method to get a session by its ID
	Sessions getSessionById(int classId);
 
	public List<Sessions> getSessionsByEmployeeId(String employeeId);
 
	// Method to delete a session by its ID
	void deleteSession(int classId);
 
//    public Attendance createAttendance(int classId,String employeeId, LocalDateTime startTime, LocalDateTime endTime) throws Exception;
//    
//    public Set<Attendance> getAttendance(String employeeId) throws Exception;
//    
//    public void updateEmployeeAttendanceStatus(String employeeId);
 
//	public List<Team> getTeamsByTeamLead(String employeeId);
 
//	public long getTotalCoursesByTeamLead(String employeeId) throws Exception;
	public List<Sessions> createListOfSessions(String teamName, String subCourseName, CreateSessionsRequest request)
			throws Exception;
 
	public int getEmployeeCount(String employeeId) throws Exception;
 
	public Leave createLeave(Leave leave, String employeeId);
 
	public Leave getLeave(Long leaveId);
 
	public List<Leave> getAllLeaves();
 
	public Leave updateLeaveStatus(Long leaveId, String status);
 
	public Leave approveLeave(Long leaveId);
 
	public Leave rejectLeave(Long leaveId);
	public List<Task> getAllTask();
	long getCompletedTasks(String employeeId);
 
	void markSessionAsAttended(int sessionId, String employeeId);
 
	List<Task> getTasksByTeamLead(String employeeId);
 
	List<Task> getAllTasks();
 
	List<Task> getAllCompletedTasks();
 
	long countCompletedTasksByEmployeeId(String employeeId);
 
	List<Task> getCompletedTasksByEmployeeId(String employeeId);
 
	double calculateAttendancePercentage(String employeeId);
 
	long getTotalSessions(String employeeId);
 
	long getAttendedSessions(String employeeId);
 
	Deployment addDeploymentStatus(String employeeId, String deploymentStatus) throws Exception;
 
	Deployment getDeploymentStatusById(Long deploymentId) throws Exception;
 
	List<Deployment> getAllDeploymentStatuses();
 
	void updateDeploymentStatus(Long deploymentId, String status);
 
	List<Deployment> getDeploymentsByTeamLead(String teamLeadId);
 
	List<Employee> getAllEmployeesByTeamLead(String teamLeadId) throws Exception;
 
	List<EmployeeTaskStatus> getTaskStatusByEmployee(String employeeId);
 
	EmployeeTaskStatus updateTaskStatus(Long id, String status);
 
//	List<EmployeeTaskStatus> getTaskStatusByTaskId(String taskId);
 
	EmployeeTaskStatus assignTaskToEmployee(EmployeeTaskStatus taskStatus);
 
	List<Employee> getEmployeesByTeam(String teamName);
 
	EmployeeTaskStatus updateTaskStatusForEmployee(String employeeId, String taskId, String newStatus);
 
	public RelieveReq createRelieve(RelieveReq relieveReq, String employeeId) throws Exception;
	 List<TeamScreeningDto> getTeamScreeningDetails(String employeeId);
	 List<ClientHistoryDto> getClientHistoryByTeamLeadId(String employeeId);
 
	 public List<Course> getAllCourseLists();
	 public Course getSubCourseByCourseName(String courseName);
	 List<SubCourse> getAllSubCourses();
	 List<SubCourse> addSubCourses(String courseName, List<SubCourse> subCourses);
	 
	 EmployeeTask assignTask(EmployeeTask employeeTask);
		
//	  RelieveReq createrelieve(RelieveReq relieveReq, String employeeId) throws Exception;
	    List<RelieveReq> getAllRelievedEmployees();

	    List<RelieveReq> getPendingRelieveRequests();
	    RelieveReq updateRelieveStatus(Long relieveId, String status);
}