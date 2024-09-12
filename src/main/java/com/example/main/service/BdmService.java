package com.example.main.service;

import java.util.List;

import com.example.main.entity.Bdm_Client;
import com.example.main.entity.Deployment;

public interface BdmService {

	Bdm_Client saveClient(Bdm_Client client);

	List<Bdm_Client> getAllClient();
	
	public Bdm_Client getClientDetails(String companyId) throws Exception;

	public Bdm_Client updateClientDetails(String companyId, Bdm_Client bdm_Client) throws Exception;

	public String deleteClient(String companyId);
	
	List<Deployment> getGoodEmployees() throws Exception;

	List<Deployment> getAverageEmployees() throws Exception;

	List<Deployment> getPoorEmployees() throws Exception;


}
