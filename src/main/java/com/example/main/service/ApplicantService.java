package com.example.main.service;

import com.example.main.entity.Applicant;

import java.io.IOException;

import org.springframework.web.multipart.MultipartFile;

public interface ApplicantService {
    Applicant saveApplicant(Applicant applicant, MultipartFile degreeCertificate, MultipartFile twelthCertificate,
                            MultipartFile tenthCertificate, MultipartFile aadhaar, MultipartFile pan) throws Exception;
    Applicant getApplicantById(Long id);
    public byte[] getPhotoBytesByEmail(byte[] files) throws IOException ;
}
