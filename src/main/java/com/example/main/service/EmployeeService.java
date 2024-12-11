package com.example.main.service;

import java.io.UnsupportedEncodingException;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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

import jakarta.mail.MessagingException;

public interface EmployeeService {

	public Employee getEmployeeDetails(String employeeId) throws Exception;

	public Employee updateEmployeeDetails(String employeeId, Employee employee) throws Exception;

	public Employee resetPassword(String employeeId, String currentPassword, String newPassword) throws Exception;

	public List<Course> getCoursesByEmployeeId(String employeeId) throws Exception;

	public Course getCourseByCourseName(String courseName);

//	List<Task> assignTasksToTeam(List<Task> tasks, String teamName);

	public List<Task> getTasksByEmployeeId(String employeeId) throws Exception;

	public Task updateTaskStatus(String taskId, String status) throws Exception;

//	public Course updateCourseProgress(String courseName, int progress);

	public List<Task> getTotalTask();

	public String getMeetingLinkByTeamName(String teamName) throws Exception;

	public SubCourse getSubCourseBySubName(String subCourseName);

//	public void markSessionAsAttended(int classId);

	public Team getTeamByEmployeeIdd(String employeeId) throws Exception;

	public Sessions createSession(Sessions session);

	public long countSessions();

	public List<Sessions> getAllSessions();

//	public List<SessionsDTO> getSessionsByTeamName(String teamName);

//	public void recordJoinTime(Employee employee, Sessions session);

//	public void recordLeaveTime(Employee employee, Sessions session);

	public Employee findById(String employeeId);

//	public Sessions findByMeetingLink(String meetingLink);

//	public EmployeeMeetingRecord getMeetingRecord(String employeeId, String meetingLink);

	public Sessions updateSession(int id, Sessions updatedSession) throws Exception;

//	List<Sessions> createSessions(List<java.time.LocalDate> dates, Sessions sessionTemplate);

	public Map<String, Long> getTaskStatusCountByEmployeeId(String employeeId);

//	Calculate The percent of Subcourse
//	public double calculateCompletionPercentage(SubCourse subCourse);

//	public Attendance saveAttendance(Attendance attendance);

//	public Attendance saveAttendance(String employeeId);

	public List<AttendanceDTO> getAttendancesByEmployee(String employeeId);

	public Optional<Attendance> getAttendancesById(Long id);

//	void updateAttendanceStatus();

	List<Sessions> getSessionsByTeamName(String teamName);

//	public void updateProgress(Sessions session, Progress progress);

//	void calculateWorkingHours(Attendance attendance);

	public List<Attendance> getAttendanceByEmployeeId(String employeeId);

	public Attendance saveAttendance(String employeeId);

	public void updateAttendanceStatus();

	public Attendance updateCheckout(Long id, LocalTime checkOutTime);

	public Attendance getCheckStatus(String employeeId) throws Exception;

//	void markSessionAsAttended(int sessionId, String employeeId);

	long getTotalSessions(String employeeId);

	long getAttendedSessions(String employeeId);

	double calculateAttendancePercentage(String employeeId);

//	void markSessionAsAttended(int sessionId, String employeeId, boolean isTaskCompleted);

	long getCompletedTasks(String employeeId);

	void markSessionAsAttended(int sessionId, String employeeId);

	Task getTaskById(String taskId);

	List<Task> getTasksByTeamLead(String employeeId);

	List<Task> getAllTasks();

	List<Task> getAllCompletedTasks();

	long countCompletedTasksByEmployeeId(String employeeId);

	List<Task> getCompletedTasksByEmployeeId(String employeeId);

	List<Sessions> getSessionsBySubCourse(String teamName, String SubCourseName);

	Integer getSubCourseDuration(String subCourseName, String courseName);

	List<Task> assignTasksToTeam(List<Task> tasks, String teamName, String subCourseName);

//	boolean hasEmployeeAttendedSession(Employee employee, Sessions session);

//	public void uploadTaskFile(String taskId, MultipartFile file);
//
//	public Path getTaskFile(String taskId);
	
    String getTaskStatusByTaskId(String taskId);

	Task getTaskById(int taskId);

	Task assignTaskToTeamAndSubCourse(Task task, String teamName, String subCourseName);

	List<SubCourse> getSubCoursesByTeam(String teamName);
	
    int getTaskCountByEmployeeId(String employeeId);
    
    List<Leave> getSpecificLeaveTypes();
    
    List<Leave> getPaySlipRequests();
    
    
    public List<Leave> getLeavesRequests() ;

	public Leave updateLeaveRequest(long leaveId, String tlApproval, String hrApproval)throws Exception;
	
    RelieveReq createRelieveReq(String employeeId, RelieveReq relieveReq) throws UnsupportedEncodingException, MessagingException;
    
    public List<RelieveReq> getRelieveRequests();
    public List<RelieveReq> getRelievedRequests();
    
    public RelieveReq updateRelievingStatus(Long relieveId,String status) throws Exception;
    
    RelieveReq createRelieveEmployee(String employeeId, RelieveReq relieveReq) throws Exception;
    


}
