package com.hcl.online_exam.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.hcl.online_exam.repository.ExamRepository;

@Service
public class ExamServiceImpl {

	@Autowired
	ExamRepository examRepository;
	
	
}
