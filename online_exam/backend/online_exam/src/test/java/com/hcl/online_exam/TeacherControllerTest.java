package com.hcl.online_exam;
 
import com.hcl.online_exam.controller.TeacherController;
import com.hcl.online_exam.entity.Exam;
import com.hcl.online_exam.entity.Question;
import com.hcl.online_exam.entity.Result;
import com.hcl.online_exam.entity.User;
import com.hcl.online_exam.entity.Role;
import com.hcl.online_exam.payload.ExamRequest;
import com.hcl.online_exam.repository.ExamRepository;
import com.hcl.online_exam.repository.QuestionRepository;
import com.hcl.online_exam.repository.ResultRepository;
import com.hcl.online_exam.service.TeacherServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
 
import java.util.Arrays;
import java.util.List;
 
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
 
@ExtendWith(MockitoExtension.class)
class TeacherControllerTest {
 
    @Mock
    private TeacherServiceImpl teacherService;
 
    @Mock
    private ExamRepository examRepo;
 
    @Mock
    private QuestionRepository questionRepo;
 
    @Mock
    private ResultRepository resultRepo;
 
    private TeacherController teacherController;
 
    private Exam exam1;
    private Question question1;
    private Result result1;
    private User student1;
    private ExamRequest examRequest;
 
    @BeforeEach
    void setUp() {
        // Create controller instance manually with mocked dependencies
        teacherController = new TeacherController(examRepo, questionRepo, resultRepo);
        teacherController.teacherService = teacherService; // Manually set the service
 
        exam1 = new Exam();
        exam1.setId(1L);
        exam1.setTitle("Java Basics");
 
        question1 = new Question();
        question1.setId(1L);
        question1.setQuestionText("What is Java?");
 
        result1 = new Result();
        result1.setId(1L);
        result1.setScore(80);
 
        student1 = new User();
        student1.setId(1L);
        student1.setUsername("student1");
 
        examRequest = new ExamRequest();
        examRequest.setExam(exam1);
        examRequest.setStudentIds(Arrays.asList(1L, 2L));
    }
 
    @Test
    void createExam_WithValidRequest_ReturnsCreatedExam() {
        when(teacherService.createExam(any(Exam.class), anyList())).thenReturn(exam1);
 
        Exam result = teacherController.createExam(examRequest);
 
        assertNotNull(result);
        assertEquals("Java Basics", result.getTitle());
        verify(teacherService).createExam(exam1, Arrays.asList(1L, 2L));
    }
 
    @Test
    void updateExam_WithValidData_ReturnsUpdatedExam() {
        Long examId = 1L;
        when(teacherService.updateExam(eq(examId), any(Exam.class))).thenReturn(exam1);
 
        Exam result = teacherController.updateExam(examId, exam1);
 
        assertNotNull(result);
        assertEquals("Java Basics", result.getTitle());
        verify(teacherService).updateExam(examId, exam1);
    }
 
    @Test
    void myExams_WithValidUserId_ReturnsExamsList() {
        Long userId = 1L;
        List<Exam> expectedExams = Arrays.asList(exam1);
        when(teacherService.myExams(userId)).thenReturn(expectedExams);
 
        List<Exam> result = teacherController.myExams(userId);
 
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Java Basics", result.get(0).getTitle());
        verify(teacherService).myExams(userId);
    }
 
    @Test
    void addQuestion_WithValidData_ReturnsCreatedQuestion() {
        Long examId = 1L;
        when(teacherService.addQuestion(examId, question1)).thenReturn(question1);
 
        Question result = teacherController.addQuestion(examId, question1);
 
        assertNotNull(result);
        assertEquals("What is Java?", result.getQuestionText());
        verify(teacherService).addQuestion(examId, question1);
    }
 
    @Test
    void listQuestions_WithValidExamId_ReturnsQuestionsList() {
        Long examId = 1L;
        List<Question> expectedQuestions = Arrays.asList(question1);
        when(teacherService.listQuestions(examId)).thenReturn(expectedQuestions);
 
        List<Question> result = teacherController.listQuestions(examId);
 
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("What is Java?", result.get(0).getQuestionText());
        verify(teacherService).listQuestions(examId);
    }
 
    @Test
    void getExamResults_WithValidExamId_ReturnsResultsList() {
        Long examId = 1L;
        List<Result> expectedResults = Arrays.asList(result1);
        when(teacherService.getExamResults(examId)).thenReturn(expectedResults);
 
        List<Result> result = teacherController.getExamResults(examId);
 
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(80, result.get(0).getScore());
        verify(teacherService).getExamResults(examId);
    }
 
    @Test
    void getStudents_WithStudentRole_ReturnsStudentsList() {
        String role = "student";
        List<User> expectedStudents = Arrays.asList(student1);
        when(teacherService.getStudents(Role.STUDENT)).thenReturn(expectedStudents);
 
        List<User> result = teacherController.getStudents(role);
 
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("student1", result.get(0).getUsername());
        verify(teacherService).getStudents(Role.STUDENT);
    }
 
    @Test
    void getStudents_WithTeacherRole_ReturnsTeachersList() {
        String role = "teacher";
        List<User> expectedTeachers = Arrays.asList(student1);
        when(teacherService.getStudents(Role.TEACHER)).thenReturn(expectedTeachers);
 
        List<User> result = teacherController.getStudents(role);
 
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(teacherService).getStudents(Role.TEACHER);
    }
}
 