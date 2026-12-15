package com.employee.email;

import com.employee.model.Employee;
import com.employee.util.Constants;
import com.employee.file.LogUtil;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import java.io.File;
import java.util.Properties;

/**
 * Sends the generated PDF payslip to the employee's email using the
 * JavaMail API (jakarta.mail / javax.mail — Module 10).
 *
 * REQUIRED EXTERNAL JARS: jakarta.mail-1.6.7.jar (or javax.mail.jar) and,
 * on some setups, activation-1.1.1.jar. See project README for how to add
 * these to your build path manually (Maven is not used in this project).
 */
public class EmailService {

    private final Session session;

    public EmailService() {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", Constants.SMTP_HOST);
        props.put("mail.smtp.port", Constants.SMTP_PORT);

        this.session = Session.getInstance(props, new javax.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(Constants.EMAIL_FROM, Constants.EMAIL_PASSWORD);
            }
        });
    }

	    public void sendPayslip(Employee emp, String payrollMonth, File pdfAttachment) {
	        try {
	            MimeMessage message = new MimeMessage(session);
	            message.setFrom(new InternetAddress(Constants.EMAIL_FROM));
	            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(emp.getEmail()));
	            message.setSubject("Monthly Salary Payslip - " + payrollMonth);
	
	            MimeBodyPart textPart = new MimeBodyPart();
	            String body = "Dear " + emp.getFullName() + ",\n\n" +
	                    "Your salary for " + payrollMonth + " has been processed successfully.\n" +
	                    "Please find your payslip attached.\n\n" +
	                    "Regards,\nHR Department";
	            textPart.setText(body);
	
	            MimeBodyPart attachmentPart = new MimeBodyPart();
	            attachmentPart.attachFile(pdfAttachment);
	
	            MimeMultipart multipart = new MimeMultipart();
	            multipart.addBodyPart(textPart);
	            multipart.addBodyPart(attachmentPart);
	
	            message.setContent(multipart);
	
	            Transport.send(message);
	            LogUtil.info("Payslip emailed to " + emp.getEmail() + " for month " + payrollMonth);
	
	        } catch (MessagingException | java.io.IOException e) {
	            LogUtil.error("Failed to send payslip email to " + emp.getEmail() + ": " + e.getMessage());
	            throw new RuntimeException("Failed to send payslip email: " + e.getMessage(), e);
	        }
	    }
}
