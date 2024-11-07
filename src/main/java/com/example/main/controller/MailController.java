package com.example.main.controller;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.main.dto.EmailConfirmationDto;
import com.example.main.emailUtil.MailService;

@RestController
public class MailController {

    @Autowired
    private MailService mailService;

    @PostMapping("/sendMailConfirmation")
    public String sendConfirmationEmail(@RequestBody EmailConfirmationDto emailRequest) {
        String recipientEmail = emailRequest.getRecipientEmail();
        String employeeName = emailRequest.getEmployeeName();
        
        mailService.sendConfirmationEmail(recipientEmail, employeeName);
        return "Confirmation email sent successfully!";
    }
}

