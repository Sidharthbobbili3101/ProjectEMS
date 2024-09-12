package com.example.main.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.main.entity.Bdm_Client;
import com.example.main.service.BdmService;

@RestController
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class BdmController {
	
	@Autowired
	private BdmService bdmService;
	
	@PostMapping("/createClient")
    public ResponseEntity<Bdm_Client> createClient(@RequestBody Bdm_Client client) {
    	Bdm_Client savedClient = bdmService.saveClient(client);
        return ResponseEntity.ok(savedClient);
    }
    
    @CrossOrigin(origins = "http://localhost:60003")
	@PreAuthorize("hasRole('BDM')")
	@GetMapping("/getClientDetails/{companyId}")
	public ResponseEntity<Bdm_Client> getClientDetails(@PathVariable String companyId) throws Exception {
		Bdm_Client clientDetails = bdmService.getClientDetails(companyId);
		return ResponseEntity.ok(clientDetails);
	}

	@CrossOrigin(origins = "http://localhost:60003")
	@PreAuthorize("hasRole('BDM')")
	@PutMapping("/updateClientDetails/{companyId}")
	public ResponseEntity<Bdm_Client> updateClientDetails(@PathVariable String companyId,
			@RequestBody Bdm_Client bdm_Client) throws Exception {
		Bdm_Client updateClientDetails = bdmService.updateClientDetails(companyId, bdm_Client);
		return ResponseEntity.ok(updateClientDetails);
	}
}
