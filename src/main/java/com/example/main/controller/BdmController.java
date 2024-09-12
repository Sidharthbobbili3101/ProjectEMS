package com.example.main.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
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
}
