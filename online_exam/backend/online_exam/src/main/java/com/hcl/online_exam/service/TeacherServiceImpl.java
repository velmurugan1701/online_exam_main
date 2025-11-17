package com.hcl.online_exam.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
//import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.hcl.online_exam.entity.Exam;
import com.hcl.online_exam.entity.Question;
import com.hcl.online_exam.entity.Result;
import com.hcl.online_exam.entity.Role;
import com.hcl.online_exam.entity.User;
import com.hcl.online_exam.repository.ExamRepository;
import com.hcl.online_exam.repository.QuestionRepository;
import com.hcl.online_exam.repository.ResultRepository;
import com.hcl.online_exam.repository.UserRepository;

@Service
public class TeacherServiceImpl {
	
	@Autowired
	ExamRepository examRepo;
	
	@Autowired
	QuestionRepository questionRepo;
	
	@Autowired
    ResultRepository resultRepo;
	
	@Autowired
    UserRepository userRepo;
	

	public Exam createExam(Exam exam, List<Long> studentIds) {
        if (exam.getQuestions() != null) {
            for (Question q : exam.getQuestions()) {
                q.setExam(exam);
            }
        }

        List<User> students = userRepo.findAllById(studentIds);
        exam.setStudents(students);

        return examRepo.save(exam);
    }

	
	
	public Exam updateExam(@PathVariable Long id, @RequestBody Exam exam) {
		
        Exam ex = examRepo.findById(id).orElseThrow();
        ex.setTitle(exam.getTitle());
        ex.setDescription(exam.getDescription());
        ex.setDuration(exam.getDuration());
        ex.setTotalMarks(exam.getTotalMarks());
        return examRepo.save(ex);
    }
	
	public List<Exam> myExams(@PathVariable Long userId) {
	    return examRepo.findByUserId(userId);
	}
	
    public Question addQuestion(@PathVariable Long examId, @RequestBody Question q) {
        Exam exam = examRepo.findById(examId).orElseThrow();
        q.setExam(exam);
        return questionRepo.save(q);
    }

    public List<Question> listQuestions(@PathVariable Long examId) { 
    	return questionRepo.findByExamId(examId); 
    }
    

	public List<Result> getExamResults(@PathVariable Long examId) {
	    return resultRepo.findByExamId(examId);
	}
	

	public List<User> getStudents(Role role) {
	    return userRepo.findByRole(role);
	}
}
