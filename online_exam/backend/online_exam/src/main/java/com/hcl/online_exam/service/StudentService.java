package com.hcl.online_exam.service;
 
import com.hcl.online_exam.entity.Exam;
import com.hcl.online_exam.entity.Question;
import com.hcl.online_exam.entity.Result;
 
import java.util.List;
import java.util.Map;
 
/**
 * Service interface for student operations.
 * Handles exam listing, questions, submissions, and results.
 */
public interface StudentService {
 
    List<Exam> getAvailableExams(String username);
 
    List<Question> getQuestionsByExam(Long examId);
 
    Result submitExam(Long examId, String username, List<Map<String, String>> answers);
 
    List<Result> getResults(String username);
}
 