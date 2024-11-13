package com.example.main.emailUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class ReconfirmDocumentsMail {

    @Autowired
    private JavaMailSender mailSender;

    public void sendReconfirmationEmail(String recipientEmail, String firstName, String lastName, String status, String uncheckedList) {
        String googleFormUrl = "https://w3-ems-3179ca6e6a03.herokuapp.com/#/document-verification-form";
        
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(recipientEmail);
        message.setSubject("Immediate Action Required: Document Re-Confirmation");

        // Custom message based on unchecked documents
        message.setText("Dear " + firstName + " " + lastName + ",\n\n" +
                        "Please re-check the following documents (" + uncheckedList + 
                        ") and complete the document verification by filling out the following form again:\n\n" +
                        googleFormUrl + "\n\n" +
                        "Please submit all required documents within 7 days from the date of this email to complete the verification process for your job application. " +
                        "Ensure that each document is correctly uploaded to avoid delays.\n\n" +
                        "After submitting, check your email regularly for further updates and instructions from our team.\n\n" +
                        "Thank you.\n\nWarm regards,\nHR\nW3Softech");

        mailSender.send(message);
    }
}
