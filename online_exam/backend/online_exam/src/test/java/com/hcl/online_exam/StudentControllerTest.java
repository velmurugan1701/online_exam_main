package com.hcl.online_exam;



import com.hcl.online_exam.controller.StudentController;
import com.hcl.online_exam.entity.Exam;

import com.hcl.online_exam.entity.Question;

import com.hcl.online_exam.entity.Result;

import com.hcl.online_exam.entity.User;

import com.hcl.online_exam.entity.Role;

import com.hcl.online_exam.service.StudentService;

import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;

import org.mockito.Mock;

import org.mockito.junit.jupiter.MockitoExtension;



import java.util.Arrays;

import java.util.Collections;

import java.util.List;

import java.util.Map;



import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.ArgumentMatchers.*;

import static org.mockito.Mockito.*;



@ExtendWith(MockitoExtension.class)

class StudentControllerTest {



    @Mock

    private StudentService studentService;



    @InjectMocks

    private StudentController studentController;



    private Exam exam1, exam2;

    private Question question1, question2;

    private Result result1, result2;

    private User student1, student2;

    private List<Map<String, String>> sampleAnswers;



    @BeforeEach

    void setUp() {

        // Setup sample students

        student1 = new User("student1", "student1@example.com", "password");

        student1.setId(1L);

        student1.setRole(Role.STUDENT);



        student2 = new User("student2", "student2@example.com", "password");

        student2.setId(2L);

        student2.setRole(Role.STUDENT);



        // Setup sample exams

        exam1 = new Exam();

        exam1.setId(1L);

        exam1.setTitle("Java Basics");

        exam1.setDescription("Basic Java Programming Test");

        exam1.setDuration(60);

        exam1.setTotalMarks(100);

        exam1.setUserId(101); // Teacher ID

        exam1.setStudents(Arrays.asList(student1, student2));



        exam2 = new Exam();

        exam2.setId(2L);

        exam2.setTitle("Spring Framework");

        exam2.setDescription("Spring Framework Advanced Test");

        exam2.setDuration(90);

        exam2.setTotalMarks(150);

        exam2.setUserId(102);

        exam2.setStudents(Arrays.asList(student1));



        // Setup sample questions

        question1 = new Question();

        question1.setId(1L);

        question1.setQuestionText("What is Java?");

        question1.setOptionA("Programming Language");

        question1.setOptionB("Coffee");

        question1.setOptionC("Island");

        question1.setOptionD("Car");

        question1.setCorrectOption("A");

        question1.setMarks(5);

        question1.setExam(exam1);



        question2 = new Question();

        question2.setId(2L);

        question2.setQuestionText("What is Spring?");

        question2.setOptionA("Framework");

        question2.setOptionB("Season");

        question2.setOptionC("Jump");

        question2.setOptionD("Water");

        question2.setCorrectOption("A");

        question2.setMarks(5);

        question2.setExam(exam1);



        // Setup sample results

        result1 = new Result();

        result1.setId(1L);

        result1.setScore(80);

        result1.setTotalQuestions(20);

        result1.setCorrectAnswers(16);

        result1.setTotalMarks(100);

        result1.setUser(student1);

        result1.setExam(exam1);



        result2 = new Result();

        result2.setId(2L);

        result2.setScore(120);

        result2.setTotalQuestions(30);

        result2.setCorrectAnswers(24);

        result2.setTotalMarks(150);

        result2.setUser(student1);

        result2.setExam(exam2);



        // Setup sample answers

        sampleAnswers = Arrays.asList(

            Map.of("questionId", "1", "selectedAnswer", "A"),

            Map.of("questionId", "2", "selectedAnswer", "B")

        );

    }



    // Test for availableExams endpoint

    @Test

    void availableExams_WithValidUsername_ReturnsExamsList() {

        // Arrange

        String username = "student1";

        List<Exam> expectedExams = Arrays.asList(exam1, exam2);

        when(studentService.getAvailableExams(anyString())).thenReturn(expectedExams);



        // Act

        List<Exam> actualExams = studentController.availableExams(username);



        // Assert

        assertNotNull(actualExams);

        assertEquals(2, actualExams.size());

        assertEquals("Java Basics", actualExams.get(0).getTitle());

        assertEquals("Spring Framework", actualExams.get(1).getTitle());

        assertEquals(60, actualExams.get(0).getDuration());

        assertEquals(150, actualExams.get(1).getTotalMarks());

        verify(studentService).getAvailableExams(username);

    }



    @Test

    void availableExams_WithNoExams_ReturnsEmptyList() {

        // Arrange

        String username = "student3";

        when(studentService.getAvailableExams(anyString())).thenReturn(Collections.emptyList());



        // Act

        List<Exam> actualExams = studentController.availableExams(username);



        // Assert

        assertNotNull(actualExams);

        assertTrue(actualExams.isEmpty());

        verify(studentService).getAvailableExams(username);

    }



    @Test

    void availableExams_WithNullUsername_ReturnsEmptyList() {

        // Arrange

        when(studentService.getAvailableExams(isNull())).thenReturn(Collections.emptyList());



        // Act

        List<Exam> actualExams = studentController.availableExams(null);



        // Assert

        assertNotNull(actualExams);

        assertTrue(actualExams.isEmpty());

        verify(studentService).getAvailableExams(null);

    }



    @Test

    void availableExams_ServiceThrowsException_PropagatesException() {

        // Arrange

        String username = "student1";

        when(studentService.getAvailableExams(anyString()))

            .thenThrow(new RuntimeException("Database connection failed"));



        // Act & Assert

        assertThrows(RuntimeException.class, () -> studentController.availableExams(username));

        verify(studentService).getAvailableExams(username);

    }



    // Test for getQuestions endpoint

    @Test

    void getQuestions_WithValidExamId_ReturnsQuestionsList() {

        // Arrange

        Long examId = 1L;

        List<Question> expectedQuestions = Arrays.asList(question1, question2);

        when(studentService.getQuestionsByExam(anyLong())).thenReturn(expectedQuestions);



        // Act

        List<Question> actualQuestions = studentController.getQuestions(examId);



        // Assert

        assertNotNull(actualQuestions);

        assertEquals(2, actualQuestions.size());

        

        Question firstQuestion = actualQuestions.get(0);

        assertEquals("What is Java?", firstQuestion.getQuestionText());

        assertEquals("Programming Language", firstQuestion.getOptionA());

        assertEquals("Coffee", firstQuestion.getOptionB());

        assertEquals("Island", firstQuestion.getOptionC());

        assertEquals("Car", firstQuestion.getOptionD());

        assertEquals("A", firstQuestion.getCorrectOption());

        assertEquals(5, firstQuestion.getMarks());

        

        verify(studentService).getQuestionsByExam(examId);

    }



    @Test

    void getQuestions_WithNoQuestions_ReturnsEmptyList() {

        // Arrange

        Long examId = 99L;

        when(studentService.getQuestionsByExam(anyLong())).thenReturn(Collections.emptyList());



        // Act

        List<Question> actualQuestions = studentController.getQuestions(examId);



        // Assert

        assertNotNull(actualQuestions);

        assertTrue(actualQuestions.isEmpty());

        verify(studentService).getQuestionsByExam(examId);

    }



    @Test

    void getQuestions_WithInvalidExamId_ReturnsEmptyList() {

        // Arrange

        Long invalidExamId = -1L;

        when(studentService.getQuestionsByExam(anyLong())).thenReturn(Collections.emptyList());



        // Act

        List<Question> actualQuestions = studentController.getQuestions(invalidExamId);



        // Assert

        assertNotNull(actualQuestions);

        assertTrue(actualQuestions.isEmpty());

        verify(studentService).getQuestionsByExam(invalidExamId);

    }



    @Test

    void getQuestions_ServiceThrowsException_PropagatesException() {

        // Arrange

        Long examId = 1L;

        when(studentService.getQuestionsByExam(anyLong()))

            .thenThrow(new RuntimeException("Exam not found"));



        // Act & Assert

        assertThrows(RuntimeException.class, () -> studentController.getQuestions(examId));

        verify(studentService).getQuestionsByExam(examId);

    }



    // Test for submitExam endpoint

    @Test

    void submitExam_WithValidData_ReturnsResult() {

        // Arrange

        Long examId = 1L;

        String username = "student1";

        when(studentService.submitExam(anyLong(), anyString(), anyList())).thenReturn(result1);



        // Act

        Result actualResult = studentController.submitExam(examId, username, sampleAnswers);



        // Assert

        assertNotNull(actualResult);

        assertEquals(80, actualResult.getScore());

        assertEquals(20, actualResult.getTotalQuestions());

        assertEquals(16, actualResult.getCorrectAnswers());

        assertEquals(100, actualResult.getTotalMarks());

        assertNotNull(actualResult.getUser());

        assertNotNull(actualResult.getExam());

        verify(studentService).submitExam(examId, username, sampleAnswers);

    }



    @Test

    void submitExam_WithEmptyAnswers_ReturnsResult() {

        // Arrange

        Long examId = 1L;

        String username = "student1";

        List<Map<String, String>> emptyAnswers = Collections.emptyList();

        

        Result zeroResult = new Result();

        zeroResult.setScore(0);

        zeroResult.setTotalQuestions(0);

        zeroResult.setCorrectAnswers(0);

        zeroResult.setTotalMarks(0);

        

        when(studentService.submitExam(anyLong(), anyString(), anyList())).thenReturn(zeroResult);



        // Act

        Result actualResult = studentController.submitExam(examId, username, emptyAnswers);



        // Assert

        assertNotNull(actualResult);

        assertEquals(0, actualResult.getScore());

        assertEquals(0, actualResult.getCorrectAnswers());

        verify(studentService).submitExam(examId, username, emptyAnswers);

    }



    @Test

    void submitExam_WithNullAnswers_ReturnsResult() {

        // Arrange

        Long examId = 1L;

        String username = "student1";

        

        Result zeroResult = new Result();

        zeroResult.setScore(0);

        zeroResult.setTotalQuestions(0);

        zeroResult.setCorrectAnswers(0);

        zeroResult.setTotalMarks(0);

        

        when(studentService.submitExam(anyLong(), anyString(), isNull())).thenReturn(zeroResult);



        // Act

        Result actualResult = studentController.submitExam(examId, username, null);



        // Assert

        assertNotNull(actualResult);

        assertEquals(0, actualResult.getScore());

        verify(studentService).submitExam(examId, username, null);

    }



    @Test

    void submitExam_WithPerfectScore_ReturnsResult() {

        // Arrange

        Long examId = 1L;

        String username = "student1";

        List<Map<String, String>> perfectAnswers = Arrays.asList(

            Map.of("questionId", "1", "selectedAnswer", "A"),

            Map.of("questionId", "2", "selectedAnswer", "A")

        );

        

        Result perfectResult = new Result();

        perfectResult.setScore(100);

        perfectResult.setTotalQuestions(20);

        perfectResult.setCorrectAnswers(20);

        perfectResult.setTotalMarks(100);

        

        when(studentService.submitExam(anyLong(), anyString(), anyList())).thenReturn(perfectResult);



        // Act

        Result actualResult = studentController.submitExam(examId, username, perfectAnswers);



        // Assert

        assertNotNull(actualResult);

        assertEquals(100, actualResult.getScore());

        assertEquals(20, actualResult.getCorrectAnswers());

        verify(studentService).submitExam(examId, username, perfectAnswers);

    }



    @Test

    void submitExam_WithComplexAnswerStructure_ReturnsResult() {

        // Arrange

        Long examId = 1L;

        String username = "student1";

        

        List<Map<String, String>> complexAnswers = Arrays.asList(

            Map.of("questionId", "1", "selectedAnswer", "A", "timeSpent", "30"),

            Map.of("questionId", "2", "selectedAnswer", "B", "timeSpent", "45"),

            Map.of("questionId", "3", "selectedAnswer", "C", "timeSpent", "60")

        );

        

        when(studentService.submitExam(anyLong(), anyString(), anyList())).thenReturn(result1);



        // Act

        Result actualResult = studentController.submitExam(examId, username, complexAnswers);



        // Assert

        assertNotNull(actualResult);

        assertEquals(80, actualResult.getScore());

        verify(studentService).submitExam(examId, username, complexAnswers);

    }



    @Test

    void submitExam_WithMalformedAnswers_ReturnsResult() {

        // Arrange

        Long examId = 1L;

        String username = "student1";

        

        List<Map<String, String>> malformedAnswers = Arrays.asList(

            Map.of("wrongKey", "1", "anotherWrongKey", "A"),

            Map.of("questionId", "2")

        );

        

        Result zeroResult = new Result();

        zeroResult.setScore(0);

        zeroResult.setTotalQuestions(0);

        zeroResult.setCorrectAnswers(0);

        zeroResult.setTotalMarks(0);

        

        when(studentService.submitExam(anyLong(), anyString(), anyList())).thenReturn(zeroResult);



        // Act

        Result actualResult = studentController.submitExam(examId, username, malformedAnswers);



        // Assert

        assertNotNull(actualResult);

        assertEquals(0, actualResult.getScore());

        verify(studentService).submitExam(examId, username, malformedAnswers);

    }



    @Test

    void submitExam_ServiceThrowsException_PropagatesException() {

        // Arrange

        Long examId = 1L;

        String username = "student1";

        when(studentService.submitExam(anyLong(), anyString(), anyList()))

            .thenThrow(new RuntimeException("Submission failed"));



        // Act & Assert

        assertThrows(RuntimeException.class, 

            () -> studentController.submitExam(examId, username, sampleAnswers));

        verify(studentService).submitExam(examId, username, sampleAnswers);

    }



    // Test for myResults endpoint

    @Test

    void myResults_WithValidUsername_ReturnsResultsList() {

        // Arrange

        String username = "student1";

        List<Result> expectedResults = Arrays.asList(result1, result2);

        when(studentService.getResults(anyString())).thenReturn(expectedResults);



        // Act

        List<Result> actualResults = studentController.myResults(username);



        // Assert

        assertNotNull(actualResults);

        assertEquals(2, actualResults.size());

        

        Result firstResult = actualResults.get(0);

        assertEquals(80, firstResult.getScore());

        assertEquals(20, firstResult.getTotalQuestions());

        assertEquals(16, firstResult.getCorrectAnswers());

        assertEquals(100, firstResult.getTotalMarks());

        

        Result secondResult = actualResults.get(1);

        assertEquals(120, secondResult.getScore());

        assertEquals(30, secondResult.getTotalQuestions());

        assertEquals(24, secondResult.getCorrectAnswers());

        assertEquals(150, secondResult.getTotalMarks());

        

        verify(studentService).getResults(username);

    }



    @Test

    void myResults_WithNoResults_ReturnsEmptyList() {

        // Arrange

        String username = "newstudent";

        when(studentService.getResults(anyString())).thenReturn(Collections.emptyList());



        // Act

        List<Result> actualResults = studentController.myResults(username);



        // Assert

        assertNotNull(actualResults);

        assertTrue(actualResults.isEmpty());

        verify(studentService).getResults(username);

    }



    @Test

    void myResults_WithNullUsername_ReturnsEmptyList() {

        // Arrange

        when(studentService.getResults(isNull())).thenReturn(Collections.emptyList());



        // Act

        List<Result> actualResults = studentController.myResults(null);



        // Assert

        assertNotNull(actualResults);

        assertTrue(actualResults.isEmpty());

        verify(studentService).getResults(null);

    }



    @Test

    void myResults_ServiceThrowsException_PropagatesException() {

        // Arrange

        String username = "student1";

        when(studentService.getResults(anyString()))

            .thenThrow(new RuntimeException("Results not available"));



        // Act & Assert

        assertThrows(RuntimeException.class, () -> studentController.myResults(username));

        verify(studentService).getResults(username);

    }



    // Test for constructor

    @Test

    void controllerConstructor_InjectsDependenciesCorrectly() {

        // Arrange & Act

        StudentController controller = new StudentController(studentService);



        // Assert

        assertNotNull(controller);

    }



    // Additional edge case tests

    @Test

    void getQuestions_WithExamHavingNoQuestions_ReturnsEmptyList() {

        // Arrange

        Long examId = 3L;

        Exam emptyExam = new Exam();

        emptyExam.setId(3L);

        emptyExam.setTitle("Empty Exam");

        emptyExam.setQuestions(Collections.emptyList());

        

        when(studentService.getQuestionsByExam(anyLong())).thenReturn(Collections.emptyList());



        // Act

        List<Question> actualQuestions = studentController.getQuestions(examId);



        // Assert

        assertNotNull(actualQuestions);

        assertTrue(actualQuestions.isEmpty());

        verify(studentService).getQuestionsByExam(examId);

    }



    @Test

    void submitExam_WithAllWrongAnswers_ReturnsZeroScore() {

        // Arrange

        Long examId = 1L;

        String username = "student1";

        List<Map<String, String>> wrongAnswers = Arrays.asList(

            Map.of("questionId", "1", "selectedAnswer", "B"), // Wrong

            Map.of("questionId", "2", "selectedAnswer", "B")  // Wrong

        );

        

        Result zeroResult = new Result();

        zeroResult.setScore(0);

        zeroResult.setTotalQuestions(2);

        zeroResult.setCorrectAnswers(0);

        zeroResult.setTotalMarks(10);

        

        when(studentService.submitExam(anyLong(), anyString(), anyList())).thenReturn(zeroResult);



        // Act

        Result actualResult = studentController.submitExam(examId, username, wrongAnswers);



        // Assert

        assertNotNull(actualResult);

        assertEquals(0, actualResult.getScore());

        assertEquals(0, actualResult.getCorrectAnswers());

        verify(studentService).submitExam(examId, username, wrongAnswers);

    }



    @Test

    void myResults_WithSingleResult_ReturnsSingleItemList() {

        // Arrange

        String username = "student2";

        List<Result> singleResult = Collections.singletonList(result1);

        when(studentService.getResults(anyString())).thenReturn(singleResult);



        // Act

        List<Result> actualResults = studentController.myResults(username);



        // Assert

        assertNotNull(actualResults);

        assertEquals(1, actualResults.size());

        assertEquals(80, actualResults.get(0).getScore());

        verify(studentService).getResults(username);

    }

}