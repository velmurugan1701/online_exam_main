package com.hcl.email_service.controller;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.hcl.email_service.dto.EmailRequest;
import com.hcl.email_service.service.EmailService;

@RestController
@RequestMapping("/api/email")
public class EmailController {

    @Autowired
    private EmailService emailService;

    @PostMapping("/send")
    public ResponseEntity<String> sendEmail(@RequestBody EmailRequest request) {
    	String result="";
        try {
        	result = emailService.sendEmail(request);
            System.out.println("mail send successfully");
            
        }
        catch(Exception ex) {
        	System.out.println("hello"+ex.getMessage());
        }
        return ResponseEntity.ok(result);
    }
}

