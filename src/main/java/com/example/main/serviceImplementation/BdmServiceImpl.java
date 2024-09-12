package com.example.main.serviceImplementation;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.main.entity.Bdm_Client;
import com.example.main.repository.Bdm_Client_Repository;
import com.example.main.service.BdmService;

@Service
public class BdmServiceImpl implements BdmService{

	@Autowired
	private Bdm_Client_Repository bdm_Client_Repository;
	
	@Override
	public Bdm_Client saveClient(Bdm_Client client) {
		return bdm_Client_Repository.save(client);
	}
	

	@Override
	public Bdm_Client getClientDetails(String companyId) throws Exception {

		Bdm_Client getClient = bdm_Client_Repository.findById(companyId)
				.orElseThrow(() -> new Exception(" This Employee ID " + companyId + " not found"));
		return getClient;
	}

	@Override
	public Bdm_Client updateClientDetails(String companyId, Bdm_Client bdm_Client) throws Exception {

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



	
    public String deleteClient(String companyId) {
        try {
            Bdm_Client d1 = bdm_Client_Repository.findById(companyId)
                    .orElseThrow(() -> new NoSuchElementException("Client with ID " + companyId + " not found"));
            bdm_Client_Repository.delete(d1);
            return "Client Deleted Successfully";
        } catch (NoSuchElementException e) {
            return e.getMessage();
        }
    }
}
