package com.example.main.controller;


import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.main.entity.Applicant;
import com.example.main.service.ApplicantService;

@RestController
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class ApplicantController {

    @Autowired
    private ApplicantService applicantService;

    @PostMapping("/applicantForm")
    public ResponseEntity<Applicant> createApplicant(
            @RequestParam String firstName,
            @RequestParam String lastName,
            @RequestParam String email,
            @RequestParam String address,
            @RequestParam String phoneNumber,
            @RequestParam String collegeName,
            @RequestParam String fieldOfStudy,
            @RequestParam Double overallCgpa,
            @RequestParam("degreeCertificate") MultipartFile degreeCertificate,
            @RequestParam("twelthCertificate") MultipartFile twelthCertificate,
            @RequestParam("tenthCertificate") MultipartFile tenthCertificate,
            @RequestParam("aadhaar") MultipartFile aadhaar,
            @RequestParam("pan") MultipartFile pan) {

        try {
            Applicant applicant = new Applicant();
            applicant.setFirstName(firstName);
            applicant.setLastName(lastName);
            applicant.setEmail(email);
            applicant.setAddress(address);
            applicant.setPhoneNumber(phoneNumber);
            applicant.setCollegeName(collegeName);
            applicant.setFieldOfStudy(fieldOfStudy);
            applicant.setOverallCgpa(overallCgpa);

            Applicant savedApplicant = applicantService.saveApplicant(applicant, degreeCertificate, twelthCertificate,
                    tenthCertificate, aadhaar, pan);
            return new ResponseEntity<>(savedApplicant, HttpStatus.CREATED);

        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

//    @GetMapping("/{id}")
//    public ResponseEntity<Applicant> getApplicant(@PathVariable Long id) {
//        try {
//            Applicant applicant = applicantService.getApplicantById(id);
//            return new ResponseEntity<>(applicant, HttpStatus.OK);
//        } catch (RuntimeException e) {
//            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
//        }
//    }
    
    @GetMapping("/getApplicant/{id}")
    public ResponseEntity<?> getApplicant(@PathVariable Long id) {
        try {
            Applicant applicant = applicantService.getApplicantById(id);
            
            // Convert the byte[] fields to Base64 for JSON response
            Map<String, Object> response = new HashMap<>();
            response.put("id", applicant.getId());
            response.put("firstName", applicant.getFirstName());
            response.put("lastName", applicant.getLastName());
            response.put("email", applicant.getEmail());
            response.put("address", applicant.getAddress());
            response.put("phoneNumber", applicant.getPhoneNumber());
            response.put("collegeName", applicant.getCollegeName());
            response.put("fieldOfStudy", applicant.getFieldOfStudy());
            response.put("overallCgpa", applicant.getOverallCgpa());
            response.put("degreeCertificate", Base64.getEncoder().encodeToString(applicant.getDegreeCertificate()));
            response.put("twelthCertificate", Base64.getEncoder().encodeToString(applicant.getTwelthCertificate()));
            response.put("tenthCertificate", Base64.getEncoder().encodeToString(applicant.getTenthCertificate()));
            response.put("aadhaar", Base64.getEncoder().encodeToString(applicant.getAadhaar()));
            response.put("pan", Base64.getEncoder().encodeToString(applicant.getPan()));

            return new ResponseEntity<>(response, HttpStatus.OK);

        } catch (RuntimeException e) {
            return new ResponseEntity<>("Applicant not found", HttpStatus.NOT_FOUND);
        }
    }
    
    

}

