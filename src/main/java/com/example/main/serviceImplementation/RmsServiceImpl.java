package com.example.main.serviceImplementation;

import java.io.File;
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
import com.example.main.emailUtil.EmailUtil;
import com.example.main.emailUtil.GenerateOfferLetterMail;
import com.example.main.emailUtil.MailService;
import com.example.main.emailUtil.ReconfirmDocumentsMail;
import com.example.main.emailUtil.RejectionMail;
import com.example.main.entity.Applicant;
import com.example.main.entity.Employee;
import com.example.main.entity.Rms_Interview;
import com.example.main.repository.ApplicantRepository;
import com.example.main.repository.EmployeeRepository;
import com.example.main.repository.Rms_Interview_Repository;
import com.example.main.service.RmsService;

import io.jsonwebtoken.io.IOException;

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

	private final String UPLOAD_DIR = "C:\\Users\\HI\\Desktop\\EMS Project\\Files";

	@Override
	public Rms_Interview getInterviewById(int interviewId) {
		return rms_Interview_Repository.findById(interviewId).orElse(null);
	}

//	    @Override
//	    public List<Rms_Interview> getInterviewsByEmployeeId(String employeeId) {
//	        return rms_Interview_Repository.findByEmployee_EmployeeId(employeeId);
//	    }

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

//		@Override
//		public List<Employee> getAllEmployees() {
//			// TODO Auto-generated method stub
//			return null;
//		}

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

		// Send the interview email
		try {
			emailUtil.sendInterviewEmail(interview.getEmployeeName(), interview.getEmployeeEmail(),
					teamLead.getFirstName() + " " + teamLead.getLastName(), interview.getInterviewDateTime(),
					interview.getInterviewLocation());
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
						interview.getInterviewStatus()))
				.collect(Collectors.toList());
	}

		

// 	@Override
// 	public Rms_Interview updateInterviewStatus(int interviewId, String status) throws Exception {
// 		Rms_Interview interviewOpt = rms_Interview_Repository.findById(interviewId)
// 				.orElseThrow(() -> new Exception("Interview Id not found..!!"));
// 		interviewOpt.setInterviewStatus(status);
// 		if(status.equals("Confirmation Mail Sent")) {
// 			mailService.sendConfirmationEmail(interviewOpt.getEmployeeEmail(), interviewOpt.getEmployeeName());
// 		}
// //		if(status.equals("Offer Letter Generated")) {
// //			mailService.sendConfirmationEmail(interviewOpt.getEmployeeEmail(), interviewOpt.getEmployeeName());
// //		}
// 		if(status.equals("Rejected")) {
// 			rejectionMail.sendRejectionEmail(interviewOpt.getEmployeeEmail(), interviewOpt.getEmployeeName());
// 		}
// 		return rms_Interview_Repository.save(interviewOpt);
// 	}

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

//	@Override
//	public Rms_Interview updateInterviewStatus(Integer interviewId, String status) {
//		// TODO Auto-generated method stub
//		return null;
//	}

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

//	@Override
//	public List<Applicant> getAllApplicantDetails() {
//		return ApplicantRepository.findAll
//		return null;
//	}
//	@Override
//	public List<EmployeeInterviewDetailsDto> getAllEmployeeInterviewDetails() {
//		// Fetch all Rms_Interview records and map to DTO
//		return rms_Interview_Repository.findAll().stream()
//				.map((Rms_Interview interview) -> new EmployeeInterviewDetailsDto(interview.getInterviewId(),
//						interview.getEmployeeName(), interview.getEmployeeEmail(), interview.getReference(),
//						interview.getInterviewStatus()))
//				.collect(Collectors.toList());
//	}
//	@Override
//    public List<ApplicantDto> getAllApplicantDetails() {
//        return applicantRepository.findAll().stream().map((ApplicantDto applicant)->new ApplicantDto(applicant.getFirstName(),applicant.getLastName(),applicant.getEmail(),applicant.getPan(),applicant.getAadhaar(),applicant.getDegreeCertificate())).collect(Collectors.toList());
//    }
	
	@Override
    public List<Applicant> getAllApplicantDetails() {
        return applicantRepository.findAll(); 
        }
	@Override
	public Rms_Interview updateInterviewStatus(int interviewId, String status) throws Exception {
		Rms_Interview interviewOpt = rms_Interview_Repository.findById(interviewId)
				.orElseThrow(() -> new Exception("Interview Id not found..!!"));
		interviewOpt.setInterviewStatus(status);
		if(status.equals("Confirmation Mail Sent")) {
			mailService.sendConfirmationEmail(interviewOpt.getEmployeeEmail(), interviewOpt.getEmployeeName());
		}
//		if(status.equals("Offer Letter Generated")) {
//			mailService.sendConfirmationEmail(interviewOpt.getEmployeeEmail(), interviewOpt.getEmployeeName());
//		}
		if(status.equals("Rejected")) {
			rejectionMail.sendRejectionEmail(interviewOpt.getEmployeeEmail(), interviewOpt.getEmployeeName());
		}
		return rms_Interview_Repository.save(interviewOpt);
	}

	@Override
	public Applicant updateReconfirmationStatus(Long id, String status,String uncheckedList) throws Exception {
		Applicant applicant=applicantRepository.findById(id).orElseThrow(() -> new Exception("Applicant Id not found..!!"));
		applicant.setStatus(status);
		applicant.setUncheckedList(uncheckedList);
		if(status.equals("Re-confirmation Mail Sent")) {
			reconfirmDocumentsMail.sendReconfirmationEmail(applicant.getEmail(),applicant.getFirstName(),applicant.getLastName(),applicant.getStatus(),applicant.getUncheckedList());
		}
//		else
////		if
////		(status.equals("generate offer letter")) 
//		{
//			generateOfferLetterMail.sendOfferLetterEmail(applicant.getEmail(),applicant.getFirstName(),applicant.getLastName());
//		}
		return applicantRepository.save(applicant);
	}

	
	@Override
	public Applicant updateGenerateOfferLetterStatus(Long id, String status) throws Exception {
		Applicant applicant=applicantRepository.findById(id).orElseThrow(() -> new Exception("Applicant Id not found..!!"));
		applicant.setStatus(status);
//		if(status.equals("reconfirm")) {
//			reconfirmDocumentsMail.sendReconfirmationEmail(applicant.getEmail(),applicant.getFirstName(),applicant.getLastName(),applicant.getStatus(),applicant.getUncheckedList());
//		}
		if(status.equals("Offer Letter Generated")) {
			generateOfferLetterMail.sendOfferLetterEmail(applicant.getEmail(),applicant.getFirstName(),applicant.getLastName());
		}
		return applicantRepository.save(applicant);
	}
}
//	@Override
//	public Applicant updateStatus(Long id, String status, String uncheckedList) throws Exception {
//	    Applicant applicant = applicantRepository.findById(id)
//	        .orElseThrow(() -> new Exception("Applicant Id not found..!!"));
//	    
//	    applicant.setStatus(status);
//	    
//	    // Send email for reconfirmation with unchecked documents
//	    if ("reconfirm".equals(status)) {
//	        reconfirmDocumentsMail.sendReconfirmationEmail(
//	            applicant.getEmail(),
//	            applicant.getFirstName(),
//	            applicant.getLastName(),
//	            status,
//	            uncheckedList // Pass unchecked document names
//	        );
//	    }
//	    
//	    if ("generate offer letter".equals(status)) {
//	        reconfirmDocumentsMail.sendReconfirmationEmail(
//	            applicant.getEmail(),
//	            applicant.getFirstName(),
//	            applicant.getLastName(),
//	            status,
//	            ""
//	        );
//	    }
	    
//	    return applicantRepository.save(applicant);
//	}

//
//	@Autowired
//	private GenerateOfferLetterMail offerLetterMail;
//
//	public void handleApplicantStatus(Applicant applicant) {
//	    String uncheckedList = getUncheckedDocuments(applicant);
//
//	    if ("reconfirm".equals(applicant.getStatus())) {
//	        reconfirmDocumentsMail.sendReconfirmationEmail(
//	            applicant.getEmail(),
//	            applicant.getFirstName(),
//	            applicant.getLastName(),
//	            applicant.getStatus(),
//	            uncheckedList
//	        );
//	    } else if ("Offer letter generated".equals(applicant.getStatus())) {
//	        offerLetterMail.sendOfferLetterEmail(
//	            applicant.getEmail(),
//	            applicant.getFirstName(),
//	            applicant.getLastName()
//	        );
//	    }
//	}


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

