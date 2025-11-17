package com.hcl.online_exam.service;
 
import com.hcl.online_exam.entity.*;
import com.hcl.online_exam.repository.*;
 
import com.hcl.online_exam.service.StudentService;
 
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
 
import org.springframework.stereotype.Service;
 
import java.util.List;
import java.util.Map;
 
/**
* Implementation of StudentService.
* Contains business logic for fetching exams, submitting answers, and retrieving results.
*/
@Service
public class StudentServiceImpl implements StudentService {
 
    private static final Logger logger = LoggerFactory.getLogger(StudentServiceImpl.class);
 
    private final ExamRepository examRepo;
    private final QuestionRepository questionRepo;
    private final AnswerRepository answerRepo;
    private final ResultRepository resultRepo;
    private final UserRepository userRepo;
 
    public StudentServiceImpl(
            ExamRepository examRepo,
            QuestionRepository questionRepo,
            AnswerRepository answerRepo,
            ResultRepository resultRepo,
            UserRepository userRepo
    ) {
        this.examRepo = examRepo;
        this.questionRepo = questionRepo;
        this.answerRepo = answerRepo;
        this.resultRepo = resultRepo;
        this.userRepo = userRepo;
    }
 
    /**
     * Returns exams assigned to a user but not attended yet.
     */
    @Override
    public List<Exam> getAvailableExams(String username) {
 
        logger.info("Fetching available exams for user: {}", username);
 
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
 
        List<Exam> assignedExams = examRepo.findByStudents_Id(user.getId());
 
        List<Long> attendedExamIds = resultRepo.findByUserId(user.getId())
                .stream()
                .map(r -> r.getExam().getId())
                .toList();
 
        return assignedExams.stream()
                .filter(exam -> !attendedExamIds.contains(exam.getId()))
                .toList();
    }
 
    /**
     * Returns all questions for a given exam.
     */
    @Override
    public List<Question> getQuestionsByExam(Long examId) {
        logger.info("Fetching questions for exam ID: {}", examId);
        return questionRepo.findByExamId(examId);
    }
 
    /**
     * Processes exam submission: saves answers, calculates score, and stores result.
     */
    @Override
    public Result submitExam(Long examId, String username, List<Map<String, String>> answers) {
 
        logger.info("User {} submitting exam ID: {}", username, examId);
 
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
 
        int totalQuestions = 0;
        int correctAnswers = 0;
        int score = 0;
 
        for (Map<String, String> a : answers) {
            Long qid = Long.valueOf(a.get("questionId"));
            String selected = a.get("selectedOption");
 
            Question q = questionRepo.findById(qid).orElseThrow();
 
            // Save answer
            Answer ans = new Answer();
            ans.setExam(q.getExam());
            ans.setQuestion(q);
            ans.setUser(user);
            ans.setSelectedOption(selected);
            answerRepo.save(ans);
 
            totalQuestions++;
 
            if (q.getCorrectOption().equalsIgnoreCase(selected)) {
                correctAnswers++;
                score += q.getMarks();
            }
        }
 
        // Calculate total marks
        int totalMarks = questionRepo.findByExamId(examId)
                .stream()
                .mapToInt(Question::getMarks)
                .sum();
 
        // Save result
        Result result = new Result();
        result.setExam(examRepo.findById(examId).orElseThrow());
        result.setUser(user);
        result.setScore(score);
        result.setTotalQuestions(totalQuestions);
        result.setCorrectAnswers(correctAnswers);
        result.setTotalMarks(totalMarks);
 
        return resultRepo.save(result);
    }
 
    /**
     * Returns all results for a given username.
     */
    @Override
    public List<Result> getResults(String username) {
 
        logger.info("Fetching results for user: {}", username);
 
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
 
        List<Result> results = resultRepo.findByUserId(user.getId());
 
        for (Result r : results) {
            int totalMarks = questionRepo.findByExamId(r.getExam().getId())
                    .stream()
                    .mapToInt(Question::getMarks)
                    .sum();
 
            r.setTotalMarks(totalMarks);
        }
 
        return results;
    }
}