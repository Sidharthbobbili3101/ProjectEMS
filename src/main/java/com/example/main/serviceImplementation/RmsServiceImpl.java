package com.example.main.serviceImplementation;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.main.dto.EmployeeInterviewDetailsDto;
import com.example.main.dto.EmployeeTeamDto;
import com.example.main.dto.TaskDto;
import com.example.main.emailUtil.EmailUtil;
import com.example.main.emailUtil.GenerateOfferLetterMail;
import com.example.main.emailUtil.MailService;
import com.example.main.emailUtil.ReconfirmDocumentsMail;
import com.example.main.emailUtil.RejectionMail;
import com.example.main.entity.Applicant;
import com.example.main.entity.Bdm_TappedClient;
import com.example.main.entity.Employee;
import com.example.main.entity.EmployeeTask;
import com.example.main.entity.Leave;
import com.example.main.entity.Rms_Interview;
import com.example.main.entity.Task;
import com.example.main.repository.ApplicantRepository;
import com.example.main.repository.Bdm_TappedClientRepository;
import com.example.main.repository.EmployeeInterviewDetailsDtoRepository;
import com.example.main.repository.EmployeeRepository;
import com.example.main.repository.LeaveRepository;
import com.example.main.repository.Rms_Interview_Repository;
import com.example.main.repository.TaskRepository;
import com.example.main.repository.TeamRepository;
import com.example.main.service.RmsService;

import io.jsonwebtoken.io.IOException;
import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;

@Service
public class RmsServiceImpl implements RmsService {

	@Autowired
	private Rms_Interview_Repository rms_Interview_Repository;

	@Autowired
	private EmployeeRepository employeeRepository;

	@Autowired
	private EmailUtil emailUtil;

	@Autowired
	private MailService mailService;
	@Autowired
	private RejectionMail rejectionMail;

	@Autowired
	private ReconfirmDocumentsMail reconfirmDocumentsMail;
	@Autowired
	private GenerateOfferLetterMail generateOfferLetterMail;
	@Autowired
	private ApplicantRepository applicantRepository;
	@Autowired
	private EmployeeInterviewDetailsDtoRepository employeeInterviewDetailsDtoRepository;
	@Autowired
	private LeaveRepository leaveRepository;
	@Autowired
	private Bdm_TappedClientRepository bdm_tappedclientrepository;

	@Autowired
	private TeamRepository teamRepository;

	@Autowired
	private TaskRepository taskRepository;

	private final String UPLOAD_DIR = "C:\\Users\\HI\\Desktop\\EMS Project\\Files";

	@Override
	public Rms_Interview getInterviewById(int interviewId) {
		return rms_Interview_Repository.findById(interviewId).orElse(null);
	}

	@Override
	public List<Employee> getEmployees() {
		// Fetch all employees
		List<Employee> allEmployees = employeeRepository.findAll();

		List<Employee> nonAdminEmployees = allEmployees
				.stream().filter(
						employee -> employee.getRoles().stream()
								.noneMatch(role -> role.getRoleName().equalsIgnoreCase("Admin")
										|| role.getRoleName().equalsIgnoreCase("TeamLead")))
				.collect(Collectors.toList());

		return nonAdminEmployees;
	}

	@Override
	public List<Employee> getTeamLeads() {
		return employeeRepository.findAll().stream()
				.filter(employee -> employee.getRoles().stream()
						.anyMatch(role -> role.getRoleName().equalsIgnoreCase("TeamLead")))
				.collect(Collectors.toList());
	}

//	@Override
//	public Rms_Interview scheduleInterview(Rms_Interview interview, String teamLeadId) {
//		// Fetch the team lead by ID
//		Optional<Employee> teamLeadOpt = employeeRepository.findById(teamLeadId);
//		if (!teamLeadOpt.isPresent()
//				|| !teamLeadOpt.get().getRoles().stream().anyMatch(role -> role.getRoleName().equals("TeamLead"))) {
//			throw new RuntimeException("Team Lead not found or does not have TeamLead role with ID: " + teamLeadId);
//		}
//		Employee teamLead = teamLeadOpt.get();
//
//		// Set the team lead in the interview
//		interview.setTeamLead(teamLead);
//
//		// Schedule the interview and save it
//		Rms_Interview scheduledInterview = rms_Interview_Repository.save(interview);
//
//		// Send the interview email
//		try {
//			emailUtil.sendInterviewEmail(interview.getEmployeeName(), interview.getEmployeeEmail(),
//                    teamLead.getFirstName() + " " + teamLead.getLastName(), 
//                    interview.getInterviewDateTime(), interview.getInterviewLocation(),
//                    interview.getJobRole(),interview.getInterviewMode());
//
//		} catch (Exception e) {
//			throw new RuntimeException("Failed to send interview email", e);
//		}
//
//		return scheduledInterview;
//	}
	@Override
	public Rms_Interview scheduleInterview(Rms_Interview interview, String teamLeadId) {
		// Fetch the team lead by ID
		Optional<Employee> teamLeadOpt = employeeRepository.findById(teamLeadId);
		if (!teamLeadOpt.isPresent()
				|| !teamLeadOpt.get().getRoles().stream().anyMatch(role -> role.getRoleName().equals("TeamLead"))) {
			throw new RuntimeException("Team Lead not found or does not have TeamLead role with ID: " + teamLeadId);
		}
		Employee teamLead = teamLeadOpt.get();

		// Set the team lead in the interview
		interview.setTeamLead(teamLead);

		// Schedule the interview and save it
		Rms_Interview scheduledInterview = rms_Interview_Repository.save(interview);

		// Send the appropriate interview email based on interview mode
		try {
			if ("online".equalsIgnoreCase(interview.getInterviewMode())) {
				emailUtil.sendInterviewEmail(interview.getEmployeeName(), interview.getEmployeeEmail(),
						teamLead.getFirstName() + " " + teamLead.getLastName(), interview.getInterviewDateTime(),
						interview.getInterviewLocation(), interview.getJobRole(), interview.getInterviewMode());
			} else if ("offline".equalsIgnoreCase(interview.getInterviewMode())) {
				emailUtil.sendOfflineInterviewEmail(interview.getEmployeeName(), interview.getEmployeeEmail(),
						teamLead.getFirstName() + " " + teamLead.getLastName(), interview.getInterviewDateTime(),
						interview.getInterviewLocation(), interview.getJobRole(), interview.getInterviewMode());
			} else {
				throw new RuntimeException("Invalid interview mode: " + interview.getInterviewMode());
			}
		} catch (Exception e) {
			throw new RuntimeException("Failed to send interview email", e);
		}

		return scheduledInterview;
	}

	// Get a specific interview by its ID
	@Override
	public Optional<Rms_Interview> getInterviewById(Integer interviewId) {
		return rms_Interview_Repository.findById(interviewId);
	}

	// Get all interviews
	@Override
	public List<Rms_Interview> getAllInterviews() {
		return rms_Interview_Repository.findAll();
	}

	@Override
	public List<EmployeeInterviewDetailsDto> getAllEmployeeInterviewDetails() {
		// Fetch all Rms_Interview records and map to DTO
		return rms_Interview_Repository.findAll().stream()
				.map((Rms_Interview interview) -> new EmployeeInterviewDetailsDto(interview.getInterviewId(),
						interview.getEmployeeName(), interview.getEmployeeEmail(), interview.getReference(),
						interview.getInterviewStatus(), interview.getJobRole()))
				.collect(Collectors.toList());
	}

	@Override
	public void saveDocuments(String employeeName, MultipartFile panCard, MultipartFile aadharCard,
			List<MultipartFile> certificates) throws IOException, java.io.IOException {
		// Define the base directory where files will be saved
		String uploadDir = UPLOAD_DIR + "/" + employeeName;

		// Create the directory if it does not exist
		File directory = new File(uploadDir);
		if (!directory.exists()) {
			directory.mkdirs();
		}

		// Save Pan Card and store its path
		String panCardPath = saveFile(panCard, uploadDir, "panCard");

		// Save Aadhar Card and store its path
		String aadharCardPath = saveFile(aadharCard, uploadDir, "aadharCard");

		// Save certificates and store their paths
		List<String> certificatePaths = new ArrayList<>();
		for (int i = 0; i < certificates.size(); i++) {
			String certificateFileName = "certificate_" + i;
			String certificatePath = saveFile(certificates.get(i), uploadDir, certificateFileName);
			certificatePaths.add(certificatePath);
		}

		// Find the Rms_Interview record by employeeName
		Rms_Interview interview = rms_Interview_Repository.findByEmployeeName(employeeName)
				.orElseThrow(() -> new RuntimeException("Interview not found for employee: " + employeeName));

		// Set paths in the interview record
		interview.setPanCardPath(panCardPath);
		interview.setAadharCardPath(aadharCardPath);
		interview.setCertificatePaths(certificatePaths);

		// Save the updated interview details to the database
		rms_Interview_Repository.save(interview);
	}

	// Helper method to save the file and return the path
	private String saveFile(MultipartFile file, String uploadDir, String fileName)
			throws IOException, java.io.IOException {
		if (file.isEmpty()) {
			throw new IOException("File is empty");
		}
		String filePath = uploadDir + "/" + fileName + ".pdf"; // Adjust the extension based on your file type
		Path path = Paths.get(filePath);
		Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
		return filePath;
	}

	@Override
	public void saveDocuments(MultipartFile panCard, MultipartFile aadharCard, List<MultipartFile> certificates)
			throws IOException, java.io.IOException {
		// TODO Auto-generated method stub

	}

	@Override
	public Rms_Interview getDocumentsByEmployeeName(String employeeName) {
		return rms_Interview_Repository.findByEmployeeName(employeeName)
				.orElseThrow(() -> new RuntimeException("Interview not found for employee: " + employeeName));
	}

	@Override
	public Rms_Interview getDocumentsByInterviewId(int interviewId) {
		return rms_Interview_Repository.findById(interviewId)
				.orElseThrow(() -> new RuntimeException("Interview not found for interview ID: " + interviewId));
	}

	@Override
	public ResponseEntity<Resource> getFile(String filePath) throws java.io.IOException {
		try {
			Path path = Paths.get(filePath);
			Resource resource = new UrlResource(path.toUri());

			if (resource.exists() && resource.isReadable()) {
				// Determine content type for proper handling of images, PDFs, etc.
				String contentType = Files.probeContentType(path);
				if (contentType == null) {
					contentType = "application/octet-stream";
				}

				// Create response with the file resource
				return ResponseEntity.ok().contentType(MediaType.parseMediaType(contentType))
						.header(HttpHeaders.CONTENT_DISPOSITION,
								"inline; filename=\"" + path.getFileName().toString() + "\"")
						.body(resource);
			} else {
				return ResponseEntity.notFound().build();
			}
		} catch (IOException e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
		}
	}

	@Override
	public List<Applicant> getAllApplicantDetails() {
		return applicantRepository.findAll();
	}

	@Override
	@Transactional
	public List<Applicant> getApplicantLetter() {
		return applicantRepository.findByStatus("Offer Letter Generated");
	}

//	@Override
//	public Rms_Interview updateInterviewStatus(int interviewId, String status) throws Exception {
//		Rms_Interview interviewOpt = rms_Interview_Repository.findById(interviewId)
//				.orElseThrow(() -> new Exception("Interview Id not found..!!"));
//		interviewOpt.setInterviewStatus(status);
//		if (status.equals("Confirmation Mail Sent")) {
//			mailService.sendConfirmationEmail(interviewOpt.getEmployeeEmail(), interviewOpt.getEmployeeName());
//		}
//		if (status.equals("Rejected")) {
//			rejectionMail.sendRejectionEmail(interviewOpt.getEmployeeEmail(), interviewOpt.getEmployeeName());
//		}
//		return rms_Interview_Repository.save(interviewOpt);
//	}

	@Override
	public Applicant updateReconfirmationStatus(Long id, String status, String uncheckedList) throws Exception {
		Applicant applicant = applicantRepository.findById(id)
				.orElseThrow(() -> new Exception("Applicant Id not found..!!"));
		applicant.setStatus(status);
		applicant.setUncheckedList(uncheckedList);
		if (status.equals("Re-confirmation Mail Sent")) {
			reconfirmDocumentsMail.sendReconfirmationEmail(applicant.getEmail(), applicant.getFirstName(),
					applicant.getLastName(), applicant.getStatus(), applicant.getUncheckedList());
		}
		return applicantRepository.save(applicant);
	}

//	@Override
//	public EmployeeInterviewDetailsDto updateInterviewCandidates(int interviewId,String employeeEmail,String jobRole)
//			throws Exception {
//		EmployeeInterviewDetailsDto employeeInterviewDetailsDto= employeeInterviewDetailsDtoRepository.findById(interviewId).orElseThrow(() -> new Exception(" Id not found..!!"));
//		employeeInterviewDetailsDto.setEmployeeEmail(employeeInterviewDetailsDto.getEmployeeEmail());
//		employeeInterviewDetailsDto.setJobRole(employeeInterviewDetailsDto.getJobRole());
//		return employeeInterviewDetailsDto.save(employeeInterviewDetailsDto);
//		return null;
//	}
	@Override
	public Rms_Interview updateInterviewEmployee(int interviewId, String employeeEmail, String jobRole,
			String interviewPackage) throws Exception {
		// Retrieve the entity by ID
		Rms_Interview employeeInterviewDetails = rms_Interview_Repository.findById(interviewId)
				.orElseThrow(() -> new Exception("ID not found: " + interviewId));

		// Update the fields with the new values
		employeeInterviewDetails.setEmployeeEmail(employeeEmail);
		employeeInterviewDetails.setJobRole(jobRole);
		employeeInterviewDetails.setInterviewPackage(interviewPackage);

		// Save the updated entity back to the repository
		return rms_Interview_Repository.save(employeeInterviewDetails);

		// Convert the updated entity to DTO and return

	}

//	@Override
//	public List<Employee> getAllRMSEmployees() {
//		List<Employee> allemp = employeeRepository.findAll();
//		return allemp;
//
//	}
	@Override
	public List<Employee> getAllRMSEmployees() {
		return employeeRepository.findByState("Active");
	}

	@Override
	public Applicant updateGenerateOfferLetterStatus(Long id, String status) throws Exception {
		Applicant applicant = applicantRepository.findById(id)
				.orElseThrow(() -> new Exception("Applicant Id not found..!!"));
		applicant.setStatus(status);
		if (status.equals("Offer Letter Generated")) {
			generateOfferLetterMail.sendOfferLetterEmail(applicant.getEmail(), applicant.getFirstName(),
					applicant.getLastName());
		}
		return applicantRepository.save(applicant);
	}

	@Override
	public void generateAndSendPayslip(String employeeId, String month) throws Exception {
		// Fetch employee details
		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new RuntimeException("Employee not found with ID: " + employeeId));

		// Calculate salary based on experience or role
		double baseSalary = 30000.0; // Base salary
		double experienceMultiplier = 1.05; // 5% increment per year of experience

		int experienceYears = Integer.parseInt(employee.getExperience().split(" ")[0]); // Assuming "X years"
		double calculatedSalary = baseSalary * Math.pow(experienceMultiplier, experienceYears);

		// Employee details
		String employeeName = employee.getFirstName() + " " + employee.getLastName();
		String recipientEmail = employee.getEmployeeEmail();

		// Generate payslip content
		String payslipContent = String.format(
				"Employee ID: %s\nEmployee Name: %s\nMonth: %s\nNet Salary: %.2f\n"
						+ "Date of Joining: %s\nJob Role: %s\nExperience: %s years",
				employee.getEmployeeId(), employeeName, month, calculatedSalary, employee.getDateOfJoin(),
				employee.getJobRole(), employee.getExperience());

		// Send email
		try {
			emailUtil.sendPayslipEmail(employeeName, employeeId, recipientEmail, month, calculatedSalary,
					payslipContent);
		} catch (MessagingException | UnsupportedEncodingException e) {
			throw new Exception("Failed to send email: " + e.getMessage());
		}
	}

	@Override
	public Leave rejectPayslip(String employeeId, String status, String replyMsg, long leaveId)
			throws MessagingException, UnsupportedEncodingException, Exception {
		// Fetch employee details
		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new RuntimeException("Employee not found with ID: " + employeeId));
		// Update the status
		Leave leave = leaveRepository.findById(leaveId).orElseThrow(() -> new Exception("Leave Id not found..!!"));
		leave.setStatus(status);
		// Send email based on status
		if ("Rejected".equalsIgnoreCase(status)) {
			emailUtil.sendPayslipRejectionEmail(employeeId, employee.getEmployeeEmail(), replyMsg);
		} else if ("Generated".equalsIgnoreCase(status)) {
			emailUtil.sendPayslipAcceptedEmail(employeeId, employee.getEmployeeEmail(), replyMsg);
		} else {
			throw new IllegalArgumentException("Invalid status: " + status);
		}
		return leaveRepository.save(leave);
	}

	@Override
	public Leave rmsGeneratePayslip(Leave leave, String employeeId) throws Exception {
		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new Exception("employee Id not found..!!"));
		leave.setEmployee(employee);
		String replyMsg = leave.getReason();
		String status1 = leave.getStatus();
		// Send email based on status
		if ("Rejected".equalsIgnoreCase(status1)) {
			emailUtil.sendPayslipRejectionEmail(employeeId, employee.getEmployeeEmail(), replyMsg);
		} else if ("Generated".equalsIgnoreCase(status1)) {
			emailUtil.sendPayslipAcceptedEmail(employeeId, employee.getEmployeeEmail(), replyMsg);
		} else {
			throw new IllegalArgumentException("Invalid status: " + status1);
		}
		return leaveRepository.save(leave);
	}
//	@Override
//	public Leave rmsGeneratePayslipEmail(String EmployeeId,Leave leave) throws Exception {
//		
//	}

	@Override
	public Bdm_TappedClient addclient(String clientname) {
		Bdm_TappedClient tappedclient = bdm_tappedclientrepository.save(clientname);
		return tappedclient;
	}

	@Override
	public Bdm_TappedClient updateclient(String clientname, Bdm_TappedClient bdm_tappedclient) throws Exception {

		// Find the client by clientname
		Bdm_TappedClient tappedclient = bdm_tappedclientrepository.findByClientname(clientname);

		// If no client is found, throw an exception
		if (tappedclient == null) {
			throw new Exception("Client not found with name: " + clientname);
		}

		// Update the client details
		tappedclient.setClientname(bdm_tappedclient.getClientname()); // Update the client name
		tappedclient.setTappedperson(bdm_tappedclient.getTappedperson()); // Update tapped person
		tappedclient.setStatus(bdm_tappedclient.getStatus()); // Update the status

		// Save the updated client back to the repository
		return bdm_tappedclientrepository.save(tappedclient);
	}

	@Override
	public Bdm_TappedClient getclient(String clinetname) throws Exception {
		Bdm_TappedClient tappedclient = bdm_tappedclientrepository.findByClientname(clinetname);

		// If no client is found, throw an exception
		if (tappedclient == null) {
			throw new Exception("Client not found with name: " + clinetname);
		}

		// Return the found client
		return tappedclient;
	}

	public List<Bdm_TappedClient> getallclients() {
		return bdm_tappedclientrepository.findAll();
	}

	@Override
	public List<Leave> getPaySlipRequests() {
		return leaveRepository.findByLeaveTypeAndStatus("PaySlip Request", "Generated");
	}

	@Override
	public List<EmployeeTeamDto> getAllEmployeeTeamDetails() {
		List<Employee> employees = employeeRepository.findAll();
		List<EmployeeTeamDto> result = new ArrayList<>();

		for (Employee employee : employees) {
			String teamName = (employee.getTeam() != null) ? employee.getTeam().getTeamName() : "No Team";
			String fullName = employee.getFirstName() + " " + employee.getLastName();
			result.add(new EmployeeTeamDto(fullName, teamName));
		}

		return result;
	}

	// src/main/java/com/example/main/serviceImpl/RmsServiceImpl.java

	@Override
	public List<TaskDto> getAllTasks() {
		List<Task> tasks = taskRepository.findAll();
		List<TaskDto> dtos = new ArrayList<>();

		for (Task task : tasks) {
			// Retrieve EmployeeTask if it exists
			EmployeeTask employeeTask = task.getEmployeeTask();

			// Get employee from EmployeeTask or directly from Task if stored that way
			Employee employee = (employeeTask != null) ? employeeTask.getEmployee() : task.getEmployee();

			String employeeName = (employee != null) ? employee.getFirstName() + " " + employee.getLastName() : "N/A";

			String role = (employee != null) ? employee.getJobRole() : "Unknown";

			String taskName = task.getTaskName();
			String status = (employeeTask != null && employeeTask.getTaskStatus() != null)
					? employeeTask.getTaskStatus()
					: "Not Assigned";
			String date = task.getEndDate();

			dtos.add(new TaskDto(employeeName, taskName, status, date, role));
		}

		return dtos;
	}

	@Override
	public List<Bdm_TappedClient> getAllBdmTappings() {
		return bdm_tappedclientrepository.findAll();
	}

	@Override
	public Rms_Interview updateInterviewStatus(int interviewId, String status) {
		Rms_Interview interview = rms_Interview_Repository.findById(interviewId).orElse(null);
		if (interview == null) {
			return null;
		}
		interview.setInterviewStatus(status);
		return rms_Interview_Repository.save(interview);
	}
	
	
	@Override
	public List<Rms_Interview> getShortlistedInterviews() {
	    return rms_Interview_Repository.findByInterviewStatus("Shortlisted");
	}


}
