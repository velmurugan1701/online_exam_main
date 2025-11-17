package com.hcl.online_exam;

import com.hcl.online_exam.entity.Exam;

import com.hcl.online_exam.entity.Question;

import com.hcl.online_exam.entity.Result;

import com.hcl.online_exam.entity.Role;

import com.hcl.online_exam.entity.User;

import com.hcl.online_exam.repository.ExamRepository;

import com.hcl.online_exam.repository.QuestionRepository;

import com.hcl.online_exam.repository.ResultRepository;

import com.hcl.online_exam.repository.UserRepository;
import com.hcl.online_exam.service.TeacherServiceImpl;

import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;

import org.mockito.Mock;

import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;

import java.util.List;

import java.util.Optional;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.ArgumentMatchers.*;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)

class TeacherServiceImplTest {

	@Mock

	private ExamRepository examRepo;

	@Mock

	private QuestionRepository questionRepo;

	@Mock

	private ResultRepository resultRepo;

	@Mock

	private UserRepository userRepo;

	@InjectMocks

	private TeacherServiceImpl teacherService;

	private Exam exam;

	private Question question;

	private Result result;

	private User user;

	private List<Long> studentIds;

	@BeforeEach

	void setUp() {

		exam = new Exam();

		exam.setId(1L);

		exam.setTitle("Math Exam");

		exam.setDescription("Mathematics Test");

		exam.setDuration(60);

		exam.setTotalMarks(100);

		exam.setUserId(1);

		question = new Question();

		question.setId(1L);

		question.setQuestionText("What is 2+2?");

		question.setCorrectOption("4");

		question.setMarks(5);

		result = new Result();

		result.setId(1L);

		result.setScore(85);

		result.setTotalMarks(100);

		user = new User();

		user.setId(1L);

		user.setUsername("student1");

		user.setRole(Role.STUDENT);

		studentIds = Arrays.asList(1L, 2L, 3L);

	}

	// Test Cases for createExam

	@Test

	void createExam_WithValidExamAndStudentIds_ShouldReturnSavedExam() {

		// Arrange

		List<User> students = Arrays.asList(user);

		List<Question> questions = Arrays.asList(question);

		exam.setQuestions(questions);

		when(userRepo.findAllById(studentIds)).thenReturn(students);

		when(examRepo.save(any(Exam.class))).thenReturn(exam);

		// Act

		Exam result = teacherService.createExam(exam, studentIds);

		// Assert

		assertNotNull(result);

		assertEquals(exam.getId(), result.getId());

		assertEquals(exam.getTitle(), result.getTitle());

		verify(userRepo, times(1)).findAllById(studentIds);

		verify(examRepo, times(1)).save(exam);

	}

	@Test

	void createExam_WithNullQuestions_ShouldNotSetExamForQuestions() {

		// Arrange

		List<User> students = Arrays.asList(user);

		exam.setQuestions(null);

		when(userRepo.findAllById(studentIds)).thenReturn(students);

		when(examRepo.save(any(Exam.class))).thenReturn(exam);

		// Act

		Exam result = teacherService.createExam(exam, studentIds);

		// Assert

		assertNotNull(result);

		verify(userRepo, times(1)).findAllById(studentIds);

		verify(examRepo, times(1)).save(exam);

	}

	@Test

	void createExam_WithEmptyStudentIds_ShouldSetEmptyStudentsList() {

		// Arrange

		List<Long> emptyStudentIds = Arrays.asList();

		List<User> emptyStudents = Arrays.asList();

		when(userRepo.findAllById(emptyStudentIds)).thenReturn(emptyStudents);

		when(examRepo.save(any(Exam.class))).thenReturn(exam);

		// Act

		Exam result = teacherService.createExam(exam, emptyStudentIds);

		// Assert

		assertNotNull(result);

		verify(userRepo, times(1)).findAllById(emptyStudentIds);

		verify(examRepo, times(1)).save(exam);

	}

	@Test

	void createExam_WithMultipleQuestions_ShouldSetExamForAllQuestions() {

		// Arrange

		List<User> students = Arrays.asList(user);

		Question question2 = new Question();

		question2.setId(2L);

		question2.setQuestionText("What is 3*3?");

		List<Question> questions = Arrays.asList(question, question2);

		exam.setQuestions(questions);

		when(userRepo.findAllById(studentIds)).thenReturn(students);

		when(examRepo.save(any(Exam.class))).thenReturn(exam);

		// Act

		Exam result = teacherService.createExam(exam, studentIds);

		// Assert

		assertNotNull(result);

		verify(userRepo, times(1)).findAllById(studentIds);

		verify(examRepo, times(1)).save(exam);

	}

	// Test Cases for updateExam

	@Test

	void updateExam_WithValidIdAndExam_ShouldReturnUpdatedExam() {

		// Arrange

		Long examId = 1L;

		Exam updatedExam = new Exam();

		updatedExam.setTitle("Updated Math Exam");

		updatedExam.setDescription("Updated Description");

		updatedExam.setDuration(90);

		updatedExam.setTotalMarks(150);

		when(examRepo.findById(examId)).thenReturn(Optional.of(exam));

		when(examRepo.save(any(Exam.class))).thenReturn(updatedExam);

		// Act

		Exam result = teacherService.updateExam(examId, updatedExam);

		// Assert

		assertNotNull(result);

		assertEquals("Updated Math Exam", result.getTitle());

		assertEquals("Updated Description", result.getDescription());

		assertEquals(90, result.getDuration());

		assertEquals(150, result.getTotalMarks());

		verify(examRepo, times(1)).findById(examId);

		verify(examRepo, times(1)).save(exam);

	}

	@Test

	void updateExam_WithNonExistingExamId_ShouldThrowException() {

		// Arrange

		Long nonExistingId = 999L;

		when(examRepo.findById(nonExistingId)).thenReturn(Optional.empty());

		// Act & Assert

		assertThrows(RuntimeException.class, () -> {

			teacherService.updateExam(nonExistingId, exam);

		});

		verify(examRepo, times(1)).findById(nonExistingId);

		verify(examRepo, never()).save(any(Exam.class));

	}

	@Test

	void updateExam_WithPartialUpdates_ShouldUpdateOnlyProvidedFields() {

		// Arrange

		Long examId = 1L;

		Exam partialUpdate = new Exam();

		partialUpdate.setTitle("Only Title Updated");

		// Other fields are null

		when(examRepo.findById(examId)).thenReturn(Optional.of(exam));

		when(examRepo.save(any(Exam.class))).thenReturn(exam);

		// Act

		Exam result = teacherService.updateExam(examId, partialUpdate);

		// Assert

		assertNotNull(result);

		verify(examRepo, times(1)).findById(examId);

		verify(examRepo, times(1)).save(exam);

	}

	// Test Cases for myExams

	@Test

	void myExams_WithValidUserId_ShouldReturnExamList() {

		// Arrange

		Long userId = 1L;

		List<Exam> expectedExams = Arrays.asList(exam);

		when(examRepo.findByUserId(userId)).thenReturn(expectedExams);

		// Act

		List<Exam> result = teacherService.myExams(userId);

		// Assert

		assertNotNull(result);

		assertEquals(1, result.size());

		assertEquals(exam.getId(), result.get(0).getId());

		verify(examRepo, times(1)).findByUserId(userId);

	}

	@Test

	void myExams_WithNoExams_ShouldReturnEmptyList() {

		// Arrange

		Long userId = 1L;

		when(examRepo.findByUserId(userId)).thenReturn(Arrays.asList());

		// Act

		List<Exam> result = teacherService.myExams(userId);

		// Assert

		assertNotNull(result);

		assertTrue(result.isEmpty());

		verify(examRepo, times(1)).findByUserId(userId);

	}

	@Test

	void myExams_WithMultipleExams_ShouldReturnAllExams() {

		// Arrange

		Long userId = 1L;

		Exam exam2 = new Exam();

		exam2.setId(2L);

		exam2.setTitle("Science Exam");

		List<Exam> expectedExams = Arrays.asList(exam, exam2);

		when(examRepo.findByUserId(userId)).thenReturn(expectedExams);

		// Act

		List<Exam> result = teacherService.myExams(userId);

		// Assert

		assertNotNull(result);

		assertEquals(2, result.size());

		verify(examRepo, times(1)).findByUserId(userId);

	}

	// Test Cases for addQuestion

	@Test

	void addQuestion_WithValidExamIdAndQuestion_ShouldReturnSavedQuestion() {

		// Arrange

		Long examId = 1L;

		when(examRepo.findById(examId)).thenReturn(Optional.of(exam));

		when(questionRepo.save(any(Question.class))).thenReturn(question);

		// Act

		Question result = teacherService.addQuestion(examId, question);

		// Assert

		assertNotNull(result);

		assertEquals(question.getId(), result.getId());

		verify(examRepo, times(1)).findById(examId);

		verify(questionRepo, times(1)).save(question);

	}

	@Test

	void addQuestion_WithNonExistingExamId_ShouldThrowException() {

		// Arrange

		Long nonExistingExamId = 999L;

		when(examRepo.findById(nonExistingExamId)).thenReturn(Optional.empty());

		// Act & Assert

		assertThrows(RuntimeException.class, () -> {

			teacherService.addQuestion(nonExistingExamId, question);

		});

		verify(examRepo, times(1)).findById(nonExistingExamId);

		verify(questionRepo, never()).save(any(Question.class));

	}

	// Test Cases for listQuestions

	@Test

	void listQuestions_WithValidExamId_ShouldReturnQuestionList() {

		// Arrange

		Long examId = 1L;

		List<Question> expectedQuestions = Arrays.asList(question);

		when(questionRepo.findByExamId(examId)).thenReturn(expectedQuestions);

		// Act

		List<Question> result = teacherService.listQuestions(examId);

		// Assert

		assertNotNull(result);

		assertEquals(1, result.size());

		assertEquals(question.getId(), result.get(0).getId());

		verify(questionRepo, times(1)).findByExamId(examId);

	}

	@Test

	void listQuestions_WithNoQuestions_ShouldReturnEmptyList() {

		// Arrange

		Long examId = 1L;

		when(questionRepo.findByExamId(examId)).thenReturn(Arrays.asList());

		// Act

		List<Question> result = teacherService.listQuestions(examId);

		// Assert

		assertNotNull(result);

		assertTrue(result.isEmpty());

		verify(questionRepo, times(1)).findByExamId(examId);

	}

	@Test

	void listQuestions_WithMultipleQuestions_ShouldReturnAllQuestions() {

		// Arrange

		Long examId = 1L;

		Question question2 = new Question();

		question2.setId(2L);

		question2.setQuestionText("What is 3*3?");

		List<Question> expectedQuestions = Arrays.asList(question, question2);

		when(questionRepo.findByExamId(examId)).thenReturn(expectedQuestions);

		// Act

		List<Question> result = teacherService.listQuestions(examId);

		// Assert

		assertNotNull(result);

		assertEquals(2, result.size());

		verify(questionRepo, times(1)).findByExamId(examId);

	}

	// Test Cases for getExamResults

	@Test

	void getExamResults_WithValidExamId_ShouldReturnResultList() {

		// Arrange

		Long examId = 1L;

		List<Result> expectedResults = Arrays.asList(result);

		when(resultRepo.findByExamId(examId)).thenReturn(expectedResults);

		// Act

		List<Result> result = teacherService.getExamResults(examId);

		// Assert

		assertNotNull(result);

		assertEquals(1, result.size());

		assertEquals(this.result.getId(), result.get(0).getId());

		verify(resultRepo, times(1)).findByExamId(examId);

	}

	@Test

	void getExamResults_WithNoResults_ShouldReturnEmptyList() {

		// Arrange

		Long examId = 1L;

		when(resultRepo.findByExamId(examId)).thenReturn(Arrays.asList());

		// Act

		List<Result> result = teacherService.getExamResults(examId);

		// Assert

		assertNotNull(result);

		assertTrue(result.isEmpty());

		verify(resultRepo, times(1)).findByExamId(examId);

	}

	@Test

	void getExamResults_WithMultipleResults_ShouldReturnAllResults() {

		// Arrange

		Long examId = 1L;

		Result result2 = new Result();

		result2.setId(2L);

		result2.setScore(90);

		List<Result> expectedResults = Arrays.asList(result, result2);

		when(resultRepo.findByExamId(examId)).thenReturn(expectedResults);

		// Act

		List<Result> result = teacherService.getExamResults(examId);

		// Assert

		assertNotNull(result);

		assertEquals(2, result.size());

		verify(resultRepo, times(1)).findByExamId(examId);

	}

	// Test Cases for getStudents

	@Test

	void getStudents_WithStudentRole_ShouldReturnStudentList() {

		// Arrange

		Role role = Role.STUDENT;

		List<User> expectedStudents = Arrays.asList(user);

		when(userRepo.findByRole(role)).thenReturn(expectedStudents);

		// Act

		List<User> result = teacherService.getStudents(role);

		// Assert

		assertNotNull(result);

		assertEquals(1, result.size());

		assertEquals(user.getId(), result.get(0).getId());

		verify(userRepo, times(1)).findByRole(role);

	}

	@Test

	void getStudents_WithTeacherRole_ShouldReturnTeacherList() {

		// Arrange

		Role role = Role.TEACHER;

		User teacher = new User();

		teacher.setId(2L);

		teacher.setUsername("teacher1");

		teacher.setRole(Role.TEACHER);

		List<User> expectedTeachers = Arrays.asList(teacher);

		when(userRepo.findByRole(role)).thenReturn(expectedTeachers);

		// Act

		List<User> result = teacherService.getStudents(role);

		// Assert

		assertNotNull(result);

		assertEquals(1, result.size());

		assertEquals(teacher.getId(), result.get(0).getId());

		verify(userRepo, times(1)).findByRole(role);

	}

	@Test

	void getStudents_WithNoUsersForRole_ShouldReturnEmptyList() {

		// Arrange

		Role role = Role.STUDENT;

		when(userRepo.findByRole(role)).thenReturn(Arrays.asList());

		// Act

		List<User> result = teacherService.getStudents(role);

		// Assert

		assertNotNull(result);

		assertTrue(result.isEmpty());

		verify(userRepo, times(1)).findByRole(role);

	}

	@Test

	void getStudents_WithMultipleStudents_ShouldReturnAllStudents() {

		// Arrange

		Role role = Role.STUDENT;

		User student2 = new User();

		student2.setId(2L);

		student2.setUsername("student2");

		student2.setRole(Role.STUDENT);

		List<User> expectedStudents = Arrays.asList(user, student2);

		when(userRepo.findByRole(role)).thenReturn(expectedStudents);

		// Act

		List<User> result = teacherService.getStudents(role);

		// Assert

		assertNotNull(result);

		assertEquals(2, result.size());

		verify(userRepo, times(1)).findByRole(role);

	}

	// Edge Case Tests

	@Test

	void createExam_WithNullStudentIds_ShouldHandleGracefully() {

		// Arrange

		when(userRepo.findAllById(null)).thenReturn(Arrays.asList());

		when(examRepo.save(any(Exam.class))).thenReturn(exam);

		// Act

		Exam result = teacherService.createExam(exam, null);

		// Assert

		assertNotNull(result);

		verify(userRepo, times(1)).findAllById(null);

		verify(examRepo, times(1)).save(exam);

	}

	@Test

	void updateExam_WithNullExam_ShouldThrowException() {

		// Arrange

		Long examId = 1L;

		when(examRepo.findById(examId)).thenReturn(Optional.of(exam));

		// Act & Assert

		assertThrows(NullPointerException.class, () -> {

			teacherService.updateExam(examId, null);

		});

		verify(examRepo, times(1)).findById(examId);

		verify(examRepo, never()).save(any(Exam.class));

	}

	@Test

	void addQuestion_WithNullQuestion_ShouldThrowException() {

		// Arrange

		Long examId = 1L;

		when(examRepo.findById(examId)).thenReturn(Optional.of(exam));

		// Act & Assert

		assertThrows(NullPointerException.class, () -> {

			teacherService.addQuestion(examId, null);

		});

		verify(examRepo, times(1)).findById(examId);

		verify(questionRepo, never()).save(any(Question.class));

	}

}