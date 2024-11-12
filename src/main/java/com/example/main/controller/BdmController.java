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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.main.entity.Bdm_Client;
import com.example.main.entity.Deployment;
import com.example.main.entity.DeploymentStatus;
import com.example.main.entity.EmailData;
import com.example.main.entity.Employee;
import com.example.main.service.BdmService;


@RestController
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class BdmController {

	@Autowired
	private BdmService bdmService;
//	private final BdmService bdmService;

	@Autowired
	private JavaMailSender javaMailSender;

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

	@PreAuthorize("hasRole('BDM')")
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

	@PreAuthorize("hasRole('BDM')")
	@PostMapping("/deploySave")
	public ResponseEntity<DeploymentStatus> saveDeploymentStatus(@RequestBody DeploymentStatus deploymentStatus) {
		DeploymentStatus savedStatus = bdmService.saveDeploymentStatus(deploymentStatus);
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

}
