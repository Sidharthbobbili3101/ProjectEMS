package com.example.main.service;

import java.sql.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.example.main.entity.Bdm_Client;
import com.example.main.entity.DeployedCandidates;
import com.example.main.entity.Deployment;
import com.example.main.entity.DeploymentStatus;
import com.example.main.entity.EmailData;
import com.example.main.entity.Employee;
import com.example.main.entity.Leave;
import com.example.main.entity.RejectedCandidates;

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

	public List<DeploymentStatus> getDeploymentStatusByRole(String role);

	public DeploymentStatus editDeploymentStatus(DeploymentStatus deploymentStatus);

	public void deleteDeploymentStatus(Long deploymentId);

	public RejectedCandidates saveRejectedCandidate(RejectedCandidates rejectedCandidate);

	public DeployedCandidates saveDeployedCandidate(DeployedCandidates deployedCandidate);

	public List<RejectedCandidates> getRejectedCandidatesByRole(String role);

	public boolean deleteRejectedCandidate(int rejectionId);

	public List<DeployedCandidates> getDeployedCandidatesByRole(String role);

	public void deleteDeployedCandidate(Long deployedId);

	public Employee getEmployeeById(String employeeId);

	public void updateDateOfJoin(Long deployedId, Date dateOfJoin);

	List<Leave> getLeavesByEmployeeId(String employeeId);

	List<Map<String, Object>> getDeploymentDataByRole(String role);
	
	public void assignCompanyToInterviews();

}
