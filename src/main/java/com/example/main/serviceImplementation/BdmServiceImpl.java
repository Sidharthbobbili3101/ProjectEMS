package com.example.main.serviceImplementation;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.main.entity.Bdm_Client;
import com.example.main.entity.Deployment;
import com.example.main.entity.Employee;
import com.example.main.entity.Role;
import com.example.main.repository.Bdm_Client_Repository;
import com.example.main.repository.DeploymentRepository;
import com.example.main.repository.EmployeeRepository;
import com.example.main.repository.RoleRepository;
import com.example.main.service.BdmService;

@Service
public class BdmServiceImpl implements BdmService {

	@Autowired
	private Bdm_Client_Repository bdm_Client_Repository;

	@Autowired
	private DeploymentRepository deploymentRepository;

	@Autowired
	private EmployeeRepository employeeRepository;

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
		updateClient.setPortalLink(bdm_Client.getPortalLink());
		updateClient.setCompanyLink(bdm_Client.getCompanyLink());
		updateClient.setExperience(bdm_Client.getExperience());
		updateClient.setJobDescription(bdm_Client.getJobDescription());
		updateClient.setContactNumber(bdm_Client.getContactNumber());
		updateClient.setLocation(bdm_Client.getLocation());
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

}
