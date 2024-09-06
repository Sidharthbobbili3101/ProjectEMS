package com.example.main.serviceImplementation;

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

}
