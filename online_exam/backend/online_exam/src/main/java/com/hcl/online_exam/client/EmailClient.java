package com.hcl.online_exam.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.hcl.online_exam.payload.EmailRequest;

@FeignClient(name = "email-service",url = "http://localhost:8089") // Name registered in Eureka
public interface EmailClient {

    @PostMapping("/api/email/send")
    ResponseEntity<String> sendEmail(@RequestBody EmailRequest emailRequest);
}
