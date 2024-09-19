package com.example.main.emailUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import com.example.main.entity.Bdm_Client;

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

	public void interviewMail(String employeeId, String firstName, String lastName, String teamLeadName,
			String interviewTitle, String interviewDescription, String interviewDateTime, String interviewLocation,
			String employeeEmail) throws Exception {
		MimeMessage mimeMessage = javaMailSender.createMimeMessage();
		MimeMessageHelper mn = new MimeMessageHelper(mimeMessage);
		mn.setFrom("sricharan824@gmail.com", "W3softech");
		mn.setTo(employeeEmail);
		mn.setSubject("Interview Scheduled: " + interviewTitle);

		String body = String.format("<html><body>" + "<h1>Interview Scheduled</h1>" + "<p>Dear %s %s,</p>"
				+ "<p>We are pleased to inform you that an interview has been scheduled for you. Below are the details:</p>"
				+ "<p><strong>Interview Title: </strong>%s</p>" + "<p><strong>Interview Description: </strong>%s</p>"
				+ "<p><strong>Date & Time: </strong>%s</p>" + "<p><strong>Location: </strong>%s</p>"
				+ "<p><strong>Team Lead: </strong>%s</p>"
				+ "<p>Please be prepared and arrive on time. If you have any questions, feel free to contact your team lead.</p>"
				+ "<p>Best regards,</p>" + "<p>The W3 Softech Team</p>" + "</body></html>", firstName, lastName,
				interviewTitle, interviewDescription, interviewDateTime, interviewLocation, teamLeadName);

		mn.setText(body, true);
		javaMailSender.send(mimeMessage);
	}

	public void clientDetailsMail(Bdm_Client client, String recipientEmail) throws Exception {
		MimeMessage mimeMessage = javaMailSender.createMimeMessage();
		MimeMessageHelper mn = new MimeMessageHelper(mimeMessage, "UTF-8");

		mn.setFrom("sricharan824@gmail.com", "W3softech");
		mn.setTo(recipientEmail);
		mn.setSubject("Client Details: " + client.getCompanyName());

		String body = String.format("<html><body>" + "<h1>Client Details</h1>" + "<p>Dear Partner,</p>"
				+ "<p>We are pleased to share the details of one of our esteemed clients. Below are the client details:</p>"
				+ "<p><strong>Company Name:</strong> %s</p>" + "<p><strong>Company Strength:</strong> %s</p>"
				+ "<p><strong>Company Role:</strong> %s</p>"
				+ "<p><strong>Portal Link:</strong> <a href='%s'>%s</a></p>"
				+ "<p><strong>Company Link:</strong> <a href='%s'>%s</a></p>"
				+ "<p><strong>Experience Required:</strong> %s</p>" + "<p><strong>Job Description:</strong> %s</p>"
				+ "<p><strong>Contact Number:</strong> %s</p>" + "<p><strong>Location:</strong> %s</p>"
				+ "<p>For further inquiries, feel free to reach out.</p>" + "<p>Best regards,</p>"
				+ "<p>The W3 Softech Team</p>" + "</body></html>", client.getCompanyName(), client.getCompanyStrength(),
				client.getCompanyRole(), client.getPortalLink(), client.getPortalLink(), client.getCompanyLink(),
				client.getCompanyLink(), client.getExperience(), client.getJobDescription(), client.getContactNumber(),
				client.getLocation());

		mn.setText(body, true); // true indicates HTML content
		javaMailSender.send(mimeMessage);
	}

}
