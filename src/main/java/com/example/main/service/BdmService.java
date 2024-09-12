package com.example.main.service;

import com.example.main.entity.Bdm_Client;

public interface BdmService {

	Bdm_Client saveClient(Bdm_Client client);

	public Bdm_Client getClientDetails(String companyId) throws Exception;

	public Bdm_Client updateClientDetails(String companyId, Bdm_Client bdm_Client) throws Exception;
}
