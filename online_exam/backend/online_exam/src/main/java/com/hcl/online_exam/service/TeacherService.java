package com.hcl.online_exam.service;
 
import com.hcl.online_exam.entity.*;
import java.util.List;
 
/**
* Service interface for Teacher operations.
* Defines all teacher-related functionality such as:
*  - Creating/updating exams
*  - Managing questions
*  - Fetching results
*  - Listing students by role
*/
public interface TeacherService {
 
    /**
     * Create a new exam and assign students.
     *
     * @param exam       Exam object containing exam details
     * @param studentIds List of student IDs to assign to this exam
     * @return Saved Exam object
     */
    Exam createExam(Exam exam, List<Long> studentIds);
 
    /**
     * Update an existing exam.
     *
     * @param examId ID of the exam to update
     * @param exam   Updated exam object
     * @return Updated Exam
     */
    Exam updateExam(Long examId, Exam exam);
 
    /**
     * Get exams created by a specific teacher.
     *
     * @param userId Teacher ID
     * @return List of exams created by this teacher
     */
    List<Exam> myExams(Long userId);
 
    /**
     * Add a question to an existing exam.
     *
     * @param examId  Exam ID
     * @param q       Question object
     * @return Saved Question
     */
    Question addQuestion(Long examId, Question q);
 
    /**
     * List all questions assigned to an exam.
     *
     * @param examId Exam ID
     * @return List of questions for the exam
     */
    List<Question> listQuestions(Long examId);
 
    /**
     * Get all results for a specific exam.
     *
     * @param examId Exam ID
     * @return List of results for the exam
     */
    List<Result> getExamResults(Long examId);
 
    /**
     * Get all users having a specific role (STUDENT or TEACHER).
     *
     * @param role Role enum
     * @return List of users matching the role
     */
    List<User> getStudents(Role role);
}