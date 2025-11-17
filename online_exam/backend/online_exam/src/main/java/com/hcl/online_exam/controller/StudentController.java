package com.hcl.online_exam.controller;
 
import com.hcl.online_exam.entity.Exam;
import com.hcl.online_exam.entity.Question;
import com.hcl.online_exam.entity.Result;
 
import com.hcl.online_exam.service.StudentService;
 
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
 
import org.springframework.web.bind.annotation.*;
 
import java.util.List;
import java.util.Map;
 
/**
* Student REST Controller.
* Exposes endpoints for exams, questions, submissions, and results.
*/
@RestController
@RequestMapping("/api/student")
@CrossOrigin(origins = "http://localhost:5173")
public class StudentController {
 
    private static final Logger logger = LoggerFactory.getLogger(StudentController.class);
 
    private final StudentService studentService;
 
    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }
 
    /**
     * Get available exams for a student.
     */
    @GetMapping("/exams/{username}")
    public List<Exam> availableExams(@PathVariable String username) {
        logger.info("API Call: GET /api/student/exams/{}", username);
        return studentService.getAvailableExams(username);
    }
 
    /**
     * Get all questions for an exam.
     */
    @GetMapping("/exams/{examId}/questions")
    public List<Question> getQuestions(@PathVariable Long examId) {
        logger.info("API Call: GET /api/student/exams/{}/questions", examId);
        return studentService.getQuestionsByExam(examId);
    }
 
    /**
     * Submit exam answers.
     */
    @PostMapping("/exams/{examId}/submit/{username}")
    public Result submitExam(
            @PathVariable Long examId,
            @PathVariable String username,
            @RequestBody List<Map<String, String>> answers
    ) {
        logger.info("API Call: POST /api/student/exams/{}/submit/{}", examId, username);
        return studentService.submitExam(examId, username, answers);
    }
 
    /**
     * Get student results.
     */
    @GetMapping("/results/{username}")
    public List<Result> myResults(@PathVariable String username) {
        logger.info("API Call: GET /api/student/results/{}", username);
        return studentService.getResults(username);
    }
}