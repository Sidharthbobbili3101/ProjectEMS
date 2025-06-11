package com.example.main.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.main.entity.Bdm_Client;
import com.example.main.entity.DeployedCandidates;
import com.example.main.entity.Deployment;
import com.example.main.entity.DeploymentStatus;
import com.example.main.entity.EmailData;
import com.example.main.entity.Employee;
import com.example.main.entity.Leave;
import com.example.main.entity.RejectedCandidates;
import com.example.main.repository.RejectedCandidatesRepository;
import com.example.main.service.BdmService;

@RestController
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class BdmController {

	@Autowired
	private BdmService bdmService;
//	private final BdmService bdmService;

	@Autowired
	private JavaMailSender javaMailSender;

	@Autowired
	private RejectedCandidatesRepository rejectedCandidatesRepository;

	@PreAuthorize("hasRole('BDM')")
	@PostMapping("/createClient")
	public ResponseEntity<Bdm_Client> createClient(@RequestBody Bdm_Client client) {
		Bdm_Client savedClient = bdmService.saveClient(client);
		return ResponseEntity.ok(savedClient);
	}

	@PreAuthorize("hasRole('BDM')")
	@GetMapping("/getClientDetails/{companyId}")
	public ResponseEntity<Bdm_Client> getClientDetails(@PathVariable int companyId) throws Exception {
		Bdm_Client clientDetails = bdmService.getClientDetails(companyId);
		return ResponseEntity.ok(clientDetails);
	}

	@PutMapping("/updateClientDetails/{companyId}")
	public ResponseEntity<Bdm_Client> updateClientDetails(@PathVariable int companyId,
			@RequestBody Bdm_Client bdm_Client) throws Exception {
		Bdm_Client updateClientDetails = bdmService.updateClientDetails(companyId, bdm_Client);
		return ResponseEntity.ok(updateClientDetails);
	}

	@PreAuthorize("hasRole('BDM')")
	@DeleteMapping("/deleteClient/{companyId}")

	public ResponseEntity<String> deleteClient(@PathVariable int companyId) {

		try {
			String result = bdmService.deleteClient(companyId);
			return ResponseEntity.ok(result);
		} catch (NoSuchElementException e) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
		}
	}

	@PreAuthorize("hasRole('BDM')")
	@GetMapping("/getGoodEmployees")
	public ResponseEntity<List<Deployment>> getGoodEmployees() throws Exception {
		List<Deployment> goodEmployees = bdmService.getGoodEmployees();
		return ResponseEntity.ok(goodEmployees);
	}

	@PreAuthorize("hasRole('BDM')")
	@GetMapping("/getAverageEmployees")
	public ResponseEntity<List<Deployment>> getAverageEmployees() throws Exception {
		List<Deployment> averageEmployees = bdmService.getAverageEmployees();
		return ResponseEntity.ok(averageEmployees);
	}

	@PreAuthorize("hasRole('BDM')")
	@GetMapping("/getPoorEmployees")
	public ResponseEntity<List<Deployment>> getPoorEmployees() throws Exception {
		List<Deployment> poorEmployees = bdmService.getPoorEmployees();
		return ResponseEntity.ok(poorEmployees);
	}

	@PreAuthorize("hasRole('BDM')")
	@GetMapping("/employees/{roleName}/{status}")
	public List<Employee> getEmployeesByRoleAndStatus(@PathVariable String roleName, @PathVariable String status) {
		return bdmService.getEmployeesByRoleAndStatus(roleName, status);
	}

	@PreAuthorize("hasRole('BDM')")
	@GetMapping("/employees/role/{role}")
	public List<Employee> getEmployeesByRole(@PathVariable String role) {
		return bdmService.getEmployeesByRole(role);
	}

	@PreAuthorize("hasAnyRole('BDM','RMS Admin')")
	@GetMapping("/getAllClient")
	public List<Bdm_Client> getAllClients() {
		return bdmService.getAllClient();
	}

	@PreAuthorize("hasRole('BDM')")

	@PostMapping("/addEmployeeToBdmClient/{companyId}/{employeeId}")
	public ResponseEntity<Bdm_Client> addEmployeeToBdmClient(@PathVariable int companyId,
			@PathVariable String employeeId) throws Exception {
		// Call the service to add the employee to the BDM client
		Bdm_Client updatedBdmClient = bdmService.addEmployeeToClient(companyId, employeeId);
		// Return the updated BDM client in the response
		return ResponseEntity.ok(updatedBdmClient);
	}

	@PreAuthorize("hasRole('BDM')")
	@GetMapping("/getAllTesters/testers")

	public List<Employee> getAllTesters() {
		return bdmService.getAllTestersInBdm();
	}

	@PreAuthorize("hasRole('BDM')")

	@GetMapping("/getAllDevelopers/developers")
	public List<Employee> getAllDevelopers() {
		return bdmService.getAllDevelopersInBdm();
	}

//	@PreAuthorize("hasRole('BDM')")
//	@PostMapping("/deploySave")
//	public ResponseEntity<DeploymentStatus> saveDeploymentStatus(@RequestBody DeploymentStatus deploymentStatus) {
//		DeploymentStatus savedStatus = bdmService.saveDeploymentStatus(deploymentStatus);
//		return ResponseEntity.ok(savedStatus);
//	}

	@PreAuthorize("hasRole('BDM')")
	@PostMapping("/deploySave")
	public ResponseEntity<DeploymentStatus> saveDeploymentStatus(@RequestBody DeploymentStatus deploymentStatus,
			@RequestParam(required = false) String reason) {
		// If the interview status is "Rejected" and a reason is provided, save it to
		// the RejectedCandidates table
		if ("Rejected".equals(deploymentStatus.getInterviewStatus()) && reason != null && !reason.isEmpty()) {
			// Save the rejection reason to the RejectedCandidates table
			RejectedCandidates rejectedCandidate = new RejectedCandidates();
//	        rejectedCandidate.set(deploymentStatus.getDeploymentId());
			rejectedCandidate.setEmployeeId(deploymentStatus.getEmployeeId());
			rejectedCandidate.setEmployeeName(deploymentStatus.getEmployeeName());
			rejectedCandidate.setInterviewStatus("Rejected");
			rejectedCandidate.setReason(reason); // Save the reason for rejection

			rejectedCandidatesRepository.save(rejectedCandidate);
		}

		// Save the deployment status in the DeploymentStatus table
		DeploymentStatus savedStatus = bdmService.saveDeploymentStatus(deploymentStatus);

		// Return the saved DeploymentStatus
		return ResponseEntity.ok(savedStatus);
	}

	@PreAuthorize("hasRole('BDM')")
	@PostMapping("/save")
	public ResponseEntity<String> saveDeploymentStatuses(@RequestBody List<DeploymentStatus> statuses) {
		bdmService.saveDeploymentStatuses(statuses);
		return ResponseEntity.ok("Deployment statuses saved successfully.");
	}

	@PostMapping("/addDeploymentStatus")
	public ResponseEntity<String> addDeploymentStatus(@RequestBody DeploymentStatus deploymentStatus) {
		bdmService.saveDeploymentStatus(deploymentStatus);
		return ResponseEntity.ok("Deployment status saved successfully");
	}

	@PreAuthorize("hasRole('BDM')")
	@GetMapping("/employees/role/{role}/experience/{experience}")
	public List<Employee> getEmployeesByRoleAndExperience(@PathVariable String role, @PathVariable String experience) {
		return bdmService.getEmployeesByRoleAndExperience(role, experience);
	}

	@PreAuthorize("hasRole('BDM')")
	@GetMapping("/employees/{role}/{status}/experience/{experience}")
	public List<Employee> getEmployeesByRoleStatusAndExperience(@PathVariable String role, @PathVariable String status,
			@PathVariable String experience) {
		return bdmService.getEmployeesByRoleStatusAndExperience(role, status, experience);
	}

	@PreAuthorize("hasRole('BDM')")
	@PostMapping("/send-email")
	public ResponseEntity<Map<String, String>> sendEmail(@RequestBody EmailData emailData) {
		Map<String, String> response = new HashMap<>();
		try {
			// Call the service to send the email
			String result = bdmService.sendEmail(emailData);

			// Add success or failure message to the response map
			if ("Email sent successfully".equals(result)) {
				response.put("message", "Email sent successfully");
				return ResponseEntity.ok(response); // Return success response
			} else {
				response.put("message", result); // Include error message from service
				return ResponseEntity.status(500).body(response); // Return error response
			}
		} catch (Exception e) {
			e.printStackTrace();
			response.put("message", "Error sending email: " + e.getMessage());
			return ResponseEntity.status(500).body(response); // Return error response
		}
	}

	// Endpoint to get deployment statuses for Testers
	@PreAuthorize("hasRole('BDM')")
	@GetMapping("/deploymentStatus/testers")
	public ResponseEntity<List<DeploymentStatus>> getTestersDeploymentStatus() {
		List<DeploymentStatus> testers = bdmService.getDeploymentStatusByRole("Tester");
		return ResponseEntity.ok(testers);
	}

	// Endpoint to get deployment statuses for Developers
	@PreAuthorize("hasRole('BDM')")
	@GetMapping("/deploymentStatus/developers")
	public ResponseEntity<List<DeploymentStatus>> getDevelopersDeploymentStatus() {
		List<DeploymentStatus> developers = bdmService.getDeploymentStatusByRole("Developer");
		return ResponseEntity.ok(developers);
	}

	@PreAuthorize("hasRole('BDM')")
	@PutMapping("/deploySave/{deploymentId}")
	public ResponseEntity<DeploymentStatus> updateDeploymentStatus(@PathVariable("deploymentId") Long deploymentId,
			@RequestBody DeploymentStatus deploymentStatus) {

		// Optionally, set the deploymentId in the received object
		deploymentStatus.setDeploymentId(deploymentId);

		// Call the service to save or update the status
		DeploymentStatus updatedStatus = bdmService.editDeploymentStatus(deploymentStatus);

		// Return the updated status
		return ResponseEntity.ok(updatedStatus);
	}

	@PreAuthorize("hasRole('BDM')")
	@DeleteMapping("/deleteDeploymentStatus/{deploymentId}")
	public ResponseEntity<Void> deleteDeploymentStatus(@PathVariable Long deploymentId) {
		try {
			bdmService.deleteDeploymentStatus(deploymentId);
			return ResponseEntity.noContent().build(); // Successful deletion
		} catch (RuntimeException e) {
			return ResponseEntity.notFound().build(); // If DeploymentStatus not found
		}
	}

	// Save rejected candidate
	@PreAuthorize("hasRole('BDM')")
	@PostMapping("/rejected-candidates")
	public ResponseEntity<RejectedCandidates> saveRejectedCandidate(@RequestBody RejectedCandidates rejectedCandidate) {
		RejectedCandidates savedRejectedCandidate = bdmService.saveRejectedCandidate(rejectedCandidate);
		return ResponseEntity.ok(savedRejectedCandidate);
	}

	@PreAuthorize("hasRole('BDM')")
	@PostMapping("/bdm-DeployedCandidates")
	public ResponseEntity<DeployedCandidates> saveDeployedCandidate(@RequestBody DeployedCandidates deployedCandidate) {
		DeployedCandidates savedDeployedCandidate = bdmService.saveDeployedCandidate(deployedCandidate);
		return ResponseEntity.ok(savedDeployedCandidate);
	}

	// Endpoint to get rejected candidates by role
	@PreAuthorize("hasRole('BDM')")
	@GetMapping("/rejected-candidates/role/{role}")
	public ResponseEntity<List<RejectedCandidates>> getRejectedCandidatesByRole(@PathVariable String role) {
		List<RejectedCandidates> rejectedCandidates = bdmService.getRejectedCandidatesByRole(role);
		return ResponseEntity.ok(rejectedCandidates);
	}

	// DELETE endpoint to remove rejected candidate by rejectionId
	@PreAuthorize("hasRole('BDM')")
	@DeleteMapping("/rejected-candidates/{rejectionId}")
	public ResponseEntity<Void> deleteRejectedCandidate(@PathVariable int rejectionId) {
		boolean isDeleted = bdmService.deleteRejectedCandidate(rejectionId);
		if (isDeleted) {
			return ResponseEntity.noContent().build(); // Return 204 No Content if deleted successfully
		} else {
			return ResponseEntity.notFound().build(); // Return 404 if candidate not found
		}
	}

	// Endpoint to get deployed candidates by role
	@PreAuthorize("hasRole('BDM')")
	@GetMapping("/deployed-candidates/role/{role}")
	public List<DeployedCandidates> getDeployedCandidatesByRole(@PathVariable String role) {
		return bdmService.getDeployedCandidatesByRole(role);
	}

	@PreAuthorize("hasRole('BDM')")
	@DeleteMapping("/delete-deployed-candidates/{deployedId}")
	public ResponseEntity<Map<String, String>> deleteDeployedCandidate(@PathVariable Long deployedId) {
		try {
			// Call service to delete the deployed candidate
			bdmService.deleteDeployedCandidate(deployedId);

			// Create response body
			Map<String, String> response = new HashMap<>();
			response.put("message", "Deployed candidate deleted successfully.");

			// Return success response with message
			return ResponseEntity.ok(response);
		} catch (RuntimeException e) {
			// In case of an error, return 404 with error message
			Map<String, String> errorResponse = new HashMap<>();
			errorResponse.put("message", e.getMessage());
			return ResponseEntity.status(404).body(errorResponse);
		}
	}

	@PreAuthorize("hasRole('BDM')")
	@GetMapping("/bdm-employee/{employeeId}")
	public ResponseEntity<Employee> getEmployeeById(@PathVariable String employeeId) { // Change Long to String
		try {
			// Fetch employee by ID from the service layer
			Employee employee = bdmService.getEmployeeById(employeeId);
			return ResponseEntity.ok(employee); // Return the employee details
		} catch (RuntimeException e) {
			return ResponseEntity.status(404).body(null); // Employee not found
		}
	}

	@PreAuthorize("hasRole('BDM')")
	@PutMapping("/updateDeployedCandidateDateOfJoin")
	public ResponseEntity<Map<String, String>> updateDeployedCandidateDateOfJoin(
			@RequestBody DeployedCandidates deployedCandidate) {
		try {
			bdmService.updateDateOfJoin(deployedCandidate.getDeployedId(), deployedCandidate.getDateOfJoin());

			// Return a JSON response
			Map<String, String> response = new HashMap<>();
			response.put("message", "Date of joining updated successfully");
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			Map<String, String> errorResponse = new HashMap<>();
			errorResponse.put("message", "Error updating date of joining");
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
		}
	}
	// Get leaves by employee ID
	@PreAuthorize("hasAnyRole('BDM')")
	@GetMapping("/bdm-getLeavesByEmployeeId/{employeeId}")
	public ResponseEntity<List<Leave>> getLeavesByEmployeeId(@PathVariable String employeeId) {
		List<Leave> leaves = bdmService.getLeavesByEmployeeId(employeeId);
		return ResponseEntity.ok(leaves);
	}

	
	@PreAuthorize("hasAnyRole('BDM')")
	@GetMapping("/bdm-deployment-status/{role}")
    public List<Map<String, Object>> getDeploymentStatusByRole(@PathVariable String role) {
        return bdmService.getDeploymentDataByRole(role);

    }

	@PreAuthorize("hasAnyRole('BDM')")
	@PostMapping("/assignCompanyToInterviews")
    public ResponseEntity<String> assignCompanyToInterviews() {
		bdmService.assignCompanyToInterviews();
        return ResponseEntity.ok("✅ Company IDs assigned to interviews based on reference.");
    }
}
