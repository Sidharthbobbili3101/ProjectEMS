package com.example.main.emailUtil;

import java.io.UnsupportedEncodingException;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import jakarta.mail.MessagingException;
import com.example.main.entity.Bdm_Client;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Component
public class EmailUtil {
	@Autowired
	private JavaMailSender javaMailSender;

	public void sendMail(String employeeId, String firstName, String lastName, String webMail, String webMailPassword,
			String roles, long phoneNumber, String dateOfJoin, String employeePassword, String employeeEmail)
			throws Exception {
		MimeMessage mimeMessage = javaMailSender.createMimeMessage();
		MimeMessageHelper mn = new MimeMessageHelper(mimeMessage);
		mn.setFrom("sricharan824@gmail.com", "W3softech");
		mn.setTo(employeeEmail);
		mn.setSubject("Welcome On Board");
		String body = String.format("<html>" + "<body>" + "<h1>Welcome On Board </h1>"
				+ "<p>We are thrilled to have you join our team. Below are your account details:</p>"
				+ "<p><strong>Employee ID: " + employeeId + "</strong></p>" + "<p><strong>Name : " + firstName + " "
				+ lastName + "</strong></p>" + "<p><strong>Web Mail: " + webMail + "</strong></p>"
				+ "<p><strong>Web Mail Password: " + webMailPassword + "</strong></p>" + "<p><strong>Role: " + roles
				+ "</strong></p>" + "<p><strong>Phone Number: " + phoneNumber + "<p><strong>Date of Join: " + dateOfJoin
				+ "</strong></p>" + "<p><strong>Employee Email: " + employeeEmail + "</strong></p>"
				+ "<p><strong>Employee Password: " + employeePassword + "</strong></p>"
				+ "<p>Please keep this information secure and do not share it with anyone.</p>" + "<p>Best regards,</p>"
				+ "<p>The W3 Softech Team</p>" + "</body>" + "</html>");

		mn.setText(body, true);
		javaMailSender.send(mimeMessage);
	}

	public void sendInterviewEmail(String employeeName, String employeeEmail, String teamLeadName,
			LocalDateTime interviewDateTime, String interviewLocation,String jobRole,String interviewMode) throws Exception {
		MimeMessage mimeMessage = javaMailSender.createMimeMessage();
		MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage);

// Setting up email details
		mimeMessageHelper.setFrom("sricharan824@gmail.com", "W3softech");
		mimeMessageHelper.setTo(employeeEmail);
		mimeMessageHelper.setSubject("Interview Scheduled: " + interviewDateTime);

		String body = String.format(
			    "<html>" +
			        "<body style=\"font-family:Arial, sans-serif;\">" +
			            "<h1 style=\"color:#333;\">Interview Scheduled</h1>" +
			            "<p>Dear %s,</p>" +
			            "<p>We are pleased to inform you that your interview for the position of <strong>%s</strong> has been scheduled with our team member, <strong>%s</strong>.</p>" +
			            "<p><strong>Interview Details:</strong></p>" +
			            "<ul>" +
			            "<li><strong>Interview Mode:</strong> %s</li>" +
			            "<li><strong>Date and Time:</strong> %s</li>" +
			                "<li><strong>Meeting link:</strong> %s (join the meet 10 minutes prior)</li>" +
			            "</ul>" +
			            "<p>We look forward to meeting you and learning more about your qualifications.</p>" +
			            "<p>Warm regards,</p>" +
			            "<p><strong>The W3 Softech Team</strong></p>" +
			        "</body>" +
			    "</html>",
			    employeeName, jobRole, teamLeadName,interviewMode, interviewDateTime.toString(), interviewLocation);

		mimeMessageHelper.setText(body, true); // Enable HTML formatting in the email
		javaMailSender.send(mimeMessage);
	}
	//offline interview mail
	
	public void sendOfflineInterviewEmail(String employeeName, String employeeEmail, String teamLeadName,
			LocalDateTime interviewDateTime, String interviewLocation,String jobRole,String interviewMode) throws Exception {
		MimeMessage mimeMessage = javaMailSender.createMimeMessage();
		MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage);

// Setting up email details
		mimeMessageHelper.setFrom("sricharan824@gmail.com", "W3softech");
		mimeMessageHelper.setTo(employeeEmail);
		mimeMessageHelper.setSubject("Interview Scheduled: " + interviewDateTime);

		String body = String.format(
			    "<html>" +
			        "<body style=\"font-family:Arial, sans-serif;\">" +
			            "<h1 style=\"color:#333;\">Interview Scheduled</h1>" +
			            "<p>Dear %s,</p>" +
			            "<p>We are pleased to inform you that your interview for the position of <strong>%s</strong> has been scheduled with our team member, <strong>%s</strong>.</p>" +
			            "<p><strong>Interview Details:</strong></p>" +
			            "<ul>" +
			            "<li><strong>Interview Mode:</strong> %s</li>" +
			            "<li><strong>Date and Time:</strong> %s</li>" +
			                "<li><strong>Venue:</strong>  7th Floor - 7c, vaishnavi's cynosure, P Janardhan Reddy Nagar, Gachibowli, Hyderabad, Telangana 500032</li>" +
			            "</ul>" +
			            "<p>We look forward to meeting you and learning more about your qualifications.</p>" +
			            "<p>Warm regards,</p>" +
			            "<p><strong>The W3 Softech Team</strong></p>" +
			        "</body>" +
			    "</html>",
			    employeeName, jobRole, teamLeadName,interviewMode, interviewDateTime.toString());

		mimeMessageHelper.setText(body, true); // Enable HTML formatting in the email
		javaMailSender.send(mimeMessage);
	}

//	public void clientDetailsMail(Bdm_Client client, String recipientEmail) throws Exception {
//		MimeMessage mimeMessage = javaMailSender.createMimeMessage();
//		MimeMessageHelper mn = new MimeMessageHelper(mimeMessage, "UTF-8");
//
//		mn.setFrom("sricharan824@gmail.com", "W3softech");
////		mn.setTo(recipientEmail);
//		mn.setTo(client.getReferencePersonEmail());
//		mn.setSubject("Client Details: " + client.getCompanyName());
//		String[] email = { "puttasachin6@gmail.com", client.getReferencePersonEmail() };
//
//		// Add CC recipients
////		mn.setCc("hr@w3softech.com");
////		mn.setCc(email);
//		String body = String.format("<html><body>" + "<h1>Client Details</h1>" + "<p>Dear Partner,</p>"
//				+ "<p>We are pleased to share the details of one of our esteemed clients. Below are the client details:</p>"
//				+ "<p><strong>Company Name:</strong> %s</p>" + "<p><strong>Company Strength:</strong> %s</p>"
//				+ "<p><strong>Company Role:</strong> %s</p>"
//				+ "<p><strong>Reference Person:</strong> <a href='%s'>%s</a></p>"
//				+ "<p><strong>Company Link:</strong> <a href='%s'>%s</a></p>"
//				+ "<p><strong>Experience Required:</strong> %s</p>" + "<p><strong>Job Description:</strong> %s</p>"
//				+ "<p><strong>Contact Number:</strong> %s</p>" + "<p><strong>Location:</strong> %s</p>"
//				+ "<p>For further inquiries, feel free to reach out.</p>" + "<p>Best regards,</p>"
//				+ "<p>The W3 Softech Team</p>" + "</body></html>", client.getCompanyName(), client.getCompanyStrength(),
//				client.getCompanyRole(), client.getReferencePerson(), client.getReferencePerson(), client.getCompanyLink(),
//				client.getCompanyLink(), client.getExperience(), client.getJobDescription(), client.getContactNumber(),
//				client.getLocation());
//		mn.setText(body, true); 
//		javaMailSender.send(mimeMessage);
//	}

	public void candidatesDetailsMail(Bdm_Client client, String recipientEmail) throws Exception {
		MimeMessage mimeMessage = javaMailSender.createMimeMessage();
		MimeMessageHelper mn = new MimeMessageHelper(mimeMessage, "UTF-8");

		mn.setFrom("sricharan824@gmail.com", "W3softech");
		mn.setTo(client.getReferencePersonEmail());
		mn.setSubject(
				"Profiles for the Role | Software Test Engineer | 4+ years of Experience | W3SOFTECH INDIA PVT LTD");

		String body = String.format("<html><body>" + "<p>Dear %s,</p>"
				+ "<p>As discussed over the phone, I am sending you this email.</p>"
				+ "<p>Please find attached profiles for your reference as a Software Test Engineer with 4+ years of experience.</p>"
				+ "<p>Please let me know when the interview is scheduled.</p>" + "<br><p>Best regards,</p>"
				+ "<p>The W3 Softech Team</p>" + "</body></html>", client.getReferencePerson());

		mn.setText(body, true);
		javaMailSender.send(mimeMessage);
	}

//	public void sendEmail(String to, String subject, String message) {
//		SimpleMailMessage mailMessage = new SimpleMailMessage();
//		mailMessage.setTo(to);
//		mailMessage.setSubject(subject);
//		mailMessage.setText(message);
//		javaMailSender.send(mailMessage);
//	}

	public void sendRequestReplyMail(int ticketId, String subject, String employeeId, String recipientEmail,
			String replyMsg) throws MessagingException, UnsupportedEncodingException {

		MimeMessage mimeMessage = javaMailSender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");

		helper.setFrom("sricharan824@gmail.com", "W3softech");
		helper.setTo(recipientEmail);
		helper.setSubject("Reply to Your Support Ticket #" + ticketId);

		String body = String.format("<html><body>" + "<p>Dear %s,</p>"
				+ "<p>We have reviewed your support request with the following details:</p>"
				+ "<p><b>Ticket ID:</b> %d</p>" + "<p><b>Subject:</b> %s</p>" + "<p><b>Posted By:</b> %s</p>"
				+ "<p>Here is our response to your query:</p>"
				+ "<blockquote style='background: #f9f9f9; padding: 10px; border-left: 4px solid #ccc;'>%s</blockquote>"
				+ "<p>If you have any further questions, please do not hesitate to contact us.</p>"
				+ "<br><p>Best regards,</p>" + "<p>The W3 Softech Team</p>" + "</body></html>", recipientEmail,
				ticketId, subject, employeeId, replyMsg);

		helper.setText(body, true); // true to indicate HTML format
		javaMailSender.send(mimeMessage);
	}
	public void sendPayslipRejectionEmail(String employeeId, String recipientEmail, String replyMsg) 
            throws MessagingException, UnsupportedEncodingException {
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");
        helper.setFrom("sricharan824@gmail.com", "W3softech");
        helper.setTo(recipientEmail);
        helper.setSubject("Payslip Rejection");

        String body = String.format(
                "<html><body>" +
                        "<p>Dear Employee,</p>" +
                        "<p>We regret to inform you that your payslip has been rejected.</p>" +
                        "<p><b>Employee ID:</b> %s</p>" +
                        "<p><b>Note:</b></p>" +
                        "<blockquote style='background: #f9f9f9; padding: 10px; border-left: 4px solid #ccc;'>%s</blockquote>" +
                        "<br><p>Please contact HR if you have any questions or concerns regarding this matter.</p>" +
                        "<br><p>Best regards,</p>" +
                        "<p>Your Company HR Team</p>" +
                        "</body></html>",
                employeeId, replyMsg
        );

        helper.setText(body, true);
        javaMailSender.send(mimeMessage);
    }

    public void sendPayslipAcceptedEmail(String employeeId, String recipientEmail,String replyMsg) 
            throws MessagingException, UnsupportedEncodingException {
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");

        helper.setFrom("sricharan824@gmail.com", "W3softech");
        helper.setTo(recipientEmail);
        helper.setSubject("Payslip Generated");

        String body = String.format(
                "<html><body>" +
                        "<p>Dear Employee,</p>" +
                        "<p>This is to inform you that your payslip has been Generated.</p>" +
                        "<p><b>Employee ID:</b> %s</p>" +
                        "<p>Note: %s</p>"+
                        "<br><p>Best regards,</p>" +
                        "<p>Your Company HR Team </p>" +
                        "</body></html>",
                employeeId,replyMsg
        );

        helper.setText(body, true);
        javaMailSender.send(mimeMessage);
    }
    public void sendPayslipEmail(String employeeName, String employeeId, String recipientEmail, String month,
			double calculatedSalary, String payslipContent) throws MessagingException, UnsupportedEncodingException {

		MimeMessage mimeMessage = javaMailSender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");

		helper.setFrom("sricharan824@gmail.com", "W3softech");
		helper.setTo(recipientEmail);
		helper.setSubject("Payslip for " + month);

// Constructing email body
		String body = String.format("<html><body>" + "<p>Dear %s,</p>"
				+ "<p>Please find below your payslip details for the month of </p>"
				+ "<p><b>Employee ID:</b> %s</p>" + "<p><b>Payslip Details:</b></p>"
				+ "<blockquote style='background: #f9f9f9; padding: 10px; border-left: 4px solid #ccc;'>Approved</blockquote>"
				+ "<br><p>For more details, refer to the attached document or contact HR.</p>"
				+ "<br><p>Best regards,</p>" + "<p>HR W3Softech</p>" + "</body></html>", employeeName,
				employeeId);

		helper.setText(body, true); // true indicates HTML format
		javaMailSender.send(mimeMessage);
	}
    
    public void sendLeaveRequestAcceptedEmail(String employeeName, String employeeId,String EmployeeEmail, LocalDate startDate, LocalDate endDate)throws Exception {
    	MimeMessage mimeMessage = javaMailSender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");

		helper.setFrom("sricharan824@gmail.com", "W3softech");
		helper.setTo(EmployeeEmail);
		helper.setSubject("Your Leave Request From "+startDate+" till "+endDate+" Has Been Approved");

		String body = String.format("<html><body>" 
			    + "<p>Dear %s,</p>"
			    + "<p>We are pleased to inform you that your leave request has been <b>Approved</b>.</p>"
			    + "<p><b>Employee ID:</b> %s</p>"
			    + "<p><b>Leave Details:</b></p>"
			    + "<ul>"
			    + "<li><b>From Date:</b> %s</li>"
			    + "<li><b>To Date:</b> %s</li>"
			    + "</ul>"
			    + "<blockquote style='background: #f9f9f9; padding: 10px; border-left: 4px solid #ccc;'>Approved</blockquote>"
			    + "<br><p>For more details, feel free to contact HR.</p>"
			    + "<br><p>Best regards,</p>"
			    + "<p>HR Team W3Softech</p>"
			    + "</body></html>", 
			    employeeName, 
			    employeeId, 
			    startDate.toString(), 
			    endDate.toString());


		helper.setText(body, true); // true indicates HTML format
		javaMailSender.send(mimeMessage);
    }
    public void sendLeaveRequestRejectedEmail(String employeeName, String employeeId,String EmployeeEmail, LocalDate startDate, LocalDate endDate)throws Exception {
    	MimeMessage mimeMessage = javaMailSender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");

		helper.setFrom("sricharan824@gmail.com", "W3softech");
		helper.setTo(EmployeeEmail);
		helper.setSubject("Your Leave Request From "+startDate+" till "+endDate+" Has Been Rejected");

		String body = String.format("<html><body>" 
			    + "<p>Dear %s,</p>"
			    + "<p>We regret to inform you that your leave request has been <b>Rejected</b>.</p>"
			    + "<p><b>Employee ID:</b> %s</p>"
			    + "<p><b>Leave Details:</b></p>"
			    + "<ul>"
			    + "<li><b>From Date:</b> %s</li>"
			    + "<li><b>To Date:</b> %s</li>"
			    + "</ul>"
			    + "<blockquote style='background: #f9f9f9; padding: 10px; border-left: 4px solid #ccc;'>Rejected</blockquote>"
			    + "<br><p>Regarding any discrepancy, please contact your Team Lead or HR for further clarification.</p>"
			    + "<br><p>Best regards,</p>"
			    + "<p>HR Team W3Softech</p>"
			    + "</body></html>", 
			    employeeName, 
			    employeeId, 
			    startDate.toString(), 
			    endDate.toString());




		helper.setText(body, true); // true indicates HTML format
		javaMailSender.send(mimeMessage);
    }
    public void sendRelieveRequestEmails(String employeeId, String employeeEmail, String reason, LocalDate resignDate, LocalDate relieveDate) 
            throws MessagingException, UnsupportedEncodingException {
        // Send email to the employee
        sendEmail(
            employeeEmail,
            "Relieve Request Created",
            formatEmployeeEmailBody(employeeId, reason, resignDate, relieveDate)
        );

        // Send email to HR
        String hrEmail = "amanriyajmulla786@gmail.com"; // Replace with the actual HR email
        sendEmail(
            hrEmail,
            "New Relieve Request Submitted",
            formatHrEmailBody(employeeId, reason, resignDate, relieveDate)
        );
    }

    private void sendEmail(String to, String subject, String body) throws MessagingException, UnsupportedEncodingException {
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");

        helper.setFrom("sricharan824@gmail.com", "W3softech");
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(body, true); // Ensure the email is sent as HTML

        javaMailSender.send(mimeMessage);
    }

    private String formatEmployeeEmailBody(String employeeId, String reason, LocalDate resignDate, LocalDate relieveDate) {
        return String.format(
            "<html>" +
                "<body>" +
                    "<p>Dear Employee,</p>" +
                    "<p>Your Relieve Request has been successfully created.</p>" +
                    "<p><b>Employee ID:</b> %s</p>" +
                    "<p><b>Reason:</b> %s</p>" +
                    "<p><b>Resign Date:</b> %s</p>" +
                    "<p><b>Relieve Date:</b> %s</p>" +
                    "<br>" +
                    "<p>Best regards,</p>" +
                    "<p>Your Company HR Team</p>" +
                "</body>" +
            "</html>",
            employeeId, reason, resignDate.toString(), relieveDate.toString()
        );
    }

    private String formatHrEmailBody(String employeeId, String reason, LocalDate resignDate, LocalDate relieveDate) {
        return String.format(
            "<html>" +
                "<body>" +
                    "<p>Dear HR Team,</p>" +
                    "<p>A new relieve request has been submitted.</p>" +
                    "<p><b>Employee ID:</b> %s</p>" +
                    "<p><b>Reason:</b> %s</p>" +
                    "<p><b>Resign Date:</b> %s</p>" +
                    "<p><b>Relieve Date:</b> %s</p>" +
                    "<br>" +
                    "<p>Best regards,</p>" +
                    "<p>System Notification</p>" +
                "</body>" +
            "</html>",
            employeeId, reason, resignDate.toString(), relieveDate.toString()
        );
    }
    
    public void sendReleaveRequestAcceptedEmail(String employeeName, String employeeId, String employeeEmail)throws Exception {
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");

        helper.setFrom("sricharan824@gmail.com", "W3softech");
        helper.setTo(employeeEmail);
        helper.setSubject("Your Resignation has been Approved");

        String body = String.format("<html><body>"
                + "<p>Dear %s,</p>"
                + "<p>We are pleased to inform you that your resignation request has been <b>Approved</b>.</p>"
                + "<p><b>Employee ID:</b> %s</p>"
                + "<p>Your resignation will be processed accordingly. Please contact HR if you have any further queries.</p>"
                + "<br><p>Best regards,</p>"
                + "<p>HR Team<br/>W3Softech</p>"
                + "</body></html>",
                employeeName, 
                employeeId);

        helper.setText(body, true); // true indicates HTML format
        javaMailSender.send(mimeMessage);
    }
    public void sendReleaveRequestRejectedEmail(String employeeName, String employeeId, String employeeEmail)throws Exception
    {
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");

        helper.setFrom("sricharan824@gmail.com", "W3softech");
        helper.setTo(employeeEmail);
        helper.setSubject("Your Resignation Request has been Rejected");

        String body = String.format("<html><body>"
                + "<p>Dear %s,</p>"
                + "<p>We regret to inform you that your resignation request has been <b>Rejected</b>.</p>"
                + "<p><b>Employee ID:</b> %s</p>"
                + "<p>Please contact HR for further clarification or to discuss any concerns.</p>"
                + "<br><p>Best regards,</p>"
                + "<p>HR Team<br/>W3Softech</p>"
                + "</body></html>",
                employeeName, 
                employeeId);

        helper.setText(body, true); // true indicates HTML format
        javaMailSender.send(mimeMessage);
    }
    public void sendReleaveEmployeeEmail(String employeeName, String employeeId, String employeeEmail, String reason, LocalDate resignDate, LocalDate relieveDate)throws Exception {
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");

        helper.setFrom("sricharan824@gmail.com", "W3softech");
        helper.setTo(employeeEmail);
        helper.setSubject("You Have Been Relieved from Your Position");

        String body = String.format("<html><body>"
                + "<p>Dear %s,</p>"
                + "<p>We are writing to inform you that the Management has decided to release you.</p>"
                + "<p><b>Employee ID:</b> %s</p>"
                + "<p><b>Releasing Date:</b> %s</p>"
                + "<p><b>Relieving Date:</b> %s</p>"
                + "<p><b>Reason for Relieving:</b> %s</p>"
                + "<p>Thank you for your contributions to the company. We wish you all the best in your future endeavors.</p>"
                + "<br><p>Best regards,</p>"
                + "<p>HR Team<br/>W3Softech</p>"
                + "</body></html>",
                employeeName, 
                employeeId,
                resignDate.toString(),
                relieveDate.toString(),
                reason);

        helper.setText(body, true); // true indicates HTML format
        javaMailSender.send(mimeMessage);
    }


}
