package com.example.main.service;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.List;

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
import com.example.main.exception.InvalidPassword;

import jakarta.mail.MessagingException;

public interface AdminService {

	String initRoleAndAdmin();

	public Employee addEmployee(Employee employee, String roleName) throws Exception;

	public Employee getAdmin(String employeeId) throws InvalidAdminId;

	public Employee updateAdmin(String employeeId, Employee employee) throws InvalidAdminId;

//	public Employee resetPassword(String employeeId,String currentPassword,String  newPassword) throws InvalidAdminId, InvalidPassword;
	public List<Employee> getAllEmployee();

	public List<Employee> getEmployeesNotAdmin();

	public List<Employee> getEmployeesByRole(String roleName);

	public Course addCourse(Course course);

	public List<Course> getAllCourseDetails();

	public Course getCourseById(String CourseId) throws InvalidIdException;

	public int getEmployeesNoByRole(String roleName);

	public int getTotalCourses();

	// public String updateEmployeeStatus(String employeeId, String status) throws
	// InvalidIdException, InvalidAdminId;

	public List<Team> getAllTeams();

	public int getTotalTeams();

	// public List<Employee> getEmployeesNotAdminAfterStatus();

	// public List<Employee> getEmployeesByRoleAfterStatus(String roleName);

	public byte[] getProfilePicture(String employeeId) throws IOException;

	public void updatePhoto(String employeeId, MultipartFile photo) throws Exception;

	public void uploadPhoto(String employeeId, MultipartFile file) throws Exception;

	public Boolean checkEmail(String email);

	public Boolean checkWebMail(String webMail);

	public Boolean checkPhoneNumber(long phoneNumber);

	List<String> getAllEmployeeEmails();

	List<String> getAllWebMails();

	List<Long> getAllPhoneNumbers();

	Boolean checkEmailToUpdate(String employeeId, String email);

	Boolean checkPhoneNumberToUpdate(String employeeId, long phoneNumber);

	public SupportRequest createSupportRequest(SupportRequest request) throws Exception;

	public SupportRequest updateSupportRequest(int ticketId, SupportRequest request) throws InvalidIdException;

	public SupportRequest getSupportRequestById(int ticketId) throws InvalidIdException;

	public List<SupportRequest> getAllSupportRequest();

	public SupportRequest sendRequestReply(int ticketId, String employeeId, String replyMsg) throws InvalidIdException, UnsupportedEncodingException, MessagingException;

	public Event createEvent(Event event) throws Exception;

	public Event updateEvent(int eventId, Event event) throws InvalidIdException;

	public Event getEventById(int eventId) throws InvalidIdException;

	public List<Event> getAllEvents();

	SupportRequest updateStatusSupportRequest(int ticketId) throws InvalidIdException;

	Employee addAdmin(String roleName, Employee admin);

	public void scheduleInterview(String teamName, String employeeId, String interviewTimeStr) throws Exception;
	
//	List<lms_clients> getAllClient();
	
	 List<ClientHistoryDto> getAllClientHistory();
	 
	 public Team updateTeams(String teamName, Team updatedTeam) throws Exception;
	 
	 
	 List<TeamScreeningDto> getTeamScreeningDetails();
	 
	 EmployeeDto getEmployeeByName(String firstName, String lastName);
	 
	 List<EmployeeDto> getLatestEmployeePerformances(String employeeId);
}
