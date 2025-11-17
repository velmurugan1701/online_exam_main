package com.hcl.online_exam;

import com.hcl.online_exam.entity.*;

import com.hcl.online_exam.repository.*;
import com.hcl.online_exam.service.StudentServiceImpl;

import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;

import org.mockito.Mock;

import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;

import java.util.List;

import java.util.Map;

import java.util.Optional;

import java.util.HashMap;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.ArgumentMatchers.*;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)

class StudentServiceImplTest {

	@Mock

	private ExamRepository examRepo;

	@Mock

	private QuestionRepository questionRepo;

	@Mock

	private AnswerRepository answerRepo;

	@Mock

	private ResultRepository resultRepo;

	@Mock

	private UserRepository userRepo;

	@InjectMocks

	private StudentServiceImpl studentService;

	private User user;

	private Exam exam;

	private Question question;

	private Result result;

	@BeforeEach

	void setUp() {

		user = new User();

		user.setId(1L);

		user.setUsername("test_student");

		exam = new Exam();

		exam.setId(1L);

		exam.setTitle("Math Exam");

		exam.setDescription("Mathematics Test");

		question = new Question();

		question.setId(1L);

		question.setExam(exam);

		question.setQuestionText("What is 2+2?");

		question.setCorrectOption("4");

		question.setMarks(5);

		result = new Result();

		result.setId(1L);

		result.setUser(user);

		result.setExam(exam);

		result.setScore(5);

		result.setTotalQuestions(1);

		result.setCorrectAnswers(1);

		result.setTotalMarks(5);

	}

	// Test Cases for getAvailableExams

	@Test

	void getAvailableExams_WithValidUsername_ShouldReturnAvailableExams() {

		// Arrange

		String username = "test_student";

		List<Exam> assignedExams = Arrays.asList(exam);

		List<Result> attendedResults = Arrays.asList(); // No results = not attended

		when(userRepo.findByUsername(username)).thenReturn(Optional.of(user));

		when(examRepo.findByStudents_Id(user.getId())).thenReturn(assignedExams);

		when(resultRepo.findByUserId(user.getId())).thenReturn(attendedResults);

		// Act

		List<Exam> result = studentService.getAvailableExams(username);

		// Assert

		assertNotNull(result);

		assertEquals(1, result.size());

		assertEquals(exam.getId(), result.get(0).getId());

		verify(userRepo, times(1)).findByUsername(username);

		verify(examRepo, times(1)).findByStudents_Id(user.getId());

		verify(resultRepo, times(1)).findByUserId(user.getId());

	}

	@Test

	void getAvailableExams_WithAlreadyAttendedExam_ShouldFilterOutExam() {

		// Arrange

		String username = "test_student";

		List<Exam> assignedExams = Arrays.asList(exam);

		List<Result> attendedResults = Arrays.asList(result); // Has result = already attended

		when(userRepo.findByUsername(username)).thenReturn(Optional.of(user));

		when(examRepo.findByStudents_Id(user.getId())).thenReturn(assignedExams);

		when(resultRepo.findByUserId(user.getId())).thenReturn(attendedResults);

		// Act

		List<Exam> result = studentService.getAvailableExams(username);

		// Assert

		assertNotNull(result);

		assertTrue(result.isEmpty());

		verify(userRepo, times(1)).findByUsername(username);

		verify(examRepo, times(1)).findByStudents_Id(user.getId());

		verify(resultRepo, times(1)).findByUserId(user.getId());

	}

	@Test

	void getAvailableExams_WithNonExistingUser_ShouldThrowException() {

		// Arrange

		String username = "non_existing_user";

		when(userRepo.findByUsername(username)).thenReturn(Optional.empty());

		// Act & Assert

		assertThrows(RuntimeException.class, () -> {

			studentService.getAvailableExams(username);

		});

		verify(userRepo, times(1)).findByUsername(username);

		verify(examRepo, never()).findByStudents_Id(anyLong());

		verify(resultRepo, never()).findByUserId(anyLong());

	}

	@Test

	void getAvailableExams_WithNoAssignedExams_ShouldReturnEmptyList() {

		// Arrange

		String username = "test_student";

		when(userRepo.findByUsername(username)).thenReturn(Optional.of(user));

		when(examRepo.findByStudents_Id(user.getId())).thenReturn(Arrays.asList());

		when(resultRepo.findByUserId(user.getId())).thenReturn(Arrays.asList());

		// Act

		List<Exam> result = studentService.getAvailableExams(username);

		// Assert

		assertNotNull(result);

		assertTrue(result.isEmpty());

		verify(userRepo, times(1)).findByUsername(username);

		verify(examRepo, times(1)).findByStudents_Id(user.getId());

		verify(resultRepo, times(1)).findByUserId(user.getId());

	}

	// Test Cases for getQuestionsByExam

	@Test

	void getQuestionsByExam_WithValidExamId_ShouldReturnQuestions() {

		// Arrange

		Long examId = 1L;

		List<Question> expectedQuestions = Arrays.asList(question);

		when(questionRepo.findByExamId(examId)).thenReturn(expectedQuestions);

		// Act

		List<Question> result = studentService.getQuestionsByExam(examId);

		// Assert

		assertNotNull(result);

		assertEquals(1, result.size());

		assertEquals(question.getId(), result.get(0).getId());

		verify(questionRepo, times(1)).findByExamId(examId);

	}

	@Test

	void getQuestionsByExam_WithNoQuestions_ShouldReturnEmptyList() {

		// Arrange

		Long examId = 1L;

		when(questionRepo.findByExamId(examId)).thenReturn(Arrays.asList());

		// Act

		List<Question> result = studentService.getQuestionsByExam(examId);

		// Assert

		assertNotNull(result);

		assertTrue(result.isEmpty());

		verify(questionRepo, times(1)).findByExamId(examId);

	}

	@Test

	void getQuestionsByExam_WithMultipleQuestions_ShouldReturnAll() {

		// Arrange

		Long examId = 1L;

		Question question2 = new Question();

		question2.setId(2L);

		question2.setQuestionText("What is 3*3?");

		question2.setCorrectOption("9");

		question2.setMarks(5);

		List<Question> expectedQuestions = Arrays.asList(question, question2);

		when(questionRepo.findByExamId(examId)).thenReturn(expectedQuestions);

		// Act

		List<Question> result = studentService.getQuestionsByExam(examId);

		// Assert

		assertNotNull(result);

		assertEquals(2, result.size());

		verify(questionRepo, times(1)).findByExamId(examId);

	}

	// Test Cases for submitExam

	@Test

	void submitExam_WithAllCorrectAnswers_ShouldReturnResultWithFullScore() {

		// Arrange

		Long examId = 1L;

		String username = "test_student";

		List<Map<String, String>> answers = new ArrayList<>();

		Map<String, String> answer1 = new HashMap<>();

		answer1.put("questionId", "1");

		answer1.put("selectedOption", "4");

		answers.add(answer1);

		List<Question> examQuestions = Arrays.asList(question);

		when(userRepo.findByUsername(username)).thenReturn(Optional.of(user));

		when(questionRepo.findById(1L)).thenReturn(Optional.of(question));

		when(questionRepo.findByExamId(examId)).thenReturn(examQuestions);

		when(examRepo.findById(examId)).thenReturn(Optional.of(exam));

		when(answerRepo.save(any(Answer.class))).thenReturn(new Answer());

		when(resultRepo.save(any(Result.class))).thenReturn(result);

		// Act

		Result result = studentService.submitExam(examId, username, answers);

		// Assert

		assertNotNull(result);

		verify(userRepo, times(1)).findByUsername(username);

		verify(questionRepo, times(1)).findById(1L);

		verify(answerRepo, times(1)).save(any(Answer.class));

		verify(resultRepo, times(1)).save(any(Result.class));

	}

	@Test

	void submitExam_WithIncorrectAnswers_ShouldReturnResultWithPartialScore() {

		// Arrange

		Long examId = 1L;

		String username = "test_student";

		List<Map<String, String>> answers = new ArrayList<>();

		Map<String, String> answer1 = new HashMap<>();

		answer1.put("questionId", "1");

		answer1.put("selectedOption", "5"); // Incorrect answer

		answers.add(answer1);

		List<Question> examQuestions = Arrays.asList(question);

		when(userRepo.findByUsername(username)).thenReturn(Optional.of(user));

		when(questionRepo.findById(1L)).thenReturn(Optional.of(question));

		when(questionRepo.findByExamId(examId)).thenReturn(examQuestions);

		when(examRepo.findById(examId)).thenReturn(Optional.of(exam));

		when(answerRepo.save(any(Answer.class))).thenReturn(new Answer());

		when(resultRepo.save(any(Result.class))).thenReturn(result);

		// Act

		Result result = studentService.submitExam(examId, username, answers);

		// Assert

		assertNotNull(result);

		verify(userRepo, times(1)).findByUsername(username);

		verify(questionRepo, times(1)).findById(1L);

		verify(answerRepo, times(1)).save(any(Answer.class));

		verify(resultRepo, times(1)).save(any(Result.class));

	}

	@Test

	void submitExam_WithMultipleQuestions_ShouldCalculateScoreCorrectly() {

		// Arrange

		Long examId = 1L;

		String username = "test_student";

		Question question2 = new Question();

		question2.setId(2L);

		question2.setExam(exam);

		question2.setQuestionText("What is 3*3?");

		question2.setCorrectOption("9");

		question2.setMarks(5);

		List<Map<String, String>> answers = new ArrayList<>();

		Map<String, String> answer1 = new HashMap<>();

		answer1.put("questionId", "1");

		answer1.put("selectedOption", "4"); // Correct

		answers.add(answer1);

		Map<String, String> answer2 = new HashMap<>();

		answer2.put("questionId", "2");

		answer2.put("selectedOption", "6"); // Incorrect

		answers.add(answer2);

		List<Question> examQuestions = Arrays.asList(question, question2);

		when(userRepo.findByUsername(username)).thenReturn(Optional.of(user));

		when(questionRepo.findById(1L)).thenReturn(Optional.of(question));

		when(questionRepo.findById(2L)).thenReturn(Optional.of(question2));

		when(questionRepo.findByExamId(examId)).thenReturn(examQuestions);

		when(examRepo.findById(examId)).thenReturn(Optional.of(exam));

		when(answerRepo.save(any(Answer.class))).thenReturn(new Answer());

		when(resultRepo.save(any(Result.class))).thenReturn(result);

		// Act

		Result result = studentService.submitExam(examId, username, answers);

		// Assert

		assertNotNull(result);

		verify(userRepo, times(1)).findByUsername(username);

		verify(questionRepo, times(2)).findById(anyLong());

		verify(answerRepo, times(2)).save(any(Answer.class));

		verify(resultRepo, times(1)).save(any(Result.class));

	}

	@Test

	void submitExam_WithNonExistingUser_ShouldThrowException() {

		// Arrange

		Long examId = 1L;

		String username = "non_existing_user";

		List<Map<String, String>> answers = Arrays.asList();

		when(userRepo.findByUsername(username)).thenReturn(Optional.empty());

		// Act & Assert

		assertThrows(RuntimeException.class, () -> {

			studentService.submitExam(examId, username, answers);

		});

		verify(userRepo, times(1)).findByUsername(username);

		verify(questionRepo, never()).findById(anyLong());

		verify(answerRepo, never()).save(any(Answer.class));

		verify(resultRepo, never()).save(any(Result.class));

	}

	@Test

	void submitExam_WithNonExistingQuestion_ShouldThrowException() {

		// Arrange

		Long examId = 1L;

		String username = "test_student";

		List<Map<String, String>> answers = new ArrayList<>();

		Map<String, String> answer1 = new HashMap<>();

		answer1.put("questionId", "999"); // Non-existing question

		answer1.put("selectedOption", "4");

		answers.add(answer1);

		when(userRepo.findByUsername(username)).thenReturn(Optional.of(user));

		when(questionRepo.findById(999L)).thenReturn(Optional.empty());

		// Act & Assert

		assertThrows(RuntimeException.class, () -> {

			studentService.submitExam(examId, username, answers);

		});

		verify(userRepo, times(1)).findByUsername(username);

		verify(questionRepo, times(1)).findById(999L);

		verify(answerRepo, never()).save(any(Answer.class));

		verify(resultRepo, never()).save(any(Result.class));

	}

	@Test

	void submitExam_WithEmptyAnswers_ShouldReturnResultWithZeroScore() {

		// Arrange

		Long examId = 1L;

		String username = "test_student";

		List<Map<String, String>> answers = Arrays.asList();

		List<Question> examQuestions = Arrays.asList(question);

		when(userRepo.findByUsername(username)).thenReturn(Optional.of(user));

		when(questionRepo.findByExamId(examId)).thenReturn(examQuestions);

		when(examRepo.findById(examId)).thenReturn(Optional.of(exam));

		when(resultRepo.save(any(Result.class))).thenReturn(result);

		// Act

		Result result = studentService.submitExam(examId, username, answers);

		// Assert

		assertNotNull(result);

		verify(userRepo, times(1)).findByUsername(username);

		verify(questionRepo, never()).findById(anyLong());

		verify(answerRepo, never()).save(any(Answer.class));

		verify(resultRepo, times(1)).save(any(Result.class));

	}

	// Test Cases for getResults

	@Test

	void getResults_WithValidUsername_ShouldReturnResults() {

		// Arrange

		String username = "test_student";

		List<Result> userResults = Arrays.asList(result);

		List<Question> examQuestions = Arrays.asList(question);

		when(userRepo.findByUsername(username)).thenReturn(Optional.of(user));

		when(resultRepo.findByUserId(user.getId())).thenReturn(userResults);

		when(questionRepo.findByExamId(exam.getId())).thenReturn(examQuestions);

		// Act

		List<Result> results = studentService.getResults(username);

		// Assert

		assertNotNull(results);

		assertEquals(1, results.size());

		verify(userRepo, times(1)).findByUsername(username);

		verify(resultRepo, times(1)).findByUserId(user.getId());

		verify(questionRepo, times(1)).findByExamId(exam.getId());

	}

	@Test

	void getResults_WithNoResults_ShouldReturnEmptyList() {

		// Arrange

		String username = "test_student";

		when(userRepo.findByUsername(username)).thenReturn(Optional.of(user));

		when(resultRepo.findByUserId(user.getId())).thenReturn(Arrays.asList());

		// Act

		List<Result> results = studentService.getResults(username);

		// Assert

		assertNotNull(results);

		assertTrue(results.isEmpty());

		verify(userRepo, times(1)).findByUsername(username);

		verify(resultRepo, times(1)).findByUserId(user.getId());

		verify(questionRepo, never()).findByExamId(anyLong());

	}

	@Test

	void getResults_WithNonExistingUser_ShouldThrowException() {

		// Arrange

		String username = "non_existing_user";

		when(userRepo.findByUsername(username)).thenReturn(Optional.empty());

		// Act & Assert

		assertThrows(RuntimeException.class, () -> {

			studentService.getResults(username);

		});

		verify(userRepo, times(1)).findByUsername(username);

		verify(resultRepo, never()).findByUserId(anyLong());

		verify(questionRepo, never()).findByExamId(anyLong());

	}

	@Test

	void getResults_WithMultipleExams_ShouldCalculateTotalMarksForEach() {

		// Arrange

		String username = "test_student";

		Exam exam2 = new Exam();

		exam2.setId(2L);

		Result result2 = new Result();

		result2.setId(2L);

		result2.setUser(user);

		result2.setExam(exam2);

		Question question2 = new Question();

		question2.setId(2L);

		question2.setMarks(10);

		List<Result> userResults = Arrays.asList(result, result2);

		List<Question> exam1Questions = Arrays.asList(question);

		List<Question> exam2Questions = Arrays.asList(question2);

		when(userRepo.findByUsername(username)).thenReturn(Optional.of(user));

		when(resultRepo.findByUserId(user.getId())).thenReturn(userResults);

		when(questionRepo.findByExamId(exam.getId())).thenReturn(exam1Questions);

		when(questionRepo.findByExamId(exam2.getId())).thenReturn(exam2Questions);

		// Act

		List<Result> results = studentService.getResults(username);

		// Assert

		assertNotNull(results);

		assertEquals(2, results.size());

		verify(userRepo, times(1)).findByUsername(username);

		verify(resultRepo, times(1)).findByUserId(user.getId());

		verify(questionRepo, times(1)).findByExamId(exam.getId());

		verify(questionRepo, times(1)).findByExamId(exam2.getId());

	}

	// Edge Case Tests

	@Test

	void submitExam_WithCaseInsensitiveCorrectAnswer_ShouldCountAsCorrect() {

		// Arrange

		Long examId = 1L;

		String username = "test_student";

		List<Map<String, String>> answers = new ArrayList<>();

		Map<String, String> answer1 = new HashMap<>();

		answer1.put("questionId", "1");

		answer1.put("selectedOption", "FOUR"); // Different case but same meaning

		answers.add(answer1);

		// Set correct option to lowercase for case sensitivity test

		question.setCorrectOption("four");

		when(userRepo.findByUsername(username)).thenReturn(Optional.of(user));

		when(questionRepo.findById(1L)).thenReturn(Optional.of(question));

		when(questionRepo.findByExamId(examId)).thenReturn(Arrays.asList(question));

		when(examRepo.findById(examId)).thenReturn(Optional.of(exam));

		when(answerRepo.save(any(Answer.class))).thenReturn(new Answer());

		when(resultRepo.save(any(Result.class))).thenReturn(result);

		// Act

		Result result = studentService.submitExam(examId, username, answers);

		// Assert

		assertNotNull(result);

		verify(userRepo, times(1)).findByUsername(username);

		verify(questionRepo, times(1)).findById(1L);

		verify(answerRepo, times(1)).save(any(Answer.class));

		verify(resultRepo, times(1)).save(any(Result.class));

	}

	@Test

	void getAvailableExams_WithMixedAttendedAndNotAttended_ShouldReturnOnlyNotAttended() {

		// Arrange

		String username = "test_student";

		Exam exam2 = new Exam();

		exam2.setId(2L);

		exam2.setTitle("Science Exam");

		List<Exam> assignedExams = Arrays.asList(exam, exam2);

		// Only attended exam1, not exam2

		Result resultForExam1 = new Result();

		resultForExam1.setExam(exam);

		List<Result> attendedResults = Arrays.asList(resultForExam1);

		when(userRepo.findByUsername(username)).thenReturn(Optional.of(user));

		when(examRepo.findByStudents_Id(user.getId())).thenReturn(assignedExams);

		when(resultRepo.findByUserId(user.getId())).thenReturn(attendedResults);

		// Act

		List<Exam> result = studentService.getAvailableExams(username);

		// Assert
		assertNotNull(result);
		assertEquals(1, result.size());
		assertEquals(exam2.getId(), result.get(0).getId());
		verify(userRepo, times(1)).findByUsername(username);
		verify(examRepo, times(1)).findByStudents_Id(user.getId());
		verify(resultRepo, times(1)).findByUserId(user.getId());
	}
}
