package com.example.main.emailUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class RejectionMail {
	 @Autowired
	    private JavaMailSender mailSender;

	    public void sendRejectionEmail(String recipientEmail, String employeeName) {
//	        String googleFormUrl = "https://forms.gle/1UzyomyzVZZ7uiyGA";
	        SimpleMailMessage message = new SimpleMailMessage();
	        message.setTo(recipientEmail);
	        message.setSubject("Update on Your Application");
	        message.setText
//	        ("Dear "+employeeName+",\n\nPlease complete the document verification by filling out the following form:\n\n"
//	                        + googleFormUrl
//	                        + "\n\nThank you.");
	        (
	        		
	        		 "Dear "+employeeName+" ,\r\n"
	        		+ "\r\n"
	        		+ "Thank you for taking the time to interview with us and for your interest in joining W3Softech. We appreciate the effort you put into the application process and the opportunity to learn more about your skills and experiences.\r\n"
	        		+ "\r\n"
	        		+ "After careful consideration, we have decided to move forward with other candidates for the position. This decision was challenging, as we received many highly qualified applications, and yours was certainly among them.\r\n"
	        		+ "\r\n"
	        		+ "We encourage you to apply for future openings that align with your skills and experience. We wish you the best of luck in your job search and in all your future endeavors.\r\n"
	        		+ "\r\n"
	        		
	        		+ "\r\n"
	        		+ "Warm regards,\r\n"
	        		+ "Hr\r\n"
	        		+ "W3Softech");
	        mailSender.send(message);
	    }
	}
