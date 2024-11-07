package com.example.main.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.main.entity.DocumentVerification;
import com.example.main.repository.DocumentVerificationRepository;

@Service
public class DocumentVerificationService {

    @Autowired
    private DocumentVerificationRepository documentVerificationRepository;

    private static final String UPLOAD_DIR = "uploads/";

    public DocumentVerification saveDocumentVerification(DocumentVerification documentVerification,
                                                         MultipartFile degreeCertificate,
                                                         MultipartFile twelfthCertificate,
                                                         MultipartFile tenthCertificate,
                                                         MultipartFile aadhaar,
                                                         MultipartFile pan) throws IOException {

        if (degreeCertificate != null && !degreeCertificate.isEmpty()) {
            documentVerification.setDegreeCertificatePath(saveFile(degreeCertificate));
        }
        if (twelfthCertificate != null && !twelfthCertificate.isEmpty()) {
            documentVerification.setTwelfthCertificatePath(saveFile(twelfthCertificate));
        }
        if (tenthCertificate != null && !tenthCertificate.isEmpty()) {
            documentVerification.setTenthCertificatePath(saveFile(tenthCertificate));
        }
        if (aadhaar != null && !aadhaar.isEmpty()) {
            documentVerification.setAadhaarPath(saveFile(aadhaar));
        }
        if (pan != null && !pan.isEmpty()) {
            documentVerification.setPanPath(saveFile(pan));
        }

        return documentVerificationRepository.save(documentVerification);
    }

    private String saveFile(MultipartFile file) throws IOException {
        String filePath = UPLOAD_DIR + file.getOriginalFilename();
        Files.copy(file.getInputStream(), Paths.get(filePath), StandardCopyOption.REPLACE_EXISTING);
        return filePath;
    }
}
