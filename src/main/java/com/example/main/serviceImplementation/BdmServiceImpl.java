package com.example.main.serviceImplementation;

import java.util.List;
import java.util.NoSuchElementException;

import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.main.emailUtil.EmailUtil;
import com.example.main.entity.Bdm_Client;
import com.example.main.entity.Deployment;
import com.example.main.entity.DeploymentStatus;
import com.example.main.entity.Employee;

import com.example.main.entity.Role;
import com.example.main.repository.Bdm_Client_Repository;
import com.example.main.repository.DeploymentRepository;
import com.example.main.repository.DepolymentStatusRepository;
import com.example.main.repository.EmployeeRepository;
import com.example.main.repository.RoleRepository;

import com.example.main.service.BdmService;

@Service
public class BdmServiceImpl implements BdmService {

	@Autowired
	private Bdm_Client_Repository bdm_Client_Repository;

	@Autowired
	private EmployeeRepository employeeRepository;

	@Autowired
	private EmailUtil emailUtil;

	@Autowired
	private DeploymentRepository deploymentRepository;

	@Autowired
	private DepolymentStatusRepository deplomentStatusRepository;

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
//		updateClient.setPortalLink(bdm_Client.getPortalLink());
		updateClient.setCompanyLink(bdm_Client.getCompanyLink());

//		updateClient.setCompanyEmail(bdm_Client.getCompanyEmail());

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
		  deplomentStatusRepository.saveAll(statuses);  // Save all DeploymentStatus entities
	    }
	
	


	
	
}
