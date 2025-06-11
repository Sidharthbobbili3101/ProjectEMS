package com.example.main.controller;

import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.main.dto.EmployeeTeamDto;
import com.example.main.dto.TaskDto;
import com.example.main.entity.Applicant;
import com.example.main.entity.Bdm_TappedClient;
import com.example.main.entity.Employee;
import com.example.main.entity.Leave;
import com.example.main.entity.Rms_Interview;
import com.example.main.service.ApplicantService;
import com.example.main.service.RmsService;

import jakarta.mail.MessagingException;

@RestController
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class RmsController {

	@Autowired
	private RmsService rmsService;
	@Autowired
	private ApplicantService applicantService;

	@PreAuthorize("hasRole('RMS Admin')")
	@GetMapping("/getTeamLeads")
	public ResponseEntity<List<Employee>> getTeamLeads() {
		List<Employee> saveEmployee = rmsService.getTeamLeads();
		return new ResponseEntity<List<Employee>>(saveEmployee, HttpStatus.OK);

	}

	@PreAuthorize("hasRole('RMS Admin')")
	@PostMapping("/scheduleInterview/{teamLeadId}")
	public ResponseEntity<Rms_Interview> scheduleInterview(@PathVariable String teamLeadId,
			@RequestBody Rms_Interview interviewRequest) {

		Rms_Interview scheduledInterview = rmsService.scheduleInterview(interviewRequest, teamLeadId);
		return new ResponseEntity<>(scheduledInterview, HttpStatus.CREATED);

	}

	@PreAuthorize("hasRole('RMS Admin')")
	@GetMapping("/getInterviewById/{id}")
	public ResponseEntity<Rms_Interview> getInterviewById(@PathVariable Integer id) {
		Optional<Rms_Interview> interviewData = rmsService.getInterviewById(id);

		return interviewData.map(interview -> new ResponseEntity<>(interview, HttpStatus.OK))
				.orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
	}

	@PreAuthorize("hasRole('RMS Admin')")
	@GetMapping("/getAllInterviews")
	public ResponseEntity<List<Rms_Interview>> getAllInterviews() {
		try {
			List<Rms_Interview> interviews = rmsService.getAllInterviews();
			if (interviews.isEmpty()) {
				return new ResponseEntity<>(HttpStatus.NO_CONTENT);
			}
			return new ResponseEntity<>(interviews, HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

//	@PreAuthorize("hasRole('RMS Admin')")
//	@GetMapping("/getAllEmployeeInterviewDetails")
//	public ResponseEntity<List<EmployeeInterviewDetailsDto>> getAllEmployeeInterviewDetails() {
//		try {
//			List<EmployeeInterviewDetailsDto> employeeDetails = rmsService.getAllEmployeeInterviewDetails();
//			if (employeeDetails.isEmpty()) {
//				return new ResponseEntity<>(HttpStatus.NO_CONTENT);
//			}
//			return new ResponseEntity<>(employeeDetails, HttpStatus.OK);
//		} catch (Exception e) {
//			return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
//		}
//	}
	@PreAuthorize("hasRole('RMS Admin')")
	@GetMapping("/getAllEmployeeInterviewDetails")
	public ResponseEntity<List<Rms_Interview>> getAllEmployeeInterviewDetails() {
		try {
			List<Rms_Interview> employeeDetails = rmsService.getAllInterviews();
			if (employeeDetails.isEmpty()) {
				return new ResponseEntity<>(HttpStatus.NO_CONTENT);
			}
			return new ResponseEntity<>(employeeDetails, HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PreAuthorize("hasAnyRole('Developer', 'Tester', 'TeamLead','LMS Admin','BDM','RMS Admin')")
	@GetMapping("/getAllRMSEmployees")
	public ResponseEntity<List<Employee>> getAllRMSEmployees() {
		List<Employee> allEmployee = rmsService.getAllRMSEmployees();
		return ResponseEntity.ok(allEmployee);
	}

	@PreAuthorize("hasRole('RMS Admin')")
	@PutMapping("/updateInterviewEmployee/{interviewId}/{employeeEmail}/{jobRole}/{interviewPackage}")
	public ResponseEntity<Rms_Interview> updateInterviewEmployee(@PathVariable int interviewId,
			@PathVariable String employeeEmail, @PathVariable String jobRole, @PathVariable String interviewPackage)
			throws Exception {
		Rms_Interview employeeInterviewDetailsDto = rmsService.updateInterviewEmployee(interviewId, employeeEmail,
				jobRole, interviewPackage);
		return ResponseEntity.ok(employeeInterviewDetailsDto);
	}

	@PreAuthorize("hasRole('RMS Admin')")
	@PostMapping("/uploadDocuments")
	public ResponseEntity<String> uploadDocuments(@RequestParam("employeeName") String employeeName,
			@RequestParam("panCard") MultipartFile panCard, @RequestParam("aadharCard") MultipartFile aadharCard,
			@RequestParam("certificates") List<MultipartFile> certificates) {
		try {
			rmsService.saveDocuments(employeeName, panCard, aadharCard, certificates);
			return ResponseEntity.ok("Documents uploaded successfully");
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to upload documents");
		}
	}

	@PreAuthorize("hasRole('RMS Admin')")
	@GetMapping("/getDocument")
	public ResponseEntity<Resource> getDocument(@RequestParam String employeeName, @RequestParam String documentType) {

		try {
			// Retrieve the Rms_Interview instance based on employee name
			Rms_Interview interview = rmsService.getDocumentsByEmployeeName(employeeName);

			// Determine the file path based on the requested document type
			String filePath = switch (documentType) {
			case "panCard" -> interview.getPanCardPath();
			case "aadharCard" -> interview.getAadharCardPath();
			case "certificate_0" -> interview.getCertificatePaths().get(0); // Adjust index based on input
			default -> throw new IllegalArgumentException("Invalid document type: " + documentType);
			};

			// Fetch the file resource using the service method
			return rmsService.getFile(filePath);
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(null);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
		}
	}

	@PreAuthorize("hasRole('RMS Admin')")
	@GetMapping("/getDocumentsByInterviewId")
	public ResponseEntity<Rms_Interview> getDocumentsByInterviewId(@RequestParam int interviewId) {
		return ResponseEntity.ok(rmsService.getDocumentsByInterviewId(interviewId));
	}

	// Method to convert Applicant entity to ApplicantDTO
//    private ApplicantDTO convertToDTO(Applicant applicant) {
//        ApplicantDTO dto = new ApplicantDTO();
//        dto.setId(applicant.getId());
//        dto.setFirstName(applicant.getFirstName());
//        dto.setLastName(applicant.getLastName());
//        dto.setEmail(applicant.getEmail());
//        
//        // Convert byte[] fields to Base64-encoded strings
//        if (applicant.getDegreeCertificate() != null) {
//            dto.setDegreeCertificate(Base64.getEncoder().encodeToString(applicant.getDegreeCertificate()));
//        }
//        if (applicant.getAadhaar() != null) {
//            dto.setAadhaar(Base64.getEncoder().encodeToString(applicant.getAadhaar()));
//        }
//        if (applicant.getPan() != null) {
//            dto.setPan(Base64.getEncoder().encodeToString(applicant.getPan()));
//        }
//        
//        return dto;
//    }
//
//    // Endpoint to get all applicants
//    @GetMapping("/getAllApplicants")
//    public ResponseEntity<List<ApplicantDTO>> getAllApplicants() {
//        List<Applicant> applicants = applicantService.getAllApplicantDetails();
//        
//        // Convert list of Applicants to list of ApplicantDTOs
//        List<ApplicantDTO> applicantDTOs = applicants.stream()
//                .map(this::convertToDTO)
//                .collect(Collectors.toList());
//        
//        return new ResponseEntity<>(applicantDTOs, HttpStatus.OK);
//    }
	@PreAuthorize("hasRole('RMS Admin')")
	@GetMapping("/getAllApplicantDetails")
	public ResponseEntity<List<Applicant>> getAllApplicantDetails() {
		try {
			List<Applicant> applicantDetails = rmsService.getAllApplicantDetails();
			if (applicantDetails.isEmpty()) {
				return new ResponseEntity<>(HttpStatus.NO_CONTENT);
			}
			return new ResponseEntity<>(applicantDetails, HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PreAuthorize("hasRole('RMS Admin')")
	@GetMapping("/getApplicantLetter")
	public ResponseEntity<List<Applicant>> getApplicantLetter() {

		List<Applicant> applicantDetails = rmsService.getApplicantLetter();
		return ResponseEntity.ok(applicantDetails);
	}

//	@PreAuthorize("hasRole('RMS Admin')")
//	@PutMapping("/updateInterviewStatus/{interviewId}/{status}")
//	public ResponseEntity<Rms_Interview> updateInterviewStatus(@PathVariable int interviewId,
//			@PathVariable String status) throws Exception {
//		Rms_Interview updatedInterview = rmsService.updateInterviewStatus(interviewId, status);
//		return ResponseEntity.ok(updatedInterview);
//	}

//    @PreAuthorize("hasRole('RMS Admin')")
//    @PutMapping("/updateReconfirmationStatus/{id}")
//    public ResponseEntity<Applicant> updateReconfirmationStatus(
//            @PathVariable Long id) throws Exception {
//				return null;
//        Applicant updatedApplicant = rmsService.updateStatus(id);
//        return ResponseEntity.ok(updatedApplicant);
//    }
	
	@PreAuthorize("hasRole('RMS Admin')")
	@PutMapping("/updateReconfirmationStatus/{id}/{status}/{uncheckedList}")
	public ResponseEntity<Applicant> updateReconfirmationStatus(@PathVariable Long id, @PathVariable String status,
			@PathVariable String uncheckedList) throws Exception {
		Applicant updatedApplicant = rmsService.updateReconfirmationStatus(id, status, uncheckedList);
		return ResponseEntity.ok(updatedApplicant);
	}

	@PreAuthorize("hasRole('RMS Admin')")
	@PutMapping("/updateGenerateOfferLetterStatus/{id}/{status}")
	public ResponseEntity<Applicant> updateGenerateOfferLetterStatus(@PathVariable Long id, @PathVariable String status)
			throws Exception {
		Applicant updatedApplicant = rmsService.updateGenerateOfferLetterStatus(id, status);
		return ResponseEntity.ok(updatedApplicant);
	}

	@PreAuthorize("hasRole('RMS Admin')")
	@PutMapping("/processPayslip/{employeeId}/{status}/{replyMsg}/{leaveId}")
	public ResponseEntity<String> processPayslip(@PathVariable String employeeId,
			@PathVariable(required = false) String status, @PathVariable(required = false) String replyMsg,
			@PathVariable long leaveId) throws Exception {
		try {
			rmsService.rejectPayslip(employeeId, status, replyMsg, leaveId);
			return ResponseEntity.ok("Payslip request processed successfully.");
		} catch (MessagingException | UnsupportedEncodingException e) {
			return ResponseEntity.status(500).body("Failed to process payslip: " + e.getMessage());
		}
	}

	@PreAuthorize("hasRole('RMS Admin')")
	@PostMapping("/rmsGeneratePayslip")
	public ResponseEntity<Leave> rmsGeneratePayslip(@RequestBody Leave leave,
			@RequestParam("employeeId") String employeeId) throws Exception {
		Leave leave2 = rmsService.rmsGeneratePayslip(leave, employeeId);

		return ResponseEntity.ok(leave2);
	}

	@PostMapping("/add")
	public ResponseEntity<Bdm_TappedClient> addClient(@RequestParam String clientname) {
		Bdm_TappedClient newClient = rmsService.addclient(clientname);
		return new ResponseEntity<>(newClient, HttpStatus.CREATED);
	}

	// Update an existing client
	@PutMapping("/update/{clientname}")
	public ResponseEntity<Bdm_TappedClient> updateClient(@PathVariable String clientname,
			@RequestBody Bdm_TappedClient bdmTappedClient) throws Exception {
		Bdm_TappedClient updatedClient = rmsService.updateclient(clientname, bdmTappedClient);
		return new ResponseEntity<>(updatedClient, HttpStatus.OK);
	}

	// Get a client by name
//	    @GetMapping("/get/{clientname}")
//	    public ResponseEntity<Bdm_TappedClient> getClient(@PathVariable String clientname) throws Exception {
//	        Bdm_TappedClient client = rmsService.getclient(clientname);
//	        return new ResponseEntity<>(client, HttpStatus.OK);
//	    }
//
//	    @GetMapping("/all")
//	    public ResponseEntity<List<Bdm_TappedClient>> getAllClients() {
//	        List<Bdm_TappedClient> clients = rmsService.getallclients();
//	        return new ResponseEntity<>(clients, HttpStatus.OK);
//	    }

	@PreAuthorize("hasRole('RMS Admin')")
	@GetMapping("/GetPaySlipRequests")
	public ResponseEntity<List<Leave>> getPaySlipRequests() {
	    List<Leave> payslipRequests = rmsService.getPaySlipRequests();
	    return ResponseEntity.ok(payslipRequests);
	}


	@PreAuthorize("hasRole('RMS Admin')")
	@GetMapping("/getTeamLeadDetails")
	public ResponseEntity<List<EmployeeTeamDto>> getTeamLeadDetails() {
		List<EmployeeTeamDto> details = rmsService.getAllEmployeeTeamDetails();
		return new ResponseEntity<>(details, HttpStatus.OK);
	}

	@PreAuthorize("hasRole('RMS Admin')")
	@GetMapping("/getAllTasksOfEmployees")
	public ResponseEntity<List<TaskDto>> getAllTasks() {
		List<TaskDto> taskList = rmsService.getAllTasks();
		return new ResponseEntity<>(taskList, HttpStatus.OK);
	}

	@PreAuthorize("hasRole('RMS Admin')")
	@GetMapping("/getAllBdmTappings")
	public ResponseEntity<List<Bdm_TappedClient>> getAllBdmTappings() {
		List<Bdm_TappedClient> list = rmsService.getAllBdmTappings();
		return new ResponseEntity<>(list, HttpStatus.OK);
	}

	@PutMapping("/interviews/{interviewId}/status")
	public ResponseEntity<Rms_Interview> updateInterviewStatus(
	        @PathVariable int interviewId,
	        @RequestParam String status) {

	    // Extend this list as needed
	    List<String> validStatuses = List.of("Shortlisted", "Rejected", "Confirmation Mail Sent");

	    if (!validStatuses.contains(status)) {
	        return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
	    }

	    Rms_Interview updatedInterview = rmsService.updateInterviewStatus(interviewId, status);
	    if (updatedInterview == null) {
	        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
	    }

	    return new ResponseEntity<>(updatedInterview, HttpStatus.OK);
	}

	    @PreAuthorize("hasRole('RMS Admin')")
	    @GetMapping("/interviews/shortlisted")
	    public ResponseEntity<List<Rms_Interview>> getShortlistedInterviews() {
	        List<Rms_Interview> shortlisted = rmsService.getShortlistedInterviews();
	        return new ResponseEntity<>(shortlisted, HttpStatus.OK);
	    }
}
