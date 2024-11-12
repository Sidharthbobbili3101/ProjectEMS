package com.example.main.emailUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class GenerateOfferLetterMail {

    @Autowired
    private JavaMailSender mailSender;

    public void sendOfferLetterEmail(String recipientEmail, String firstName, String lastName) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(recipientEmail);
        message.setSubject("Congratulations! Your Offer Letter");

        // Offer letter message
        message.setText("Dear " + firstName + " " + lastName + ",\n\n" +
                        "Congratulations! We are pleased to inform you that all your documents have been successfully verified, " +
                        "and you have been selected for the position.\n\n" +
                        "Please find your offer letter attached or follow the instructions sent by our HR department for further steps.\n\n" +
                        "We look forward to having you on our team!\n\n" +
                        "Warm regards,\nHR\nW3Softech");

        mailSender.send(message);
    }
}
