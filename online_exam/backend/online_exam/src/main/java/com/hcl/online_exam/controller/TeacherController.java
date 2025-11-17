package com.hcl.online_exam.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.hcl.online_exam.entity.Exam;
import com.hcl.online_exam.entity.Question;
import com.hcl.online_exam.entity.Result;
import com.hcl.online_exam.entity.Role;
import com.hcl.online_exam.entity.User;
import com.hcl.online_exam.payload.ExamRequest;
import com.hcl.online_exam.repository.ExamRepository;
import com.hcl.online_exam.repository.QuestionRepository;
import com.hcl.online_exam.repository.ResultRepository;
import com.hcl.online_exam.service.TeacherServiceImpl;

import java.util.List;

@RestController
@RequestMapping("/api/teacher")
@CrossOrigin(origins = "http://localhost:5173")


public class TeacherController {

    private final ExamRepository examRepo;
    private final QuestionRepository questionRepo;
    private final ResultRepository resultRepo;
    
    @Autowired
	public
    TeacherServiceImpl teacherService;

    public TeacherController(ExamRepository examRepo, QuestionRepository questionRepo, ResultRepository resultRepo) {
        this.examRepo = examRepo;
        this.questionRepo = questionRepo;
        this.resultRepo = resultRepo;
    }

    @PostMapping("/exams")
    public Exam createExam(@RequestBody ExamRequest examRequest) {
        return teacherService.createExam(examRequest.getExam(), examRequest.getStudentIds());
    }


    @PutMapping("/exams/{id}")
    public Exam updateExam(@PathVariable Long id, @RequestBody Exam exam) {
        
        return teacherService.updateExam(id, exam);
    }


	@GetMapping("/exams/{userId}")
	public List<Exam> myExams(@PathVariable Long userId) {
		
	    return teacherService.myExams(userId);
	    
	}


    @PostMapping("/exams/{examId}/questions")
    public Question addQuestion(@PathVariable Long examId, @RequestBody Question q) {
        return teacherService.addQuestion(examId, q);
    }

    @GetMapping("/exams/{examId}/questions")
    public List<Question> listQuestions(@PathVariable Long examId) {
    	
    	return teacherService.listQuestions(examId);
    	
    	}

	@GetMapping("/exams/{examId}/results")
	public List<Result> getExamResults(@PathVariable Long examId) {
	    return teacherService.getExamResults(examId);
	}
	

	@GetMapping("/exams/{role}/students")
	public List<User> getStudents(@PathVariable String role) {
	    Role enumRole = Role.valueOf(role.toUpperCase()); // Convert String to Enum
	    return teacherService.getStudents(enumRole);
	}



}
