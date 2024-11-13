package com.example.main.emailUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {

	
    @Autowired
    private JavaMailSender mailSender;

    public void sendConfirmationEmail(String recipientEmail, String employeeName) {
        String googleFormUrl = "https://w3-ems-3179ca6e6a03.herokuapp.com/#/document-verification-form";
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(recipientEmail);
        message.setSubject("Immediate Action Required: Document Verification Process");
        message.setText("Dear "+employeeName+",\n\nPlease complete the document verification by filling out the following form:\n\n"
                        + googleFormUrl + "\r\n"
                        +"Please submit all required documents within 7 days from the date of this email to complete the verification process for your job application. Ensure that each document is correctly uploaded to avoid delays.\r\n"
                        + "\r\n"
                        + "After submitting, check your email regularly for further updates and instructions from our team."
                        + "\n\nThank you."
                        + "\r\n"+ "\r\n"
    	        		
	        		+ "\r\n"
	        		+ "Warm regards,\r\n"
	        		+ "Hr\r\n"
	        		+ "W3Softech");
        mailSender.send(message);
    }
}
