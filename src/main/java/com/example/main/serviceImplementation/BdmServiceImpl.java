package com.example.main.serviceImplementation;

import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.example.main.emailUtil.EmailUtil;
import com.example.main.entity.Bdm_Client;
import com.example.main.entity.DeployedCandidates;
import com.example.main.entity.Deployment;
import com.example.main.entity.DeploymentStatus;
import com.example.main.entity.EmailData;
import com.example.main.entity.Employee;
import com.example.main.entity.Leave;
import com.example.main.entity.RejectedCandidates;
import com.example.main.entity.Rms_Interview;
import com.example.main.entity.Role;
import com.example.main.repository.Bdm_Client_Repository;
import com.example.main.repository.DeployedCandidatesRepository;
import com.example.main.repository.DeploymentRepository;
import com.example.main.repository.DepolymentStatusRepository;
import com.example.main.repository.EmployeeRepository;
import com.example.main.repository.InterviewRepository;
import com.example.main.repository.LeaveRepository;
import com.example.main.repository.RejectedCandidatesRepository;
import com.example.main.repository.Rms_Interview_Repository;
import com.example.main.repository.RoleRepository;

import com.example.main.service.BdmService;

import io.jsonwebtoken.lang.Arrays;
import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;

@Service
public class BdmServiceImpl implements BdmService {

	@Autowired
	private Bdm_Client_Repository bdm_Client_Repository;

	@Autowired
	private EmployeeRepository employeeRepository;

	@Autowired
	private LeaveRepository leaveRepository;

	@Autowired
	private EmailUtil emailUtil;

	@Autowired
	private DeploymentRepository deploymentRepository;

	@Autowired
	private DepolymentStatusRepository deplomentStatusRepository;

	@Autowired
	private DeployedCandidatesRepository deployedCandidatesRepository;

	@Autowired
	private JavaMailSender javaMailSender;

	@Autowired
	private RejectedCandidatesRepository rejectedCandidatesRepository;
	
	 @Autowired
		private Rms_Interview_Repository rms_Interview_Repository;

	@Override
	public Bdm_Client saveClient(Bdm_Client client) {
		return bdm_Client_Repository.save(client);
	}

	@Override
	public Bdm_Client getClientDetails(int companyId) throws Exception {

		Bdm_Client getClient = bdm_Client_Repository.findById(companyId)
				.orElseThrow(() -> new Exception(" This Employee ID " + companyId + " not found"));
		return getClient;
	}

	@Override
	public Bdm_Client updateClientDetails(int companyId, Bdm_Client bdm_Client) throws Exception {

		Bdm_Client updateClient = bdm_Client_Repository.findById(companyId)
				.orElseThrow(() -> new Exception("Employee ID " + companyId + " not found"));

		updateClient.setCompanyName(bdm_Client.getCompanyName());
		updateClient.setCompanyStrength(bdm_Client.getCompanyStrength());
		updateClient.setCompanyRole(bdm_Client.getCompanyRole());
		updateClient.setCompanyLink(bdm_Client.getCompanyLink());
		updateClient.setExperience(bdm_Client.getExperience());
		updateClient.setJobDescription(bdm_Client.getJobDescription());
		updateClient.setContactNumber(bdm_Client.getContactNumber());
		updateClient.setLocation(bdm_Client.getLocation());
		updateClient.setReferencePerson(bdm_Client.getReferencePerson());
		updateClient.setReferencePersonEmail(bdm_Client.getReferencePersonEmail());
		return bdm_Client_Repository.save(updateClient);
	}

	@Override
	public List<Bdm_Client> getAllClient() {

		List<Bdm_Client> bdmClient = bdm_Client_Repository.findAll();
		return bdmClient;
	}

	public String deleteClient(int companyId) {
		try {
			Bdm_Client d1 = bdm_Client_Repository.findById(companyId)
					.orElseThrow(() -> new NoSuchElementException("Client with ID " + companyId + " not found"));
			bdm_Client_Repository.delete(d1);
			return "Client Deleted Successfully";
		} catch (NoSuchElementException e) {
			return e.getMessage();
		}
	}

	@Override
	public List<Deployment> getAverageEmployees() throws Exception {
		List<Deployment> averageDeployments = deploymentRepository.findByDeploymentStatus("Average");
		if (averageDeployments.isEmpty()) {
			throw new Exception("No employees found with Average status");
		}
		return averageDeployments;
	}

	@Override
	public List<Deployment> getPoorEmployees() throws Exception {
		List<Deployment> poorDeployments = deploymentRepository.findByDeploymentStatus("Poor");
		if (poorDeployments.isEmpty()) {
			throw new Exception("No employees found with Poor status");
		}
		return poorDeployments;
	}

	@Override
	public List<Deployment> getGoodEmployees() throws Exception {
		List<Deployment> goodDeployments = deploymentRepository.findByDeploymentStatus("Good");
		if (goodDeployments.isEmpty()) {
			throw new Exception("No employees found with Good status");
		}
		return goodDeployments;
	}

	@Override
	public List<Employee> getEmployeesByRoleAndStatus(String roleName, String status) {
		return employeeRepository.findByRoleAndStatus(roleName, status);
	}

	@Override
	public List<Employee> getEmployeesByRole(String role) {
		return employeeRepository.findByRoles_RoleName(role);
	}

	@Override
	public Bdm_Client sendDeployementmail(String employeeId, Bdm_Client bdm_Client) throws Exception {
		// Fetch the employee using the employeeId
		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new Exception("Employee ID not found"));

		// Fetch the Bdm_Client using the companyId
		Bdm_Client bdm = bdm_Client_Repository.findById(bdm_Client.getCompanyId())
				.orElseThrow(() -> new Exception("BDM Client not found"));

		// Add the employee to the BDM client's employee set
		bdm.getEmployees().add(employee);

		// Add the BDM client to the employee's bdmClients set (for bidirectional
		// update)
		employee.getBdmClients().add(bdm);

		// Save the updated BDM client back to the repository
		bdm_Client_Repository.save(bdm);

		// Also save the employee back to its repository to reflect the bidirectional
		// relationship
		employeeRepository.save(employee);

		// Optionally, send the deployment email to the employee
		// emailService.sendDeploymentEmail(employee, bdm);

		return bdm;
	}

	@Override
	public Bdm_Client addEmployeeToClient(int companyId, String employeeId) throws Exception {
		// Fetch the employee by employeeId
		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new Exception("Employee ID not found"));

		// Fetch the BDM client by companyId
		Bdm_Client bdmClient = bdm_Client_Repository.findById(companyId)
				.orElseThrow(() -> new Exception("Company ID not found"));

		// Add the employee to the BDM client's employee set
		bdmClient.getEmployees().add(employee);

		// Also, add the BDM client to the employee's BDM clients set
		employee.getBdmClients().add(bdmClient);

		// Save the updated employee and BDM client
		employeeRepository.save(employee);
		bdm_Client_Repository.save(bdmClient);

		// Send email to the employee with client details
		emailUtil.candidatesDetailsMail(bdmClient, employee.getEmployeeEmail());

		return bdmClient;
	}

	@Override

	public List<Employee> getAllTestersInBdm() {
		return employeeRepository.findByRoleName("Tester");
	}

	@Override
	public List<Employee> getAllDevelopersInBdm() {
		return employeeRepository.findByRoleName("Developer");
	}

	@Override
	public DeploymentStatus saveDeploymentStatus(DeploymentStatus deploymentStatus) {
		return deplomentStatusRepository.save(deploymentStatus);
	}

	@Override
	public void saveDeploymentStatuses(List<DeploymentStatus> statuses) {
		deplomentStatusRepository.saveAll(statuses); // Save all DeploymentStatus entities
	}

	// Fetch employees by role and experience
	@Override
	public List<Employee> getEmployeesByRoleAndExperience(String role, String experience) {
		return employeeRepository.findByRoleAndExperience(role, experience);
	}

	// Fetch employees by role, status, and experience
	@Override
	public List<Employee> getEmployeesByRoleStatusAndExperience(String role, String status, String experience) {
		return employeeRepository.findByRoleStatusAndExperience(role, status, experience);
	}

	// Fetch employee name by employee ID
	public String getEmployeeNameById(String employeeId) {
		// Use the employeeRepository to find the employee by ID
		Optional<Employee> employeeOpt = employeeRepository.findById(employeeId);
		return employeeOpt.map(employee -> employee.getFirstName() + " " + employee.getLastName())
				.orElse("Unknown Employee");
	}

	// Fetch referenceEmail by Client ID
	public String getReferenceEmailByClientId(Integer clientId) {
		Optional<Bdm_Client> clientOptional = bdm_Client_Repository.findById(clientId);
		return clientOptional.map(client -> client.getReferencePersonEmail()).orElse(null);
	}

	// Fetch the reference person's name based on clientId
	private String getReferencePersonNameByClientId(Integer clientId) {
		Optional<Bdm_Client> clientOptional = bdm_Client_Repository.findById(clientId);
		return clientOptional.map(client -> client.getReferencePerson()).orElse(null);
	}

	@Override
	public String sendEmail(EmailData emailData) {
		try {

			// Check for missing required fields
			if (emailData.getSubject() == null || emailData.getSubject().isEmpty()) {
				throw new IllegalArgumentException("Subject is required");
			}
			if (emailData.getBody() == null || emailData.getBody().isEmpty()) {
				throw new IllegalArgumentException("Body is required");
			}
			if (emailData.getClientId() == null) {
				throw new IllegalArgumentException("Client ID is required");
			}

			// Retrieve the reference person's name and email using the clientId
			String referencePersonName = getReferencePersonNameByClientId(emailData.getClientId());
			String recipientEmail = getReferenceEmailByClientId(emailData.getClientId());

			if (referencePersonName == null || referencePersonName.isEmpty()) {
				throw new IllegalArgumentException(
						"Reference person name not found for client ID: " + emailData.getClientId());
			}
			if (recipientEmail == null || recipientEmail.isEmpty()) {
				throw new IllegalArgumentException(
						"Reference email not found for client ID: " + emailData.getClientId());
			}

			// Prepare employee details in the required format
			StringBuilder employeeDetails = new StringBuilder();
			for (String employeeId : emailData.getEmployeeIds()) {
				String employeeName = getEmployeeNameById(employeeId);
				employeeDetails.append("Name: ").append(employeeName).append("\n");

			}

			// Combine the email body with employee details in plain text format
			StringBuilder emailBody = new StringBuilder();
			emailBody.append("Dear ").append(referencePersonName).append(",\n\n").append(emailData.getBody())
					.append("\n\n").append("Employee Details:\n").append(employeeDetails.toString()).append("\n\n")
					.append("Best regards,\n").append("The W3 Softech Team");

			// MimeMessageHelper to send the email
			MimeMessageHelper messageHelper = new MimeMessageHelper(javaMailSender.createMimeMessage(), true);
			messageHelper.setTo(recipientEmail);
			messageHelper.setSubject(emailData.getSubject());
//            messageHelper.setText(emailBody,true);
			messageHelper.setText(emailBody.toString());

			// Sending the email
			javaMailSender.send(messageHelper.getMimeMessage());
			return "Email sent successfully";
		} catch (MessagingException e) {
			e.printStackTrace();
			return "Error sending email: MessagingException";
		} catch (IllegalArgumentException e) {
			e.printStackTrace();
			return "Error sending email: Missing required field";
		} catch (Exception e) {
			e.printStackTrace();
			return "Error sending email: General error";
		}
	}

	@Override
	public List<DeploymentStatus> getDeploymentStatusByRole(String role) {
		return deplomentStatusRepository.findByRole(role);
	}

	@Override
	public DeploymentStatus editDeploymentStatus(DeploymentStatus deploymentStatus) {

		return deplomentStatusRepository.save(deploymentStatus);
	}

	@Override
	public void deleteDeploymentStatus(Long deploymentId) {
		// First, check if the deploymentId exists in the database
		DeploymentStatus deploymentStatus = deplomentStatusRepository.findById(deploymentId)
				.orElseThrow(() -> new RuntimeException("Deployment status not found for ID: " + deploymentId));

		// If it exists, delete the DeploymentStatus record
		deplomentStatusRepository.delete(deploymentStatus);
	}

	@Override
	public RejectedCandidates saveRejectedCandidate(RejectedCandidates rejectedCandidate) {
		return rejectedCandidatesRepository.save(rejectedCandidate);
	}

	@Override
	public DeployedCandidates saveDeployedCandidate(DeployedCandidates deployedCandidate) {
		return deployedCandidatesRepository.save(deployedCandidate);
	}

	// Method to get rejected candidates by role
	@Override
	public List<RejectedCandidates> getRejectedCandidatesByRole(String role) {
		return rejectedCandidatesRepository.findByRole(role);
	}

	@Override
	// Service method to delete a rejected candidate by rejectionId
	public boolean deleteRejectedCandidate(int rejectionId) {
		Optional<RejectedCandidates> rejectedCandidate = rejectedCandidatesRepository.findById(rejectionId);
		if (rejectedCandidate.isPresent()) {
			rejectedCandidatesRepository.deleteById(rejectionId); // Delete the rejected candidate
			return true;
		} else {
			return false; // Candidate not found
		}
	}

	@Override
	// Fetch deployed candidates by role
	public List<DeployedCandidates> getDeployedCandidatesByRole(String role) {
		return deployedCandidatesRepository.findByRole(role);
	}

	@Override
	public void deleteDeployedCandidate(Long deployedId) {
		if (deployedCandidatesRepository.existsById(deployedId)) {
			deployedCandidatesRepository.deleteById(deployedId);
		} else {
			throw new RuntimeException("Deployed candidate not found with id " + deployedId);
		}
	}


	@Override
	public Employee getEmployeeById(String employeeId) { // Change Long to String
		// Fetch the employee by ID, throw exception if not found
		return employeeRepository.findById(employeeId)
				.orElseThrow(() -> new RuntimeException("Employee not found with id " + employeeId));
	}

	@Override
	public void updateDateOfJoin(Long deployedId, Date dateOfJoin) {
		// Update the dateOfJoin in the deployed_candidates table using the deployedId
		DeployedCandidates deployedCandidate = deployedCandidatesRepository.findById(deployedId).orElseThrow();
		deployedCandidate.setDateOfJoin(dateOfJoin);
		deployedCandidatesRepository.save(deployedCandidate);
	}

    @Override
    public List<Leave> getLeavesByEmployeeId(String employeeId) {
        return leaveRepository.findByEmployee_EmployeeId(employeeId);
    }

  

    @Override
    public List<Map<String, Object>> getDeploymentDataByRole(String role) {
        // Fetch deployment data by role
        List<Object[]> data = deplomentStatusRepository.findByRole1(role);
        

        // Group by clientName only
        Map<String, List<Object[]>> groupedData = data.stream()
            .collect(Collectors.groupingBy(
                obj -> obj[1].toString() // clientName
            ));

        // Format the grouped data into the desired response structure
        List<Map<String, Object>> response = new ArrayList<>();
        for (String clientName : groupedData.keySet()) {
            Map<String, Object> clientData = new HashMap<>();
            clientData.put("clientName", clientName);

            List<Map<String, Object>> employees = groupedData.get(clientName).stream()
                .map(obj -> {
                    Map<String, Object> employee = new HashMap<>();
                    employee.put("employeeName", obj[3].toString()); // employeeName
                    employee.put("interviewStatus", obj[4].toString()); // interviewStatus
                    // Update the index based on actual position of interviewDate
                    employee.put("interviewDate", obj[5] != null ? obj[5].toString() : "N/A"); // interviewDate
                    return employee;
                }).collect(Collectors.toList());

            clientData.put("employees", employees);
            response.add(clientData);
        }

        return response;
    }
    
    @Transactional
    public void assignCompanyToInterviews() {
        List<Rms_Interview> interviews = rms_Interview_Repository.findAll();
        List<Bdm_Client> clients = bdm_Client_Repository.findAll();

        for (Rms_Interview interview : interviews) {
            String referenceName = interview.getReference(); // e.g., 'sri', 'dhana'

            for (Bdm_Client client : clients) {
                if (client.getEmployee() != null &&
                    client.getEmployee().stream().anyMatch(e -> e.trim().equalsIgnoreCase(referenceName.trim()))) {

                    interview.setBdmClient(client);
                    rms_Interview_Repository.save(interview); // updates company_id
                    break;
                }
            }
        }

        System.out.println("✅ All interviews updated with matching company_id");
    }



}
