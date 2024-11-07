package com.example.main.serviceImplementation;



import com.example.main.entity.Applicant;
import com.example.main.repository.ApplicantRepository;
import com.example.main.service.ApplicantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class ApplicantServiceImpl implements ApplicantService {

    @Autowired
    private ApplicantRepository applicantRepository;

    @Override
    public Applicant saveApplicant(Applicant applicant, MultipartFile degreeCertificate, MultipartFile twelthCertificate,
                                   MultipartFile tenthCertificate, MultipartFile aadhaar, MultipartFile pan) throws IOException {
        // Set the document data
        applicant.setDegreeCertificate(degreeCertificate.getBytes());
        applicant.setTwelthCertificate(twelthCertificate.getBytes());
        applicant.setTenthCertificate(tenthCertificate.getBytes());
        applicant.setAadhaar(aadhaar.getBytes());
        applicant.setPan(pan.getBytes());

        // Save to database
        return applicantRepository.save(applicant);
    }

    @Override
    public Applicant getApplicantById(Long id) {
        return applicantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Applicant not found with ID: " + id));
    }
	@Override
	public byte[] getPhotoBytesByEmail(byte[] files) throws IOException {
		// Fetch the user entity by email
//		User user = repo.findByEmail(email);
//		if (user == null) {
//			throw new IllegalArgumentException("User with email " + email + " does not exist.");
//		}
//
//		// Get the image path from the user object
//		String imagePath = user.getImagePath();
//		if (imagePath == null || imagePath.isEmpty()) {
//			throw new IllegalArgumentException("User with email " + email + " does not have a photo.");
//		}
//
//		// Read the photo bytes from the file
//		Path photoPath = Paths.get(imagePath);
//		return Files.readAllBytes(photoPath);
		return null;
	}
}

