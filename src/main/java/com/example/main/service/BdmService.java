package com.example.main.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.example.main.entity.Bdm_Client;
import com.example.main.entity.Deployment;
import com.example.main.entity.DeploymentStatus;
import com.example.main.entity.EmailData;
import com.example.main.entity.Employee;

public interface BdmService {

	Bdm_Client saveClient(Bdm_Client client);

	List<Bdm_Client> getAllClient();

	public Bdm_Client getClientDetails(int companyId) throws Exception;

	public Bdm_Client updateClientDetails(int companyId, Bdm_Client bdm_Client) throws Exception;

	public String deleteClient(int companyId);

	List<Deployment> getAverageEmployees() throws Exception;

	List<Deployment> getPoorEmployees() throws Exception;

	List<Deployment> getGoodEmployees() throws Exception;

	List<Employee> getEmployeesByRoleAndStatus(String roleName, String status);

//    void sendClientDetailsEmail(Bdm_Client client, String recipientEmail) throws Exception;

	Bdm_Client sendDeployementmail(String employeeId, Bdm_Client bdm_Client) throws Exception;

	Bdm_Client addEmployeeToClient(int companyId, String employeeId) throws Exception;

	List<Employee> getAllTestersInBdm();

	List<Employee> getAllDevelopersInBdm();

	List<Employee> getEmployeesByRole(String role);

	DeploymentStatus saveDeploymentStatus(DeploymentStatus deploymentStatus);

//	List<DeploymentStatus> saveDeploymentStatuses(List<DeploymentStatus> deploymentStatuses);

	public void saveDeploymentStatuses(List<DeploymentStatus> statuses);

	public List<Employee> getEmployeesByRoleAndExperience(String role, String experience);

	public List<Employee> getEmployeesByRoleStatusAndExperience(String role, String status, String experience);

	public String sendEmail(EmailData emailData);

}
