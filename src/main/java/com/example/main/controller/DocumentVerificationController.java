package com.example.main.controller;
import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.main.entity.DocumentVerification;
import com.example.main.service.DocumentVerificationService;

@RestController
@RequestMapping("/api/applicants")
public class DocumentVerificationController {

    @Autowired
    private DocumentVerificationService documentVerificationService;

    @PostMapping
    public ResponseEntity<DocumentVerification> createDocumentVerification(
            @ModelAttribute DocumentVerification documentVerification,
            @RequestParam("degreeCertificate") MultipartFile degreeCertificate,
            @RequestParam("twelfthCertificate") MultipartFile twelfthCertificate,
            @RequestParam("tenthCertificate") MultipartFile tenthCertificate,
            @RequestParam("aadhaar") MultipartFile aadhaar,
            @RequestParam("pan") MultipartFile pan) {

        try {
            DocumentVerification savedDocumentVerification = documentVerificationService
                    .saveDocumentVerification(documentVerification, degreeCertificate, twelfthCertificate,
                            tenthCertificate, aadhaar, pan);
            return new ResponseEntity<>(savedDocumentVerification, HttpStatus.CREATED);
        } catch (IOException e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
