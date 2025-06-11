package com.example.main.service;

import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.util.List;
import java.util.Optional;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import com.example.main.dto.EmployeeInterviewDetailsDto;
import com.example.main.dto.EmployeeTeamDto;
import com.example.main.dto.TaskDto;
import com.example.main.entity.Applicant;
import com.example.main.entity.Bdm_TappedClient;
import com.example.main.entity.Employee;
import com.example.main.entity.Leave;
import com.example.main.entity.Rms_Interview;

import io.jsonwebtoken.io.IOException;
import jakarta.mail.MessagingException;

public interface RmsService {

	public Rms_Interview getInterviewById(int interviewId);

//	public List<Rms_Interview> getInterviewsByEmployeeId(String employeeId);

	public List<Rms_Interview> getAllInterviews();

//	Rms_Interview scheduleInterview(Rms_Interview interview, String employeeId, String teamLeadId);

	List<Employee> getEmployees();

	List<Employee> getTeamLeads();

	Rms_Interview scheduleInterview(Rms_Interview interview, String teamLeadId);

	Optional<Rms_Interview> getInterviewById(Integer interviewId);

	List<EmployeeInterviewDetailsDto> getAllEmployeeInterviewDetails();

//	Rms_Interview updateInterviewStatus(int interviewId, String status) throws Exception;

	void saveDocuments(MultipartFile panCard, MultipartFile aadharCard, List<MultipartFile> certificates)
			throws IOException, java.io.IOException;

	void saveDocuments(String employeeName, MultipartFile panCard, MultipartFile aadharCard,
			List<MultipartFile> certificates) throws IOException, java.io.IOException;

	Rms_Interview getDocumentsByEmployeeName(String employeeName);

	Rms_Interview getDocumentsByInterviewId(int interviewId);

	ResponseEntity<Resource> getFile(String filePath) throws MalformedURLException, java.io.IOException;

	// List<Employee> getAllEmployees();
//	List<Applicant> getAllApplicantDetails();
	List<Applicant> getAllApplicantDetails();

	List<Applicant> getApplicantLetter();

	public Applicant updateReconfirmationStatus(Long id, String status, String uncheckedList) throws Exception;

	public Applicant updateGenerateOfferLetterStatus(Long id, String status) throws Exception;

	public Rms_Interview updateInterviewEmployee(int interviewId, String employeeEmail, String jobRole,
			String interviewPackage) throws Exception;

	List<Employee> getAllRMSEmployees();

	void generateAndSendPayslip(String employeeId, String month) throws Exception;

	public Leave rejectPayslip(String employeeId, String status, String replyMsg, long leaveId)
			throws MessagingException, UnsupportedEncodingException, Exception;

	public Leave rmsGeneratePayslip(Leave leave, String EmployeeId) throws Exception;

//	public Leave rmsGeneratePayslipMail(String employeeId,Leave leave) throws Exception;

	// Rms_Interview updateEmployeePackage(int interviewId, String employeePackage);

	public Bdm_TappedClient addclient(String clientname);

	public Bdm_TappedClient updateclient(String clientname, Bdm_TappedClient bdm_tappedclient) throws Exception;

	public Bdm_TappedClient getclient(String clinetname) throws Exception;

	List<Bdm_TappedClient> getallclients();

	List<Leave> getPaySlipRequests();

	List<EmployeeTeamDto> getAllEmployeeTeamDetails();

	List<TaskDto> getAllTasks();

	List<Bdm_TappedClient> getAllBdmTappings();
	
    Rms_Interview updateInterviewStatus(int interviewId, String status);
    
    List<Rms_Interview> getShortlistedInterviews();


}
