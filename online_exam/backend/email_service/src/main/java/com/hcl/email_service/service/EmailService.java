package com.hcl.email_service.service;

import com.hcl.email_service.dto.EmailRequest;

import com.sendgrid.*;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class EmailService {

    @Value("${sendgrid.api.key}")
    private String sendGridApiKey;

    public String sendEmail(EmailRequest request) {
        Email from = new Email("velmurugan170100@gmail.com"); // Replace with your verified sender
        String subject = request.getSubject();
        Email to = new Email(request.getTo());
        Content content = new Content("text/plain", request.getBody());
        Mail mail = new Mail(from, subject, to, content);

        SendGrid sg = new SendGrid(sendGridApiKey);
        Request sgRequest = new Request();
        try {
            sgRequest.setMethod(Method.POST);
            sgRequest.setEndpoint("mail/send");
            sgRequest.setBody(mail.build());
            Response response = sg.api(sgRequest);

            return "Email sent successfully with status: " + response.getStatusCode();
        } catch (IOException ex) {
            ex.printStackTrace();
            return "Failed to send email: " + ex.getMessage();
        }
    }
}
